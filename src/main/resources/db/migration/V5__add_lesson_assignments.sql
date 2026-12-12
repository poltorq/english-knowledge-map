CREATE TABLE study_groups (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    teacher_id BIGINT NOT NULL REFERENCES users (id),
    name TEXT NOT NULL CHECK (TRIM(name) <> '')
);

CREATE TABLE group_members (
    group_id BIGINT NOT NULL REFERENCES study_groups (id),
    student_id BIGINT NOT NULL REFERENCES users (id),
    PRIMARY KEY (group_id, student_id)
);

CREATE TABLE lesson_assignments (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    lesson_id VARCHAR(64) NOT NULL REFERENCES lessons (id),
    group_id BIGINT REFERENCES study_groups (id),
    student_id BIGINT REFERENCES users (id),
    assigned_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT lesson_assignments_one_recipient_check CHECK (
        (group_id IS NOT NULL AND student_id IS NULL)
        OR (student_id IS NOT NULL AND group_id IS NULL)
    ),
    UNIQUE (group_id, lesson_id),
    UNIQUE (student_id, lesson_id)
);

CREATE INDEX study_groups_teacher_idx ON study_groups (teacher_id);
CREATE INDEX group_members_student_idx ON group_members (student_id, group_id);
CREATE INDEX lesson_assignments_lesson_idx ON lesson_assignments (lesson_id);
