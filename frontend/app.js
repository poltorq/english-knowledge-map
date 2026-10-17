"use strict";

const storageKey = "ekm.design.v1";
const $ = (selector) => document.querySelector(selector);
const defaults = { sessions: 3, goal: 5, words: 124, connections: 38, completed: [], personal: [] };
let state = loadState();
let lessonFilter = "all";
let practice = null;
let toastTimeout;

const lessons = [
  { id: "travel", title: "Travel & experiences", topic: "Present Perfect", category: "Travel", type: "assigned", icon: "globe", color: "mint", minutes: "5–8 мин" },
  { id: "work", title: "Work & everyday wins", topic: "Past Simple", category: "Work & life", type: "assigned", icon: "case", color: "peach", minutes: "5–7 мин" },
  { id: "series", title: "English in my favorite series", topic: "Present Perfect", category: "Everyday English", type: "personal", icon: "book", color: "lavender", minutes: "5–8 мин" },
];

const exercises = {
  travel: [
    { type: "choice", label: "Заполни пропуск", prompt: "I ___ never been to London.", options: ["have", "has", "did"], answer: "have", correct: "I have never been to London.", explanation: "С I мы используем have + третью форму глагола. Never говорит об опыте до настоящего момента." },
    { type: "translate", label: "Переведи на английский", prompt: "Я уже закончил работу.", hint: "Подсказка: already · finish · work", answers: ["i have already finished my work", "i've already finished my work", "i have already finished the work", "i've already finished the work"], correct: "I have already finished my work.", explanation: "Already обычно стоит между have и finished. Present Perfect связывает завершённое действие с его результатом сейчас." },
    { type: "order", label: "Составь предложение", prompt: "Спроси, бывал ли человек в Париже.", words: ["you", "Paris?", "ever", "Have", "visited"], answer: "have you ever visited paris", correct: "Have you ever visited Paris?", explanation: "В вопросе have идёт перед you. Ever помогает спросить об опыте за всё время." },
  ],
  review: [
    { type: "choice", label: "Заполни пропуск", prompt: "I've known her ___ five years.", options: ["since", "for", "during"], answer: "for", correct: "I've known her for five years.", explanation: "For указывает на длительность: five years. Since указывает на начало периода: since 2020." },
    { type: "translate", label: "Переведи на английский", prompt: "Я живу здесь с 2020 года.", hint: "Подсказка: live · here · since", answers: ["i have lived here since 2020", "i've lived here since 2020", "i have been living here since 2020", "i've been living here since 2020"], correct: "I've lived here since 2020.", explanation: "2020 — точка начала, поэтому используем since. Действие началось в прошлом и продолжается сейчас." },
    { type: "order", label: "Составь предложение", prompt: "Скажи, что работаешь здесь два года.", words: ["here", "years.", "have", "two", "I", "for", "worked"], answer: "i have worked here for two years", correct: "I have worked here for two years.", explanation: "Two years — длительность, поэтому for. Have worked связывает начало работы с настоящим." },
  ],
  work: [
    { type: "choice", label: "Заполни пропуск", prompt: "Yesterday, I ___ my presentation.", options: ["finished", "have finished", "finish"], answer: "finished", correct: "Yesterday, I finished my presentation.", explanation: "Yesterday обозначает завершённое время в прошлом. Поэтому здесь Past Simple: finished." },
    { type: "translate", label: "Переведи на английский", prompt: "Я получил новую работу.", hint: "Подсказка: get → got · a new job", answers: ["i got a new job"], correct: "I got a new job.", explanation: "Got — прошедшая форма get. Перед new job нужен артикль a." },
    { type: "order", label: "Составь предложение", prompt: "Спроси, закончен ли проект вчера.", words: ["the", "yesterday?", "Did", "project", "finish", "you"], answer: "did you finish the project yesterday", correct: "Did you finish the project yesterday?", explanation: "После did глагол остаётся в начальной форме: finish, а не finished." },
  ],
  series: [
    { type: "choice", label: "Заполни пропуск", prompt: "I've ___ watched this episode.", options: ["already", "yesterday", "ago"], answer: "already", correct: "I've already watched this episode.", explanation: "Already означает «уже» и подходит к Present Perfect. Yesterday и ago указывают на завершённое время." },
    { type: "translate", label: "Переведи на английский", prompt: "Я ещё не видел этот сериал.", hint: "Подсказка: haven't · seen · this series · yet", answers: ["i haven't seen this series yet", "i have not seen this series yet"], correct: "I haven't seen this series yet.", explanation: "Yet часто стоит в конце отрицательного предложения и означает «ещё»." },
    { type: "order", label: "Составь предложение", prompt: "Спроси, видел ли человек этот фильм.", words: ["this", "you", "seen", "Have", "film?"], answer: "have you seen this film", correct: "Have you seen this film?", explanation: "Have + you + seen — вопрос в Present Perfect об опыте человека." },
  ],
};

function loadState() {
  try {
    const saved = JSON.parse(localStorage.getItem(storageKey) || "null");
    if (!saved || typeof saved !== "object") return structuredClone(defaults);
    return {
      sessions: Number.isInteger(saved.sessions) ? Math.max(0, Math.min(999, saved.sessions)) : 3,
      goal: [3, 5, 7].includes(saved.goal) ? saved.goal : 5,
      words: Number.isInteger(saved.words) ? Math.max(124, Math.min(9999, saved.words)) : 124,
      connections: Number.isInteger(saved.connections) ? Math.max(38, Math.min(9999, saved.connections)) : 38,
      completed: Array.isArray(saved.completed) ? saved.completed.filter((id) => typeof id === "string").slice(0, 100) : [],
      personal: Array.isArray(saved.personal) ? saved.personal.filter((item) => item && typeof item.id === "string" && typeof item.title === "string" && typeof item.topic === "string" && Array.isArray(item.words)).slice(0, 30).map((item) => ({ id: item.id.slice(0, 80), title: item.title.slice(0, 70), topic: item.topic.slice(0, 40), words: item.words.filter((word) => typeof word === "string").slice(0, 30).map((word) => word.slice(0, 50)) })) : [],
    };
  } catch {
    return structuredClone(defaults);
  }
}

function saveState() {
  try { localStorage.setItem(storageKey, JSON.stringify(state)); }
  catch { showToast("Изменения останутся доступны до закрытия этой страницы."); }
}

function node(tag, className, text) {
  const result = document.createElement(tag);
  if (className) result.className = className;
  if (text !== undefined) result.textContent = text;
  return result;
}

function icon(name) {
  const result = document.createElementNS("http://www.w3.org/2000/svg", "svg");
  result.classList.add("icon");
  result.setAttribute("aria-hidden", "true");
  const use = document.createElementNS("http://www.w3.org/2000/svg", "use");
  use.setAttribute("href", `#i-${name}`);
  result.append(use);
  return result;
}

function allLessons() {
  return [...lessons.slice(0, 2), ...state.personal.map((lesson) => ({ ...lesson, type: "personal", category: `${lesson.words.length} слов`, icon: "book", color: "lavender", custom: true, minutes: "Личный материал" })), lessons[2]];
}

function renderLesson(lesson) {
  const row = node("article", "lesson-row");
  const art = node("div", `lesson-art ${lesson.color}`);
  art.append(icon(lesson.icon));
  const details = node("div", "lesson-details");
  const source = node("div", "lesson-source");
  source.append(icon(lesson.type === "personal" ? "lock" : "book"), document.createTextNode(lesson.type === "personal" ? "Личный урок · только для тебя" : "От преподавателя · группа B1"));
  const tags = node("div", "lesson-tags");
  tags.append(node("span", "", lesson.topic), node("span", "", lesson.category));
  details.append(source, node("h3", "", lesson.title), tags);
  const end = node("div", "lesson-end");
  if (state.completed.includes(lesson.id)) {
    const completed = node("span", "completed-pill", "Пройдено");
    completed.prepend(icon("check"));
    end.append(completed);
  } else end.append(node("span", "lesson-duration", lesson.minutes));
  const button = node("button", "lesson-play");
  button.setAttribute("aria-label", `Открыть урок ${lesson.title}`);
  button.append(icon("arrow"));
  button.addEventListener("click", () => lesson.custom ? previewPersonalLesson(lesson) : startPractice(lesson.id));
  end.append(button);
  row.append(art, details, end);
  return row;
}

function renderLessons() {
  const items = allLessons();
  $("#lesson-count").textContent = items.length;
  $("#overview-lessons").replaceChildren(...items.slice(0, 3).map(renderLesson));
  const filtered = items.filter((lesson) => lessonFilter === "all" || lesson.type === lessonFilter);
  $("#all-lessons").replaceChildren(...filtered.map(renderLesson));
  if (!filtered.length) $("#all-lessons").append(node("p", "empty-state", "Здесь появятся твои уроки."));
}

function renderProgress() {
  for (const selector of ["#stat-words", "#progress-words"]) $(selector).textContent = state.words;
  for (const selector of ["#stat-connections", "#progress-connections"]) $(selector).textContent = state.connections;
  $("#weekly-count").textContent = state.sessions;
  $("#weekly-target").textContent = `/ ${state.goal}`;
  $("#goal-fill").style.width = `${Math.min(100, state.sessions / state.goal * 100)}%`;
  const remaining = Math.max(0, state.goal - state.sessions);
  const noun = remaining === 1 ? "практика" : remaining < 5 ? "практики" : "практик";
  $("#goal-message").textContent = remaining ? `Ещё ${remaining} ${noun} — и цель достигнута.` : "Цель достигнута. Отличная работа в своём ритме!";
  const weekday = (new Date().getDay() + 6) % 7;
  $("#week-days").replaceChildren(...["ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС"].map((day, index) => {
    const done = index < Math.min(state.sessions, 7);
    const result = node("div", `week-day${done ? " done" : ""}${index === weekday ? " today" : ""}`);
    result.setAttribute("aria-label", `${day}: ${done ? "практика выполнена" : "без практики"}${index === weekday ? ", сегодня" : ""}`);
    const circle = node("span", "day-circle", done ? "✓" : index === weekday ? "·" : "");
    result.append(circle, node("span", "", day));
    return result;
  }));
  const topics = [
    ["Since & for", "Слова в контексте", 48, "review"],
    ["Present Perfect", "Грамматика", 67, "travel"],
    ["Travel & experiences", "Лексика и грамматика", 73, "travel"],
    ["Past Simple", "Грамматика", 86, "work"],
  ];
  $("#topic-list").replaceChildren(...topics.map(([title, type, percentage, lessonId]) => {
    const card = node("article", "topic-card");
    const head = node("div", "topic-head");
    head.append(node("h3", "", title), node("span", `topic-status${percentage >= 75 ? " good" : ""}`, percentage >= 75 ? "Получается уверенно" : "Пора повторить"));
    const meta = node("div", "topic-meta");
    meta.append(node("span", "", type), node("span", "", `${percentage}%`));
    const bar = node("div", "topic-bar");
    const fill = node("span");
    fill.style.width = `${percentage}%`;
    bar.append(fill);
    const button = node("button", "text-button", "Попрактиковаться");
    button.append(icon("arrow"));
    button.addEventListener("click", () => startPractice(lessonId));
    card.append(head, meta, bar, button);
    return card;
  }));
}

function navigate() {
  const page = location.hash.slice(1);
  const current = ["overview", "lessons", "progress"].includes(page) ? page : "overview";
  const titles = { overview: "Обзор", lessons: "Мои уроки", progress: "Мой прогресс" };
  for (const section of document.querySelectorAll(".page")) section.hidden = section.id !== `page-${current}`;
  for (const link of document.querySelectorAll("[data-page]")) {
    const active = link.dataset.page === current;
    link.classList.toggle("active", active);
    if (active) link.setAttribute("aria-current", "page"); else link.removeAttribute("aria-current");
  }
  $("#breadcrumb-page").textContent = titles[current];
  document.title = `${titles[current]} · English Knowledge Map`;
  $("#notifications").hidden = true;
  $("#notification-button").setAttribute("aria-expanded", "false");
  window.scrollTo({ top: 0, behavior: "instant" });
}

function openDialog(id) {
  if (id === "goal-dialog") $("#goal-form").elements.goal.value = String(state.goal);
  document.getElementById(id).showModal();
}

function showToast(message) {
  clearTimeout(toastTimeout);
  $("#toast").textContent = message;
  $("#toast").hidden = false;
  toastTimeout = setTimeout(() => { $("#toast").hidden = true; }, 4000);
}

function normalize(value) {
  return value.toLowerCase().replace(/[’‘]/g, "'").replace(/[.!?,]/g, "").replace(/\s+/g, " ").trim();
}

function startPractice(id) {
  const lesson = lessons.find((item) => item.id === id);
  practice = { id, questions: exercises[id] || exercises.travel, index: 0, correct: 0, selected: null, chosen: [], checked: false };
  $("#practice-title").textContent = id === "review" ? "Небольшая практика: since & for" : lesson?.title || "Пример практики";
  $("#practice-eyebrow").textContent = "КОРОТКАЯ ПРАКТИКА · CONNECTIONS";
  $("#notifications").hidden = true;
  $("#notification-button").setAttribute("aria-expanded", "false");
  renderQuestion();
  if (!$("#practice-dialog").open) $("#practice-dialog").showModal();
}

function renderQuestion() {
  const content = $("#practice-content");
  content.replaceChildren();
  const question = practice.questions[practice.index];
  const track = node("div", "quiz-progress");
  const fill = node("span");
  fill.style.width = `${practice.index / practice.questions.length * 100}%`;
  track.append(fill);
  const meta = node("div", "quiz-meta");
  meta.append(node("span", "", question.label), node("span", "", `${practice.index + 1} из ${practice.questions.length}`));
  const heading = node("h3", "quiz-prompt", question.prompt);
  heading.id = "quiz-question";
  content.append(track, meta, heading);
  if (question.type === "choice") {
    const options = node("div", "quiz-options");
    options.setAttribute("role", "group");
    options.setAttribute("aria-labelledby", "quiz-question");
    question.options.forEach((option, index) => {
      const button = node("button", "quiz-option", option);
      button.prepend(node("span", "", String.fromCharCode(65 + index)));
      button.setAttribute("aria-pressed", "false");
      button.addEventListener("click", () => {
        practice.selected = option;
        for (const item of options.children) item.setAttribute("aria-pressed", String(item === button));
        $("#quiz-action").disabled = false;
      });
      options.append(button);
    });
    content.append(options);
  } else if (question.type === "translate") {
    content.append(node("p", "quiz-hint", question.hint));
    const input = node("input", "quiz-input");
    input.id = "quiz-answer";
    input.setAttribute("aria-labelledby", "quiz-question");
    input.placeholder = "Твой ответ на английском";
    input.autocomplete = "off";
    input.maxLength = 250;
    input.addEventListener("input", () => { $("#quiz-action").disabled = !input.value.trim(); });
    input.addEventListener("keydown", (event) => {
      if (event.key === "Enter" && input.value.trim() && !practice.checked) checkAnswer();
    });
    content.append(input);
  } else {
    const answer = node("div", "word-answer");
    answer.id = "word-answer";
    answer.setAttribute("aria-label", "Твоё предложение. Нажми на слово, чтобы вернуть его.");
    const bank = node("div", "word-bank");
    bank.setAttribute("aria-label", "Слова для предложения");
    question.words.forEach((word, index) => {
      const chip = node("button", "word-chip", word);
      chip.addEventListener("click", () => {
        if (practice.checked) return;
        const position = practice.chosen.indexOf(index);
        if (position === -1) { practice.chosen.push(index); answer.append(chip); }
        else { practice.chosen.splice(position, 1); bank.append(chip); }
        $("#quiz-action").disabled = practice.chosen.length !== question.words.length;
      });
      bank.append(chip);
    });
    content.append(answer, bank, node("p", "quiz-hint", "Нажимай на слова в нужном порядке. Нажми ещё раз, чтобы вернуть слово."));
  }
  const feedback = node("div", "quiz-feedback");
  feedback.id = "quiz-feedback";
  feedback.setAttribute("aria-live", "polite");
  feedback.hidden = true;
  const button = node("button", "button button-dark dialog-submit", "Проверить ответ");
  button.id = "quiz-action";
  button.disabled = true;
  button.addEventListener("click", () => practice.checked ? nextQuestion() : checkAnswer());
  content.append(feedback, button);
}

function checkAnswer() {
  const question = practice.questions[practice.index];
  const answer = question.type === "choice" ? practice.selected : question.type === "translate" ? $("#quiz-answer").value : practice.chosen.map((index) => question.words[index]).join(" ");
  const correct = question.type === "translate" ? question.answers.includes(normalize(answer)) : normalize(answer) === question.answer;
  practice.checked = true;
  if (correct) practice.correct++;
  const feedback = $("#quiz-feedback");
  feedback.classList.toggle("wrong", !correct);
  feedback.replaceChildren(node("strong", "", correct ? "Да, всё верно!" : "Запомним на этом примере"), node("div", "", question.correct), node("p", "", question.explanation));
  feedback.hidden = false;
  for (const input of $("#practice-content").querySelectorAll(".quiz-option, .quiz-input, .word-chip")) input.disabled = true;
  $("#quiz-action").textContent = practice.index === practice.questions.length - 1 ? "Посмотреть результат" : "Следующее задание →";
  $("#quiz-action").focus();
}

function nextQuestion() {
  practice.index++;
  if (practice.index < practice.questions.length) {
    practice.selected = null;
    practice.chosen = [];
    practice.checked = false;
    renderQuestion();
    return;
  }
  state.sessions++;
  if (!state.completed.includes(practice.id)) {
    state.completed.push(practice.id);
    state.words += practice.correct;
    state.connections += practice.correct;
  }
  saveState();
  renderProgress();
  renderLessons();
  const result = node("div", "quiz-result");
  result.append(node("div", "result-mark", "✳"), node("h3", "", "Ещё один маленький шаг!"), node("p", "", practice.correct === practice.questions.length ? "Все ответы верные. Знакомые слова и правила стали чуть ближе." : "Практика завершена. Вернись к объяснениям и попробуй ещё раз, когда захочется."));
  const score = node("div", "result-score");
  score.append(node("strong", "", `${practice.correct} / ${practice.questions.length}`), node("span", "", "верных ответов"));
  const close = node("button", "button button-dark dialog-submit", "Вернуться к моему обучению");
  close.addEventListener("click", () => $("#practice-dialog").close());
  result.append(score, close);
  $("#practice-content").replaceChildren(result);
}

function previewPersonalLesson(lesson) {
  $("#practice-title").textContent = lesson.title;
  $("#practice-eyebrow").textContent = "ЛИЧНЫЙ УРОК · ТОЛЬКО ДЛЯ ТЕБЯ";
  const content = $("#practice-content");
  const words = node("div", "word-bank");
  for (const word of lesson.words) words.append(node("span", "word-chip", word));
  const button = node("button", "button button-dark dialog-submit", "Посмотреть пример практики");
  button.addEventListener("click", () => startPractice("example"));
  content.replaceChildren(node("p", "dialog-description", `Тема: ${lesson.topic}. Твои слова для будущей практики:`), words, node("p", "dialog-description", "Сейчас доступен демонстрационный пример упражнений. Он показывает, как будет выглядеть практика."), button);
  $("#practice-dialog").showModal();
}

document.addEventListener("click", (event) => {
  const open = event.target.closest("[data-open]");
  if (open) openDialog(open.dataset.open);
  const close = event.target.closest("[data-close]");
  if (close) close.closest("dialog").close();
  const start = event.target.closest("[data-practice]");
  if (start) startPractice(start.dataset.practice);
});

for (const dialog of document.querySelectorAll("dialog")) {
  dialog.addEventListener("click", (event) => {
    const rect = dialog.getBoundingClientRect();
    if (event.target === dialog && (event.clientX < rect.left || event.clientX > rect.right || event.clientY < rect.top || event.clientY > rect.bottom)) dialog.close();
  });
}

for (const button of document.querySelectorAll("[data-filter]")) {
  button.addEventListener("click", () => {
    lessonFilter = button.dataset.filter;
    for (const filter of document.querySelectorAll("[data-filter]")) {
      const active = filter === button;
      filter.classList.toggle("active", active);
      filter.setAttribute("aria-pressed", String(active));
    }
    renderLessons();
  });
}

$("#create-form").addEventListener("submit", (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const title = form.elements.title.value.trim();
  const words = [...new Set(form.elements.words.value.split(/[,;\n]+/).map((word) => word.trim()).filter(Boolean))].slice(0, 30);
  if (!title || !words.length) { showToast("Добавь название и хотя бы одно слово."); return; }
  if (state.personal.length >= 30) { showToast("В этом прототипе можно сохранить до 30 личных уроков."); return; }
  state.personal.unshift({ id: `personal-${crypto.randomUUID()}`, title, topic: form.elements.topic.value, words });
  saveState();
  form.reset();
  $("#create-dialog").close();
  lessonFilter = "all";
  for (const filter of document.querySelectorAll("[data-filter]")) {
    const active = filter.dataset.filter === "all";
    filter.classList.toggle("active", active);
    filter.setAttribute("aria-pressed", String(active));
  }
  renderLessons();
  location.hash = "lessons";
  showToast("Личный урок добавлен в твоё пространство.");
});

$("#goal-form").addEventListener("submit", (event) => {
  event.preventDefault();
  state.goal = Number(event.currentTarget.elements.goal.value);
  saveState();
  renderProgress();
  $("#goal-dialog").close();
  showToast("Цель обновлена. Двигайся в своём ритме.");
});

$("#notification-button").addEventListener("click", () => {
  const panel = $("#notifications");
  panel.hidden = !panel.hidden;
  $("#notification-button").setAttribute("aria-expanded", String(!panel.hidden));
});

document.addEventListener("click", (event) => {
  if (!event.target.closest(".notification-wrap")) {
    $("#notifications").hidden = true;
    $("#notification-button").setAttribute("aria-expanded", "false");
  }
});

document.addEventListener("keydown", (event) => {
  if (event.key === "Escape") {
    $("#notifications").hidden = true;
    $("#notification-button").setAttribute("aria-expanded", "false");
  }
});

$("#today-date").textContent = new Intl.DateTimeFormat("ru", { day: "numeric", month: "long", weekday: "short" }).format(new Date());
window.addEventListener("hashchange", navigate);
renderLessons();
renderProgress();
navigate();
