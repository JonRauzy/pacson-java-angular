# Setup

Purpose: how to prepare a developer machine, the environment variables the app reads, and the Git workflow. Last updated: 2026-12-18.

## Machine

| Item             | Value                                                              |
| ---------------- | ------------------------------------------------------------------ |
| Operating system | Windows 11                                                         |
| Editor           | VS Code                                                            |
| JDK              | 25 (Temurin on PATH; Oracle JDK used by Maven through `JAVA_HOME`) |
| Build tool       | Maven 3.9.14, started with `.\mvnw.cmd`                            |

## Project

Created with Spring Initializr by Jon, to test Docker. One repository (monorepo): `backend/`, `frontend/`, `docs/`, `db/`, `proxy/`, and `docker-compose.yml` at the root.

Backend:

- Maven, Java 25, Spring Boot 4.2.0 (parent)
- groupId `com.pacsonmusicschool`, artifactId `backend`
- Base package `com.pacsonmusicschool.backend`, main class `App`
- Dependencies now: Spring MVC (`spring-boot-starter-webmvc`), Data JPA, PostgreSQL driver, Validation, Security, JWT (jjwt), Lombok
- Not added yet: Flyway, Actuator, Stripe Java SDK
- The pom has known version mismatches (validation starter, jjwt artifacts, an explicit PostgreSQL version). They stay as they are until the Docker work is done. See `docs/open-questions.md`.

`spring-boot-docker-compose` is not used unless the team agrees.

## Database settings (proposed)

- Flyway creates and changes the tables. Hibernate only checks them (`spring.jpa.hibernate.ddl-auto=validate`).
- `spring.jpa.open-in-view=false`.
- No application start until the first Flyway migration exists. Until then, compile only (`.\mvnw.cmd clean compile`).

## Environment variables

All configuration comes from environment variables. Names are UNKNOWN unless listed.

| Variable                             | Purpose                                      | Status   |
| ------------------------------------ | -------------------------------------------- | -------- |
| `ADMIN_EMAIL`                        | Email of the first admin, read by the seeder | proposed |
| First admin password                 | How the first admin gets a password          | OPEN     |
| `JWT_SECRET`                         | Secret that signs login tokens               | proposed |
| Database URL, user, password         | PostgreSQL connection                        | UNKNOWN  |
| Stripe secret key and webhook secret | Stripe access and signature check            | UNKNOWN  |

## Profiles

- `dev`: a seeder inserts test data (several teachers, parents, children, a run).
- Production: no test data.

## Git workflow

- `main` stays clean. It receives a pull request (PR) from `develop` after a feature is done.
- `develop` is the integration branch. Every PR from a personal branch goes to `develop`.
- Each intern has one long-lived branch: `Elena`, `jon`, `julie`.
- Every morning, on your branch: `git fetch origin`, then `git merge origin/develop`. This brings the others' work to you. It does not send your work anywhere.
- When a piece is finished: run `.\mvnw.cmd clean compile`, push your branch, open a PR to `develop`. Jon reviews it.
- Stay in your own package. Never merge another person's branch.
- PRs are opened by hand. The GitHub ruleset is disabled, so nothing enforces these rules yet. They are a team agreement.
- Merging `develop` into `main` uses a merge commit, not a squash (proposed). See `docs/open-questions.md`.
