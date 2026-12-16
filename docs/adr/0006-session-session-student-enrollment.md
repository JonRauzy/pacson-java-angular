# ADR 0006: Keep session, session_student and enrollment as three tables

Status: Accepted
Date: 2026-12-14

## Context

The team asked why session and enrollment cannot be merged, and whether session_participant is needed without individual lessons.

## Decision

Keep three tables: `session` (the event), `session_student` (one student's seat, renamed from session_participant) and `enrollment` (the ticket for a theme run).

## Alternatives considered

- Merge session and enrollment: rejected. A group lesson must be one row, otherwise the exclusion constraints on teacher and room reject the other students' rows. A price and a refund belong to a whole run, not to one lesson.
- Put the FC student on session and use enrollment for groups, with no seat table: fewer rows, but overlap checks and capacity become heavier queries, and workshops would need a new table.
- A separate consultation table: cleaner, but one more table.
- A list of participants in one column: rejected, no foreign keys and no per-student status.

## Consequences

- One mechanism for consultations, themes and later individual lessons or workshops.
- A bundle creates 16 seat rows. A CHECK requires exactly one of `enrollment_id` and `payment_id`.
