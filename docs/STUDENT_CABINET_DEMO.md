# Student cabinet demo backend

The demo implements the student dashboard, lesson catalog and personal lessons,
topic connections, one complete multiple-choice practice, history, knowledge
statistics, and persisted profile settings under `/api/v1`.

## Authentication

In [Swagger UI](http://localhost:8080/swagger-ui/index.html), use **Try it out**
on the register or login endpoint first. The browser retains the session cookie
and Swagger UI reads the latest CSRF cookie before sending write requests.

Send `GET /api/hello` to obtain the `XSRF-TOKEN` cookie, then echo its value
in the `X-XSRF-TOKEN` header on subsequent write requests. Keep cookies enabled
when making requests from a browser or an API client.

Register with `POST /api/v1/auth/register` using `email`, `password`, and an
optional `role`. Use `STUDENT` or `TEACHER`. An omitted or `null` role defaults to
`STUDENT`. An unsupported role returns `400`.

```json
{
  "email": "teacher@example.test",
  "password": "Example!Password",
  "role": "TEACHER"
}
```

Registration returns `201` with `id`, `email`, and the saved `role`. The response
also starts a session with access to the API for that role.

Sign in with `POST /api/v1/auth/login` using `email` and `password`. A successful
login returns `200` and the account fields, including the saved role. Invalid
credentials return `401`.
Each browser receives its own `HttpOnly` session cookie. Registration and
login refresh the XSRF cookie, so use the latest value for write requests.

## Demonstration data

- Complete lesson: `demo-food-advice`
- Complete topic pair: `food-cooking` + `giving-advice`
- Connection mastery for Giving advice: Digital habits 48%, Travel & transport
  65%, Food & cooking 81%
- Knowledge totals, recommendations, streak, mastery, and dynamics are stable
  demonstration values.

Profiles, personal lessons, practice sessions, hint usage, answers, completion,
cancellation, lesson progress, and history are persisted in PostgreSQL. Flyway
creates the required tables and seed records.

## Shared quiz schema

Flyway migration `V4` adds `users`, `quiz_questions`, `quiz_options`,
`lesson_attempts`, and `student_answers`. It keeps the existing string lesson IDs
and uses them in the new foreign keys. Existing teacher lessons are initialized
as published using their last update time. Their author IDs can be filled in
when real accounts are available. Flyway migration `V5` adds `study_groups`,
`group_members`, and `lesson_assignments`.

The current demo practice continues to use `practice_sessions`,
`practice_answers`, and `DemoCatalog`. Published shared quizzes use the
questions and options submitted by their teacher.

## Publish a shared quiz

Send `POST /api/v1/teacher/lessons` from a teacher session with a CSRF token.
Register the account with the `TEACHER` role. Groups and their members are
provisioned in the database.
The teacher can publish to one of their groups or to one student from any of
their groups. Each request contains exactly one recipient.

```json
{
  "title": "Present Perfect",
  "assignment": { "groupId": 7 },
  "questions": [
    {
      "text": "I ___ never visited London.",
      "options": ["has", "have"],
      "correctOptionPosition": 2
    }
  ]
}
```

For an individual assignment, use `"assignment": { "studentId": 15 }`.
Option positions start at one. The backend returns `201` with `lessonId`,
`title`, `publishedAt`, and `questionCount`.

Recipients find the quiz in `GET /api/v1/lessons`. The details at
`GET /api/v1/lessons/{lessonId}` contain ordered `questions` with IDs, text,
and options. The correct option stays on the server. A student outside the
audience receives `404` for the lesson details.

## API

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/v1/teacher/lessons` | Publish a quiz and assign it to a group or student |
| GET | `/api/v1/student/dashboard` | Dashboard |
| GET, POST | `/api/v1/lessons` | List or create lessons |
| GET, PATCH | `/api/v1/lessons/{lessonId}` | Read a visible lesson or edit a personal lesson |
| GET | `/api/v1/practice/topics` | Vocabulary topics |
| GET | `/api/v1/practice/topics/{topicId}/connections` | Grammar connections |
| POST | `/api/v1/practice/sessions` | Start practice |
| GET | `/api/v1/practice/sessions/{sessionId}` | Restore practice state |
| POST | `/api/v1/practice/sessions/{sessionId}/exercises/{exerciseId}/hint` | Get and record a hint |
| POST | `/api/v1/practice/sessions/{sessionId}/answers` | Check an answer |
| POST | `/api/v1/practice/sessions/{sessionId}/complete` | Complete practice |
| POST | `/api/v1/practice/sessions/{sessionId}/cancel` | Cancel practice |
| GET | `/api/v1/practice/history` | Completed history |
| GET | `/api/v1/practice/history/{sessionId}` | Detailed result |
| GET | `/api/v1/knowledge/overview` | Knowledge summary |
| GET | `/api/v1/knowledge/vocabulary` | Vocabulary statistics |
| GET | `/api/v1/knowledge/grammar` | Grammar statistics |
| GET, PATCH, DELETE | `/api/v1/profile` | Profile operations |
| PATCH | `/api/v1/profile/learning` | Learning settings |
| PATCH | `/api/v1/profile/notifications` | Notification settings |

Hint retrieval intentionally uses POST because it records first use. Account
deletion returns HTTP 409 until Auth Service provides safe account deletion.

## Verification

Run the automated checks from the repository root:

```shell
./backend/gradlew -p backend check --no-daemon
```

The end-to-end API flow is covered by
`StudentCabinetDemoFlowIntegrationTest`. Tests use H2 in PostgreSQL compatibility
mode; the application itself uses PostgreSQL.

The teacher flow uses PostgreSQL because the correct-option foreign key checks
the complete question and its options at commit. To run
`TeacherLessonPostgresIntegrationTest`, set `EKM_TEACHER_TEST_DB_URL`,
`EKM_TEACHER_TEST_DB_USER`, and `EKM_TEACHER_TEST_DB_PASSWORD` for an empty
PostgreSQL test database and run:

```shell
./backend/gradlew -p backend test --tests '*TeacherLessonPostgresIntegrationTest'
```

## Known demo limitations

- No real Knowledge Graph or mastery calculation.
- Only one topic pair has exercises.
- No AI, OCR, file upload, or notifications delivery.
- Frontend code is not present in the `main` baseline and was not changed.
