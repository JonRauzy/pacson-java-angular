# API contract

Purpose: endpoints, roles and data formats. Last updated: 2026-12-15. Only decided facts are listed. Everything else is UNKNOWN and will be added when the endpoints are built.

## Conventions

- URL prefixes by role: `/api/student`, `/api/teacher`, `/api/admin`. Services also check ownership: a user only sees their own data.
- Weekdays are sent as text, `MONDAY` to `SUNDAY`. The database stores ISO numbers 1 to 7. The Angular app has one mapping to FullCalendar's 0 to 6.
- Money is sent in cents (integers).
- Times are real moments (UTC or with offset), except weekly availability, which is local Brussels time.
- Status values use the schema spelling, for example `CANCELED`.

## Decided endpoints

| Endpoint | Purpose | Roles |
|---|---|---|
| `GET /api/calendar?from=&to=` | One calendar endpoint. The content depends on the role | student, teacher, admin |
| Stripe webhook | Receives signed Stripe messages. Path UNKNOWN. Must be idempotent | Stripe only |

## Login

No passwords. The user asks for a one-time code by email, enters it, and stays logged in with a long-lived token. Endpoints and token format: UNKNOWN (Phase 2).

## Errors

- "Slot just taken": the exclusion constraint rejects a double booking and the API returns a clear conflict message. Status code: UNKNOWN.
- Other error formats: UNKNOWN.

## To define

Slots, booking, payment start, enrollment, cancellation, voucher, back office (subjects, themes, runs, teachers, settings), teacher availability, time off.
