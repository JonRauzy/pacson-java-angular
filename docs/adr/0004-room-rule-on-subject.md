# ADR 0004: Room rule stored on subject and room

Status: Accepted
Date: 2026-12-14

## Context

Some subjects need a fixed room: Drums, Vocals, Violin and Electric guitar use C, Production uses A. All others use A, B, then C. We first had a table `course_room` with a composite foreign key from session, so the database refused a wrong room.

## Decision

Add `subject.required_room_id` (nullable) and `room.priority` (A=1, B=2, C=3). If the subject has a required room, sessions use it. Otherwise the first free active room by priority is used. Delete the table `course_room`.

## Alternatives considered

- Keep the table `subject_room` with a composite FK: safest, the database enforces the room rule, but one more table.
- A text list of rooms on subject: rejected, a list cannot have foreign keys.

## Consequences

- Simpler schema. A new room or subject is one new row.
- The database no longer refuses a Drums session in room A. The service checks it.
- If a subject ever needs "C or D", create a `subject_room` table in a migration and copy the data from `required_room_id`.
