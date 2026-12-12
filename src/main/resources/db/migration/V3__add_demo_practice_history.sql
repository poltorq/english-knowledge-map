INSERT INTO practice_sessions (
    id, owner_key, mode, status, vocabulary_topic_id, grammar_topic_id, lesson_id,
    current_position, created_at, completed_at, cancelled_at
) VALUES
    ('demo-history-food-advice', 'demo-student@ekm.local', 'CUSTOM', 'COMPLETED',
     'food-cooking', 'giving-advice', NULL, 4,
     TIMESTAMP '2026-12-08 10:00:00', TIMESTAMP '2026-12-08 10:04:00', NULL),
    ('demo-history-travel-perfect', 'demo-student@ekm.local', 'CUSTOM', 'COMPLETED',
     'travel-transport', 'present-perfect', NULL, 4,
     TIMESTAMP '2026-12-05 15:00:00', TIMESTAMP '2026-12-05 15:05:00', NULL),
    ('demo-history-digital-past', 'demo-student@ekm.local', 'CUSTOM', 'COMPLETED',
     'digital-habits', 'past-simple', NULL, 4,
     TIMESTAMP '2026-12-02 18:00:00', TIMESTAMP '2026-12-02 18:06:00', NULL);

INSERT INTO practice_answers (
    id, session_id, exercise_id, selected_option_id, correct, hint_used, answered_at
) VALUES
    ('demo-answer-food-1', 'demo-history-food-advice', 'food-advice-1', 'b', TRUE, TRUE,
     TIMESTAMP '2026-12-08 10:01:00'),
    ('demo-answer-food-2', 'demo-history-food-advice', 'food-advice-2', 'a', TRUE, FALSE,
     TIMESTAMP '2026-12-08 10:02:00'),
    ('demo-answer-food-3', 'demo-history-food-advice', 'food-advice-3', 'd', TRUE, FALSE,
     TIMESTAMP '2026-12-08 10:03:00'),
    ('demo-answer-travel-1', 'demo-history-travel-perfect', 'travel-perfect-1', 'b', TRUE, FALSE,
     TIMESTAMP '2026-12-05 15:01:00'),
    ('demo-answer-travel-2', 'demo-history-travel-perfect', 'travel-perfect-2', 'a', FALSE, TRUE,
     TIMESTAMP '2026-12-05 15:02:00'),
    ('demo-answer-travel-3', 'demo-history-travel-perfect', 'travel-perfect-3', 'b', TRUE, FALSE,
     TIMESTAMP '2026-12-05 15:03:00'),
    ('demo-answer-digital-1', 'demo-history-digital-past', 'digital-past-1', 'b', TRUE, FALSE,
     TIMESTAMP '2026-12-02 18:01:00'),
    ('demo-answer-digital-2', 'demo-history-digital-past', 'digital-past-2', 'a', FALSE, TRUE,
     TIMESTAMP '2026-12-02 18:02:00'),
    ('demo-answer-digital-3', 'demo-history-digital-past', 'digital-past-3', 'a', FALSE, FALSE,
     TIMESTAMP '2026-12-02 18:03:00');
