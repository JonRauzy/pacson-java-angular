# ADR 0005: One table links teachers to subjects, with a role

Status: Accepted
Date: 2026-12-15

## Context

Each subject has one primary teacher (gives the FC, shown on the booking page) and backup teachers. Themes were proposed by the primary, but they belong to the subject. If the primary is unavailable, the new primary needs a video.

## Decision

The table `teacher_subject` holds all teachers of a subject with `role` PRIMARY or BACKUP and `video_url`. A partial unique index allows at most one PRIMARY per subject. A CHECK requires a video for every PRIMARY. `subject` has no teacher column.

## Alternatives considered

- `subject.primary_teacher_id` NOT NULL plus a backup table: the database guarantees a primary exists, but queries for "subjects of this teacher" need two parts, and a draft subject cannot exist without a teacher.
- Video on subject: rejected, it would show the old primary after a change.
- One video per teacher: rejected, a teacher can be primary of two subjects with two videos.

## Consequences

- Simple queries.
- The database cannot guarantee that an active subject has a primary. The service and the admin screen must (see `docs/business-rules.md`, "Primary teacher changes").
- A subject can be saved inactive without teachers.
