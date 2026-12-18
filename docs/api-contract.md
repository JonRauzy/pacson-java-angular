# API contract

Purpose: endpoints, roles and data formats. Last updated: 2026-12-18. Everything marked (proposed) is not yet agreed with the team. Everything else is UNKNOWN and will be added when the endpoints are built.

## Conventions

- URL prefixes by role: `/api/student`, `/api/teacher`, `/api/admin`. `/api/student` is for accounts with role CUSTOMER. Services also check ownership: a user only sees their own data. The teacher id and the account id come from the token, never from the request.
- Weekdays are sent as text, `MONDAY` to `SUNDAY`. The database stores ISO numbers 1 to 7. The Angular app has one mapping to FullCalendar's 0 to 6.
- Money is sent in cents (integers).
- Times are real moments (UTC or with offset), except weekly availability, which is local Brussels time.
- Status values use the schema spelling, for example `CANCELED`.
- Calendar calls need `from` and `to`. Maximum range 62 days (proposed).
- A calendar entry (`CalendarEntryDTO`): `sessionId`, `sessionType`, `status`, `subject {id, name}`, `teacher {id, name}`, `room`, `startsAt`, `endsAt`, `lessonNumber`, `themeRunId`, `themeName`. Student entries add `student {id, firstName}`. Teacher entries add `studentCount`. Admin entries add both (proposed).

## Teacher (sees only their own data) (proposed)

| Endpoint                                        | Purpose                                                                                                                                                            |
| ----------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `GET /api/teacher/calendar?from=&to=`           | Own booked sessions with subject, type, room and student count. Also returns the availability windows so the UI can draw them                                      |
| `GET /api/teacher/sessions/{id}/students`       | Student list of one session: first name, last name, age group. No email or telephone (GDPR minimum)                                                                |
| `GET /api/teacher/free-slots?from=&to=`         | Empty slots: windows minus time off minus sessions                                                                                                                 |
| `GET/POST/PUT/DELETE /api/teacher/availability` | Weekly windows. A one-off opening has `validFrom = validUntil`                                                                                                     |
| `GET/POST/DELETE /api/teacher/time-off`         | Block a range. Clicking an empty slot sends `POST` with that range. If it overlaps booked sessions, the response lists them as a warning and the admin is notified |

## Student (adult or parent) (proposed)

| Endpoint                                              | Purpose                                                                                                                                                                                                       |
| ----------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `GET /api/student/students`                           | The account's students, for the child filter                                                                                                                                                                  |
| `GET /api/student/calendar?from=&to=&studentId=`      | Booked sessions. Without `studentId` it returns all students of the account, each entry carrying its student. The frontend filters by child                                                                   |
| `GET /api/student/lessons/upcoming`                   | The list of following booked lessons (status BOOKED, from now, sorted by date)                                                                                                                                |
| `GET /api/student/subjects`                           | Bookable subjects: active, with an active primary teacher and a video                                                                                                                                         |
| `GET /api/student/subjects/{id}/free-slots?from=&to=` | `FreeSlotDTO`: `startsAt`, `endsAt`, subject, primary teacher (name, video). The room is not shown                                                                                                            |
| `POST /api/student/consultations`                     | Body: `studentId`, `subjectId`, `startsAt`. Creates the session, the PENDING payment and the hold. Returns `holdExpiresAt` and the Stripe `checkoutUrl`. A double booking returns the "slot just taken" error |

## Admin (proposed)

| Endpoint                                                                                                                                | Purpose                                                                                           |
| --------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- |
| `GET /api/admin/calendar?from=&to=` with filters `teacherId`, `subjectId`, `roomId`, `studentId`, `themeRunId`, `sessionType`, `status` | Overview of everything. A room view is the `roomId` filter, so there is no separate room schedule |
| `GET /api/admin/subjects/{id}/teachers`                                                                                                 | Teachers of a subject (nested URL, decided)                                                       |

## Login (proposed paths)

Login is email + password. The backend returns a token after login. Token format: UNKNOWN.

| Endpoint                                | Purpose                                                 | Public    |
| --------------------------------------- | ------------------------------------------------------- | --------- |
| `POST /api/auth/register`               | Create a CUSTOMER account and email a verification code | yes       |
| `POST /api/auth/verify-email`           | Enter the code, sets `email_verified_at`                | yes       |
| `POST /api/auth/login`                  | Email + password, returns the token                     | yes       |
| `POST /api/auth/password-reset/request` | Email a reset code                                      | yes       |
| `POST /api/auth/password-reset/confirm` | Code + new password                                     | yes       |
| `POST /api/auth/change-password`        | Old and new password                                    | logged in |

## Stripe webhook

Public, signature-verified, reads the raw body, idempotent. Path: UNKNOWN (left for later). It lives in `payment/stripeevent`.

## Errors

- Errors are returned as `ApiError` with an `ErrorCode`, produced by one `GlobalExceptionHandler` (proposed).
- "Slot just taken": the exclusion constraint rejects a double booking and the API returns a clear conflict message. Status code 409 (proposed).
- Other status codes: not found 404, forbidden 403, booking rule violated 422 (proposed).

## To define

Slots for group runs, booking a theme or bundle, cancellation, voucher, back office (subjects, themes, runs, teachers, settings), review writing.
