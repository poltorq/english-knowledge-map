# Схема базы данных English Knowledge Map

ER-диаграмма описывает текущую PostgreSQL-схему. В ней показаны все таблицы приложения, ключи и основные поля. Полный состав колонок и ограничений задают [миграции Flyway V1–V5](../../backend/src/main/resources/db/migration/).

```mermaid
erDiagram
    direction TB

    users {
        bigint id PK
        text email UK
        text password_hash
        text role
    }

    study_groups {
        bigint id PK
        bigint teacher_id FK
        text name
    }

    group_members {
        bigint group_id PK, FK
        bigint student_id PK, FK
    }

    lessons {
        varchar id PK
        bigint created_by FK "может быть пустым"
        varchar owner_key "владелец личного урока"
        varchar source
        varchar status
        varchar title
        varchar description
        timestamptz created_at
        timestamptz published_at
    }

    lesson_assignments {
        bigint id PK
        varchar lesson_id FK
        bigint group_id FK "для группового назначения"
        bigint student_id FK "для личного назначения"
        timestamptz assigned_at
    }

    quiz_questions {
        bigint id PK
        varchar lesson_id FK
        int position
        text question_text
        int correct_option_position FK
    }

    quiz_options {
        bigint question_id PK, FK
        int position PK
        text option_text
    }

    lesson_attempts {
        bigint id PK
        varchar lesson_id FK
        bigint student_id FK
        timestamptz started_at
        timestamptz submitted_at
        int correct_count
        int question_count
    }

    student_answers {
        bigint attempt_id PK, FK
        bigint question_id PK, FK
        varchar lesson_id FK
        int option_position FK
    }

    student_profiles {
        varchar student_key PK
        varchar email UK
        varchar first_name
        varchar last_name
        varchar english_level
    }

    practice_sessions {
        varchar id PK
        varchar owner_key
        varchar lesson_id FK "может быть пустым"
        varchar mode
        varchar status
        int current_position
    }

    practice_answers {
        varchar id PK
        varchar session_id FK
        varchar exercise_id
        varchar selected_option_id
        boolean correct
        timestamptz answered_at
    }

    users |o..o{ lessons : "автор"
    users ||..o{ study_groups : "ведёт"
    users ||--o{ group_members : "состоит"
    study_groups ||--o{ group_members : "включает"
    lessons ||..o{ lesson_assignments : "имеет назначения"
    study_groups |o..o{ lesson_assignments : "получает тест"
    users |o..o{ lesson_assignments : "получает лично"
    lessons ||..o{ quiz_questions : "содержит"
    quiz_questions ||--o{ quiz_options : "имеет варианты"
    quiz_options ||..o| quiz_questions : "правильный вариант"
    users ||..o{ lesson_attempts : "проходит"
    lessons ||..o{ lesson_attempts : "имеет попытки"
    lesson_attempts ||--o{ student_answers : "содержит ответы"
    quiz_questions ||--o{ student_answers : "получает ответы"
    quiz_options ||..o{ student_answers : "выбранный вариант"
    lessons |o..o{ practice_sessions : "демопрактика по уроку"
    practice_sessions ||..o{ practice_answers : "содержит ответы"
```

- **Назначения.** У урока может быть несколько назначений. В каждой строке заполнен либо `group_id`, либо `student_id`. В текущем API один запрос публикации создаёт одно назначение.
- **Попытки и ответы.** Пара `(lesson_id, student_id)` уникальна. Ответ привязан по `attempt_id` к попытке, а составные ключи проверяют, что вопрос относится к тому же уроку и выбранный вариант входит в этот вопрос. После сдачи схема хранит `submitted_at`, `correct_count` и `question_count`. API сдачи опубликованного теста пока отсутствует.
- **Данные демо.** Профили и существующая демопрактика используют строковые `student_key` и `owner_key`. У этих полей нет внешних ключей на `users.id`. Упражнения демопрактики берутся из `DemoCatalog`, а вопросы тестов преподавателя хранятся в `quiz_questions` и `quiz_options`.

[C4-диаграммы](c4.md) · [Контракт API демо](../STUDENT_CABINET_DEMO.md)
