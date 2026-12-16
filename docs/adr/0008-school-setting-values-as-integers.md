# ADR 0008: Settings values are integers

Status: Proposed
Date: 2026-12-15

## Context

All current settings are whole numbers: minutes, hours, days, months and cents. A text column accepts typos such as "1 5".

## Decision

`setting_value` is an `int`, NOT NULL, >= 0.

## Alternatives considered

- Text parsed by the code: flexible, but errors appear late.
- One row with one typed column per setting: fully typed, but every new setting needs a migration.

## Consequences

- The database rejects non-numbers.
- A future non-numeric setting needs a migration (for example a nullable text column).
- Not yet confirmed by the team.
