# ADR 0017: Slots start every 15 minutes

Status: Accepted
Date: 2026-12-14

## Context

Slots were first planned on a 30-minute grid. A 45-minute lesson, possible in future, does not fit it.

## Decision

`slot_step_minutes = 15` in `school_setting`. The code reads the setting and never hard-codes the step.

## Alternatives considered

- 30 minutes: rejected, it blocks future 45-minute lessons.

## Consequences

- More start times are offered.
- Changing the step later is a settings change, not a refactor.
