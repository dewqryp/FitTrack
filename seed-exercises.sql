
INSERT INTO exercises (
    id,
    name,
    description,
    muscle_group,
    equipment,
    created_by_id
)
SELECT
    gen_random_uuid(),
    exercise.name,
    exercise.description,
    exercise.muscle_group,
    exercise.equipment,
    users.id
FROM users
CROSS JOIN (
    VALUES
    ('Bench Press', 'Barbell bench press targeting the chest.', 'Chest', 'Barbell'),
    ('Incline Dumbbell Press', 'Incline dumbbell press targeting the upper chest.', 'Chest', 'Dumbbells'),
    ('Squat', 'Barbell back squat targeting the legs.', 'Quadriceps', 'Barbell'),
    ('Deadlift', 'Conventional deadlift targeting the posterior chain.', 'Back', 'Barbell'),
    ('Pull-up', 'Bodyweight vertical pulling exercise.', 'Back', 'Pull-up bar'),
    ('Lat Pulldown', 'Cable pulldown targeting the latissimus dorsi.', 'Back', 'Cable machine'),
    ('Barbell Row', 'Bent-over barbell row targeting the back.', 'Back', 'Barbell'),
    ('Barbell Curl', 'Standing barbell curl targeting the biceps.', 'Biceps', 'Barbell'),
    ('Triceps Pushdown', 'Cable pushdown targeting the triceps.', 'Triceps', 'Cable machine'),
    ('Dumbbell Shoulder Press', 'Seated dumbbell press targeting the shoulders.', 'Shoulders', 'Dumbbells'),
    ('Lateral Raise', 'Dumbbell lateral raise targeting the side deltoids.', 'Shoulders', 'Dumbbells'),
    ('Leg Press', 'Machine leg press targeting the quadriceps.', 'Quadriceps', 'Leg press machine'),
    ('Leg Curl', 'Machine leg curl targeting the hamstrings.', 'Hamstrings', 'Leg curl machine'),
    ('Calf Raise', 'Standing calf raise targeting the calves.', 'Calves', 'Calf raise machine'),
    ('Plank', 'Isometric core exercise.', 'Core', 'Bodyweight')
) AS exercise(name, description, muscle_group, equipment)
WHERE users.email = 'pomidorkaniga228@gmail.com'
AND NOT EXISTS (
    SELECT 1
    FROM exercises existing
    WHERE existing.name = exercise.name
      AND existing.created_by_id = users.id
);
