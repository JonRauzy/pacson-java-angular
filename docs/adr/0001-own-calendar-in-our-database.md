# ADR 0001: Our database owns the calendar

Status: Accepted
Date: 2026-12-14 (decision taken earlier, date UNKNOWN; Acuity discussed on 2026-12-14)

## Context

The school uses a Squarespace button, email, a Google Sheet and Acuity. Acuity ends in July. Time is short, and the team might want to reuse Acuity's back office or calendars.

## Decision

Availability, sessions and bookings live in our PostgreSQL database. There is no Google Calendar sync. The app stands alone.

## Alternatives considered

- Google Calendar sync: rejected earlier by the team.
- Acuity as the source of availability: rejected. It would replace weekly availability, time off and the double-booking constraints, its model does not fit a run of 4 lessons, and Acuity ends in July.
- One-way push of our sessions to Acuity calendars: not ruled out. It could be added later with a nullable `external_calendar_id` on teacher and `external_appointment_id` on session. Nothing is added now.

## Consequences

- Full control of rules and double-booking protection in our database.
- No dependency on Acuity after July.
- A later Acuity bridge needs two new nullable columns and some code, not a redesign.
