UPDATE lessons
SET title = 'Healthy cooking habits',
    description = 'Learn useful cooking vocabulary and practise giving advice using should and shouldn''t.',
    words_count = 10,
    exercises_count = 3,
    updated_at = CURRENT_TIMESTAMP
WHERE id = 'demo-food-advice';
