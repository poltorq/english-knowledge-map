CREATE TABLE student_profiles (
    student_key VARCHAR(320) PRIMARY KEY,
    email VARCHAR(320) NOT NULL UNIQUE,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    phone VARCHAR(32),
    english_level VARCHAR(2) NOT NULL,
    daily_goal_minutes INTEGER NOT NULL,
    streak_days INTEGER NOT NULL,
    learning_since DATE NOT NULL,
    practice_reminder BOOLEAN NOT NULL,
    weekly_summary BOOLEAN NOT NULL,
    new_teacher_lessons BOOLEAN NOT NULL
);

CREATE TABLE lessons (
    id VARCHAR(64) PRIMARY KEY,
    owner_key VARCHAR(320),
    source VARCHAR(16) NOT NULL,
    status VARCHAR(24) NOT NULL,
    title VARCHAR(120) NOT NULL,
    description VARCHAR(500) NOT NULL,
    teacher_name VARCHAR(160),
    progress INTEGER NOT NULL,
    words_count INTEGER NOT NULL,
    exercises_count INTEGER NOT NULL,
    due_date DATE,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    practice_available BOOLEAN NOT NULL,
    vocabulary_topic_id VARCHAR(64),
    grammar_topic_id VARCHAR(64)
);

CREATE TABLE practice_sessions (
    id VARCHAR(64) PRIMARY KEY,
    owner_key VARCHAR(320) NOT NULL,
    mode VARCHAR(16) NOT NULL,
    status VARCHAR(16) NOT NULL,
    vocabulary_topic_id VARCHAR(64) NOT NULL,
    grammar_topic_id VARCHAR(64) NOT NULL,
    lesson_id VARCHAR(64),
    current_position INTEGER NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE,
    cancelled_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_practice_session_lesson FOREIGN KEY (lesson_id) REFERENCES lessons(id)
);

CREATE TABLE practice_answers (
    id VARCHAR(64) PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL,
    exercise_id VARCHAR(64) NOT NULL,
    selected_option_id VARCHAR(16),
    correct BOOLEAN,
    hint_used BOOLEAN NOT NULL,
    answered_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_practice_answer_session FOREIGN KEY (session_id) REFERENCES practice_sessions(id),
    CONSTRAINT uk_practice_answer_exercise UNIQUE (session_id, exercise_id)
);

INSERT INTO student_profiles (
    student_key, email, first_name, last_name, phone, english_level,
    daily_goal_minutes, streak_days, learning_since, practice_reminder,
    weekly_summary, new_teacher_lessons
) VALUES (
    'demo-student@ekm.local', 'demo-student@ekm.local', 'Анна', 'Смирнова',
    '+79990000000', 'B2', 10, 8, DATE '2026-02-01', TRUE, TRUE, FALSE
);

INSERT INTO lessons (
    id, owner_key, source, status, title, description, teacher_name, progress,
    words_count, exercises_count, due_date, updated_at, practice_available,
    vocabulary_topic_id, grammar_topic_id
) VALUES
    ('demo-food-advice', NULL, 'TEACHER', 'NEW', 'Food & cooking',
     'Food vocabulary with practical advice', 'Елена Морозова', 0, 36, 3,
     DATE '2026-12-28', CURRENT_TIMESTAMP, TRUE, 'food-cooking', 'giving-advice'),
    ('demo-travel-essentials', NULL, 'TEACHER', 'IN_PROGRESS', 'Travel Essentials',
     'Travel vocabulary and grammar', 'Елена Морозова', 68, 32, 20,
     DATE '2026-12-28', CURRENT_TIMESTAMP, FALSE, 'travel-transport', 'present-perfect'),
    ('demo-digital-habits', NULL, 'TEACHER', 'NEW', 'Healthy digital habits',
     'Discuss digital routines and useful advice', 'Елена Морозова', 0, 28, 12,
     NULL, CURRENT_TIMESTAMP, FALSE, 'digital-habits', 'giving-advice'),
    ('demo-personal-reading', 'demo-student@ekm.local', 'PERSONAL', 'NEW',
     'My reading vocabulary', 'Personal words collected from reading', NULL, 0, 18, 0,
     NULL, CURRENT_TIMESTAMP, FALSE, NULL, NULL);
