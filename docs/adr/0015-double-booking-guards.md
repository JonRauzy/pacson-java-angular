# ADR 0015: Double booking is prevented by the database

Status: Accepted
Date: Date UNKNOWN (taken in an earlier conversation)

## Context

A teacher or a room must never have two sessions at the same time.

## Decision

PostgreSQL exclusion constraints (extension `btree_gist`) on teacher plus time range and room plus time range, ignoring CANCELED sessions. Overlaps for one student are checked in the service, after a pessimistic lock on the student row.

## Alternatives considered

- Check only in the service: races between two requests can slip through.

## Consequences

- The second of two simultaneous bookings fails with a database error. The code must turn it into "slot just taken".
- The error appears at flush or commit, so the code flushes inside a try block.
