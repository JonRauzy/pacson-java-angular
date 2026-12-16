# ADR 0002: First version covers consultations and group themes only

Status: Accepted
Date: 2026-12-14

## Context

After a team meeting the team decided to focus on what is needed first, because of the time limit. Individual lessons and packs were already modelled.

## Decision

Build the first consultation (FC) and group themes only. Remove individual_pack_offer, individual_pack, the session type INDIVIDUAL, `session_participant.individual_pack_id`, `course.individual_available` and the setting `cancel_hours_individual`.

## Alternatives considered

- Keep the individual tables but unused: rejected, dead tables confuse readers.
- Build everything: rejected for time reasons.

## Consequences

- Fewer tables and rules, no credit counting.
- Adding individual lessons or workshops later is additive: new tables and a new `session_type` value through Flyway migrations. `session_type` stays a text column for this reason.
- Another team or internship can build them.
