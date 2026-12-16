# Setup

Purpose: how to prepare a developer machine and the environment variables the app reads. Last updated: 2026-12-15.

## Machine

| Item | Value |
|---|---|
| Operating system | Windows 11 |
| Editor | VS Code |
| JDK | 25 (Temurin on PATH; Oracle JDK used by Maven through `JAVA_HOME`) |
| Build tool | Maven 3.9.14 |

## Project

Created with Spring Initializr:
- Maven, Java 25, newest stable Spring Boot
- Group `be.pacson`, artifact `pacson-booking`, package `be.pacson.booking`
- Main class `PacsonBookingApplication`

Dependencies now: Web, Validation, Actuator, Data JPA, PostgreSQL Driver.

Added later:
- Flyway: `spring-boot-starter-flyway` and `flyway-database-postgresql`
- Spring Security in Phase 2
- Stripe Java SDK in Phase 3

`spring-boot-docker-compose` is not used unless the team agrees.

## Database settings (proposed)

- Flyway creates and changes the tables. Hibernate only checks them (`spring.jpa.hibernate.ddl-auto=validate`).
- `spring.jpa.open-in-view=false`.

## Environment variables

All configuration comes from environment variables. Names are UNKNOWN unless listed.

| Variable | Purpose | Status |
|---|---|---|
| `ADMIN_EMAIL` | Email of the first admin, read by the seeder | proposed |
| Database URL, user, password | PostgreSQL connection | UNKNOWN |
| Stripe secret key and webhook secret | Stripe access and signature check | UNKNOWN |

## Profiles

- `dev`: a seeder inserts test data (several teachers, parents, children, a run).
- Production: no test data.

## Repositories

Two Git repositories: backend and frontend. The documentation lives in the backend repository.
