# ADR 0003: Rename course to subject

Status: Accepted
Date: 2026-12-14

## Context

The team met on 2026-12-14 and wanted clearer words.

## Decision

The table `course` becomes `subject`, `course_id` becomes `subject_id` everywhere, and `teacher_course` becomes `teacher_subject`.

## Alternatives considered

- Keep `course`: rejected by the team.

## Consequences

- Renaming before any code exists is cheap.
- All documents and diagrams use `subject`.
