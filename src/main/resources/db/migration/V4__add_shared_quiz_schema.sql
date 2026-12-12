CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('TEACHER', 'STUDENT')),
    CONSTRAINT users_normalized_email_check CHECK (email <> '' AND email = LOWER(TRIM(email)))
);

-- Preserve public lesson IDs and keep author IDs nullable for legacy lessons.
ALTER TABLE lessons ADD COLUMN created_by BIGINT REFERENCES users (id);
ALTER TABLE lessons ADD COLUMN created_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE lessons ADD COLUMN published_at TIMESTAMP WITH TIME ZONE;

-- The previous schema only recorded the last update time.
UPDATE lessons
SET created_at = updated_at,
    published_at = CASE WHEN source = 'TEACHER' THEN updated_at END;

ALTER TABLE lessons ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE lessons ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE lessons ADD CONSTRAINT lessons_publication_time_check
    CHECK (published_at >= created_at);
CREATE INDEX lessons_creator_idx ON lessons (created_by);

CREATE TABLE quiz_questions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    lesson_id VARCHAR(64) NOT NULL REFERENCES lessons (id) ON DELETE CASCADE,
    position INTEGER NOT NULL CHECK (position > 0),
    question_text TEXT NOT NULL CHECK (TRIM(question_text) <> ''),
    correct_option_position INTEGER NOT NULL CHECK (correct_option_position > 0),
    UNIQUE (lesson_id, position),
    UNIQUE (id, lesson_id)
);

CREATE TABLE quiz_options (
    question_id BIGINT NOT NULL REFERENCES quiz_questions (id) ON DELETE CASCADE,
    position INTEGER NOT NULL CHECK (position > 0),
    option_text TEXT NOT NULL CHECK (TRIM(option_text) <> ''),
    PRIMARY KEY (question_id, position)
);

-- Check the correct option at commit, after the importer has inserted the options.
ALTER TABLE quiz_questions ADD CONSTRAINT quiz_questions_correct_option_fk
    FOREIGN KEY (id, correct_option_position) REFERENCES quiz_options (question_id, position)
    ${quizCorrectOptionDeferral};

CREATE TABLE lesson_attempts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    lesson_id VARCHAR(64) NOT NULL REFERENCES lessons (id),
    student_id BIGINT NOT NULL REFERENCES users (id),
    started_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at TIMESTAMP WITH TIME ZONE CHECK (submitted_at >= started_at),
    correct_count INTEGER,
    question_count INTEGER,
    CONSTRAINT lesson_attempts_submission_score_check CHECK (
        (submitted_at IS NULL AND correct_count IS NULL AND question_count IS NULL)
        OR (
            submitted_at IS NOT NULL
            AND correct_count IS NOT NULL
            AND question_count IS NOT NULL
            AND question_count > 0
            AND correct_count BETWEEN 0 AND question_count
        )
    ),
    UNIQUE (lesson_id, student_id),
    UNIQUE (id, lesson_id)
);

CREATE INDEX lesson_attempts_student_idx ON lesson_attempts (student_id);

CREATE TABLE student_answers (
    attempt_id BIGINT NOT NULL,
    lesson_id VARCHAR(64) NOT NULL,
    question_id BIGINT NOT NULL,
    option_position INTEGER NOT NULL,
    PRIMARY KEY (attempt_id, question_id),
    FOREIGN KEY (attempt_id, lesson_id) REFERENCES lesson_attempts (id, lesson_id),
    FOREIGN KEY (question_id, lesson_id) REFERENCES quiz_questions (id, lesson_id),
    FOREIGN KEY (question_id, option_position) REFERENCES quiz_options (question_id, position)
);
