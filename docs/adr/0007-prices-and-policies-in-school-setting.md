# ADR 0007: Prices and policies are global settings

Status: Accepted
Date: 2026-12-14

## Context

Theme prices are the same for all subjects. The first design put prices on the course.

## Decision

All prices, durations, notice hours, cancel hours and refund days live in `school_setting`. Subject has no price columns. Every payment keeps a snapshot of what was charged.

## Alternatives considered

- Prices on subject: rejected, prices are equal for all subjects.
- A global default with an optional price per subject: possible later with one nullable column and "subject price, else setting".

## Consequences

- One place to change a price. A change writes audit_log.
- Session stores `starts_at` and `ends_at`, so later changes to a duration do not alter booked sessions.
