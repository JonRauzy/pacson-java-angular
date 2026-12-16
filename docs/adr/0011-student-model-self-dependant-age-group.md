# ADR 0011: Students are SELF or DEPENDANT, with an age group and no date of birth

Status: Accepted
Date: 2026-12-15

## Context

Parents book for children. GDPR requires care with minors. The team does not want to store dates of birth.

## Decision

Keep `relationship` (SELF, DEPENDANT) and `age_group` (UNDER13, TEENUPTO18, ADULT) with CHECK rules. A parent does not need a student row. Children never log in.

## Alternatives considered

- SELF and DEPENDANT only: rejected, adults could sit under a parent account and nothing protects children.
- Store date of birth: rejected by the team (data minimisation).
- Store a fixed age group with automatic updates: impossible without a date of birth.

## Consequences

- The system cannot know when a child grows up. A person changes the age group by hand. This is an accepted risk, listed in the GDPR register.
- Proposed rules, not yet confirmed: a partial unique allows one SELF per account, the parent may move a child between UNDER13 and TEENUPTO18, an admin override moves the same student row to the adult's own account at adulthood, and a yearly email reminds parents.
