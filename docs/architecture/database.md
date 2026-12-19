# Модель данных English Knowledge Map

Целевая модель MVP. PostgreSQL 17 хранит предметные данные; исходные учебные файлы хранятся в приватном Docker-томе.

[Рабочий лист](README.md) · [C4-диаграммы](c4.md)

## 1. Аккаунты и группы

```mermaid
erDiagram
    User {
        bigint id PK
        text email UK
        text password_hash
        text role
    }
    StudyGroup {
        bigint id PK
        bigint teacher_id FK
        text name
    }
    GroupMember {
        bigint group_id PK, FK
        bigint student_id PK, FK
    }
    GroupInvitation {
        bigint id PK
        bigint group_id FK
        text token_hash UK
        timestamptz created_at
        timestamptz revoked_at
    }
    GroupJoinRequest {
        bigint id PK
        bigint group_id FK
        bigint student_id FK
        text status
        timestamptz requested_at
        timestamptz decided_at
    }
    PasswordResetToken {
        bigint id PK
        bigint user_id FK
        text token_hash UK
        timestamptz expires_at
        timestamptz used_at
    }

    User ||..o{ StudyGroup : "ведёт"
    User ||--o{ GroupMember : "состоит"
    StudyGroup ||--o{ GroupMember : "включает"
    StudyGroup ||..o{ GroupInvitation : "имеет ссылки"
    StudyGroup ||..o{ GroupJoinRequest : "получает заявки"
    User ||..o{ GroupJoinRequest : "подаёт заявку"
    User ||..o{ PasswordResetToken : "восстанавливает пароль"
```

- **User.** Хранить нормализованный уникальный email, хеш пароля и роль STUDENT или TEACHER. Назначать роль по выбору при регистрации.
- **StudyGroup.** Привязывать группу к преподавателю, который её создал.
- **GroupInvitation.** Хранить хеш токена пригласительной ссылки. Преподаватель может отозвать ссылку.
- **GroupJoinRequest.** Хранить одну заявку на пару «группа — ученик». Статусы: PENDING, APPROVED, REJECTED.
- **GroupMember.** Создавать членство только после одобрения заявки владельцем группы. Использовать составной ключ (group_id, student_id).
- **PasswordResetToken.** Хранить хеш одноразового токена, срок действия и время использования.

Одобрять заявку и создавать членство в одной транзакции. Проверять роль и владельца группы на backend.

## 2. Уроки и учебные материалы

```mermaid
erDiagram
    User {
        bigint id PK
    }
    StudyGroup {
        bigint id PK
    }
    Lesson {
        varchar id PK
        bigint created_by FK
        text title
        text description
        text status
        timestamptz created_at
        timestamptz published_at
    }
    LessonAssignment {
        bigint id PK
        varchar lesson_id FK
        bigint group_id FK
        bigint student_id FK
        timestamptz assigned_at
    }
    LessonMaterial {
        bigint id PK
        varchar lesson_id FK
        text storage_key UK
        text original_name
        text mime_type
        bigint size_bytes
    }
    MaterialFile {
        text storage_key PK
    }
    KnowledgeTopic {
        bigint id PK
        text kind
        text name
    }
    KnowledgeItem {
        bigint id PK
        bigint topic_id FK
        text content
    }
    LessonKnowledgeItem {
        varchar lesson_id PK, FK
        bigint item_id PK, FK
    }
    LessonExercise {
        bigint id PK
        varchar lesson_id FK
        bigint vocabulary_item_id FK
        bigint grammar_item_id FK
        text question
        jsonb options
        int correct_option_id
        text hint
        text explanation
    }

    User ||..o{ Lesson : "создаёт"
    Lesson ||..o{ LessonAssignment : "назначается"
    StudyGroup |o..o{ LessonAssignment : "получает"
    User |o..o{ LessonAssignment : "получает лично"
    Lesson ||..o{ LessonMaterial : "содержит материалы"
    LessonMaterial ||..|| MaterialFile : "указывает на файл"
    KnowledgeTopic ||..o{ KnowledgeItem : "объединяет"
    Lesson ||--o{ LessonKnowledgeItem : "содержит"
    KnowledgeItem ||--o{ LessonKnowledgeItem : "входит в урок"
    Lesson ||..o{ LessonExercise : "содержит упражнения"
    KnowledgeItem ||..o{ LessonExercise : "лексика"
    KnowledgeItem ||..o{ LessonExercise : "грамматика"
```

| Сущность | Назначение |
|---|---|
| Lesson | Урок с названием, автором и состоянием публикации. |
| LessonAssignment | Назначение существующего урока одной группе или одному ученику. |
| LessonMaterial | Метаданные загруженного файла: имя, тип, размер и ключ хранения. |
| MaterialFile | Содержимое файла в Docker-томе; не таблица PostgreSQL. |
| KnowledgeTopic | Тема лексики или грамматики, например Travel или Present Perfect. |
| KnowledgeItem | Конкретное слово, выражение или грамматическое правило. |
| LessonKnowledgeItem | Связь урока с изучаемым элементом. |
| LessonExercise | Подтверждённое упражнение, сохранённое в уроке. |

- В LessonAssignment заполнять либо group_id, либо student_id.
- Разрешать работу с материалами только пользователям, которым доступен соответствующий ресурс.
- Извлекать лексику и грамматику из материала или добавлять их вручную. Генерировать упражнения через LLM API и сохранять в LessonExercise после подтверждения.
- Для задания с выбором ответа сохранять четыре варианта, один правильный вариант, подсказку и объяснение.

## 3. Практика и карта знаний

```mermaid
erDiagram
    User {
        bigint id PK
    }
    Lesson {
        varchar id PK
    }
    KnowledgeItem {
        bigint id PK
        bigint topic_id FK
    }
    LessonExercise {
        bigint id PK
        varchar lesson_id FK
    }
    StudentConnection {
        bigint student_id PK, FK
        bigint vocabulary_item_id PK, FK
        bigint grammar_item_id PK, FK
    }
    PracticeSession {
        varchar id PK
        bigint student_id FK
        varchar lesson_id FK
        text mode
        text status
        int current_position
        timestamptz started_at
        timestamptz completed_at
    }
    PracticeExercise {
        varchar id PK
        varchar session_id FK
        bigint lesson_exercise_id FK
        bigint vocabulary_item_id FK
        bigint grammar_item_id FK
        int position
        text question
        jsonb options
        int correct_option_id
        text hint
        text explanation
    }
    PracticeAnswer {
        varchar id PK
        varchar session_id FK
        varchar exercise_id FK, UK
        int selected_option_id
        boolean correct
        timestamptz answered_at
    }

    User ||--o{ StudentConnection : "имеет связи"
    KnowledgeItem ||--o{ StudentConnection : "лексика"
    KnowledgeItem ||--o{ StudentConnection : "грамматика"
    User ||..o{ PracticeSession : "начинает"
    Lesson |o..o{ PracticeSession : "практикуется"
    PracticeSession ||..o{ PracticeExercise : "содержит задания"
    LessonExercise |o..o{ PracticeExercise : "используется"
    KnowledgeItem ||..o{ PracticeExercise : "лексика"
    KnowledgeItem ||..o{ PracticeExercise : "грамматика"
    PracticeSession ||..o{ PracticeAnswer : "содержит ответы"
    PracticeExercise ||..o| PracticeAnswer : "проверяется"
```

| Сущность | Назначение |
|---|---|
| StudentConnection | Персональная связь слова и грамматического правила. |
| PracticeSession | Одно прохождение практики учеником. |
| PracticeExercise | Вопрос и варианты, зафиксированные для конкретного прохождения. |
| PracticeAnswer | Выбранный вариант, результат проверки и время ответа. |

- Привязывать практику к аккаунту ученика через student_id.
- Для практики по уроку указывать lesson_id. Для практики по сочетанию лексики и грамматики связь с уроком необязательна.
- Копировать подтверждённое упражнение в PracticeExercise при запуске практики. lesson_exercise_id обязателен при использовании упражнения урока. Для практики выбранной пары без урока он может отсутствовать.
- Хранить правильный ответ на сервере. Передавать его клиенту только после проверки ответа.
- Не создавать повторный PracticeAnswer при повторной проверке одного задания. Проверять, что exercise_id относится к указанной сессии.
- Не создавать дубликаты StudentConnection для одного ученика и одной пары элементов.

### Расчёт mastery

1. Выбрать проверенные ответы текущего ученика по нужному элементу или сочетанию лексики и грамматики.
2. Отсортировать ответы от новых к старым и взять последние пять. Если ответов меньше пяти, взять все имеющиеся.
3. Разделить число правильных ответов на число выбранных ответов и умножить на 100%.
4. При отсутствии ответов показать «Нет данных».

Пример: для Travel + Present Perfect ученик правильно выполнил 4 из 5 последних заданий — 80%. Для Food + Present Perfect — 2 из 5, то есть 40%. При выборе другой лексической темы PostgreSQL отбирает другую группу ответов, поэтому проценты грамматики меняются.

## 4. Ключи и связи

- PK — первичный ключ, FK — внешний ключ, UK — уникальное значение.
- 1—N: один урок содержит несколько материалов или упражнений.
- M—N: один ученик может состоять в нескольких группах, в каждой группе может быть несколько учеников. Связь хранится в GroupMember.
- 1—1: один LessonMaterial соответствует одному MaterialFile; одно проверенное PracticeExercise имеет один PracticeAnswer.

## 5. Миграции

Целевая модель расширяет существующие миграции Flyway. Существующие таблицы тестов и демопрактики не удаляются без переноса данных. При переходе на целевую модель привязать личные уроки, профили и практику к users.id; объединить хранение упражнений и ответов с сохранением истории. Текущие миграции остаются источником фактической физической схемы.
