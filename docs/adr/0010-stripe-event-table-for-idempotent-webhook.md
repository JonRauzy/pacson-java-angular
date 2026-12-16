# ADR 0010: A stripe_event table protects the webhook

Status: Accepted
Date: 2026-12-15

## Context

Stripe can deliver the same message twice. Handling it twice would confirm a booking twice.

## Decision

The table `stripe_event` stores each handled event id with a unique constraint. The insert is the first step, in the same transaction as the booking confirmation. A duplicate is skipped. The table keeps its own int id.

## Alternatives considered

- Use payment status plus a pessimistic lock in every handler: no extra table, but every handler needs its own check.
- Use the Stripe event id as primary key: works, but with an id we assign ourselves, Spring Data's `save()` may update instead of insert, so a duplicate would not throw. It also breaks the rule that all ids are int.

## Consequences

- One generic guard for all event types.
- Handlers contain only business logic.
- The table has no relations. It is a log.
