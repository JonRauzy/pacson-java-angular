# Pacson Booking

A web app for Pacson Music School in Brussels. It replaces the Squarespace button, booking by email and Google Sheet and Acuity (Acuity ends in July).

Status: development started. The database design is documented. How to run the app: see `docs/setup.md` (Docker work is in progress).

## What the app does

- Students (adults, or children through a parent account) book a **first consultation** with the teacher of a subject. It lasts 60 minutes, is paid, and the teacher writes a review afterwards.
- After the consultation and the review, a student can buy **themes** of that subject. A theme is 4 weekly group lessons of 90 minutes. A bundle gives 4 different themes under one payment.
- Teachers set their weekly availability and time off, and see their own calendar.
- The admin manages subjects, themes, teachers, runs, settings and prices, sees an overview calendar with filters, and can override rules.
- Payment goes through Stripe Checkout. Refunds go back to the card or as vouchers.

Out of scope for now: individual lessons, lesson packs, workshops.

## Users

| User                      | Can do                                                                                                  |
| :------------------------ | :------------------------------------------------------------------------------------------------------ |
| Student (adult or parent) | Register, log in with email and password, book, pay, cancel, see the calendar per student               |
| Teacher                   | Edit own availability and time off, see own calendar and student lists, write reviews                   |
| Admin                     | Create teachers, subjects, themes and runs, edit settings and prices, override rules, see all calendars |

## Tech

Java 25, Spring Boot 4.2, PostgreSQL, Flyway (planned), Stripe (planned), Angular with FullCalendar. One Spring Boot application in `backend/`. One Git repository with `backend/`, `frontend/`, `docs/`, `db/` and `proxy/`.

## Code structure (backend)

Base package `com.pacsonmusicschool.backend`. The code is split by feature, and inside each feature there is one folder per entity. Each entity folder holds only the files it needs: `Xxx` (entity), `XxxRepository`, `XxxService`, `XxxDTO`, `XxxController`. Example: `scheduling/seat` has no controller because it has no endpoint.

| Package        | Folders                                                        |
| -------------- | -------------------------------------------------------------- |
| `user`         | account (with `Role`), student, teacher                        |
| `auth`         | login, registration, verification codes, JWT                   |
| `catalog`      | subject, theme, room, teachersubject                           |
| `availability` | weekly, timeoff                                                |
| `scheduling`   | themerun, session, seat, review                                |
| `enrollment`   | enrollment                                                     |
| `payment`      | payment, refund, voucher, stripeevent                          |
| `policy`       | SchoolSetting and the booking rules (`...Policy`)              |
| `calendar`     | read-only services, DTOs and controllers. No entities          |
| `audit`        | AuditLog                                                       |
| `common`       | exception, config (including `SecurityConfig`), helpers, clock |

Dependency direction: payment -> enrollment -> scheduling -> availability, catalog, policy. `calendar` only reads. Nothing outside `payment` calls payment. Reasons: `docs/adr/0018-package-by-feature-one-folder-per-entity.md`.

## Documentation

| Document                     | Content                                              |
| :--------------------------- | :--------------------------------------------------- |
| `docs/setup.md`              | Machine setup, environment variables, Git workflow   |
| `docs/database/schema.md`    | Tables, rules, relations                             |
| `docs/business-rules.md`     | Prices, bookings, refunds, vouchers, login, policies |
| `docs/adr/`                  | One page per design decision                         |
| `docs/api-contract.md`       | Endpoints and roles                                  |
| `docs/gdpr-register.md`      | Personal data and erasure                            |
| `docs/glossary.md`           | Technical words in plain English                     |
| `docs/open-questions.md`     | Questions still open                                 |
| `docs/definition-of-done.md` | Checklist per ticket                                 |

## Team

Three interns on a three-month internship, working with Scrum. One handles the backend and coordination, one reviews all Java code and is on the backend and deployment, one builds the Angular frontend and some backend. Each intern works on one long-lived branch and opens pull requests to `develop` (see `docs/setup.md`).
