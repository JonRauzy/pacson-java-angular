# Open questions

Purpose: questions waiting for an answer from the school or the team. Last updated: 2026-12-18.

## For the school

1. If a theme run cannot continue, are students refunded in full, and in what form (card or voucher)? Today the rule is "refund through Stripe or voucher, reason RUN_CANCELED".
2. If a student is sick, can the lesson be rescheduled, and under which rule?
3. Does a parent see all children in one calendar, or switch between children? (The proposed API returns all children and lets the frontend filter.)
4. Are the courses also shown on the Squarespace site?
5. What is the default refund form, card or voucher? The admin can choose per case, but the default is UNKNOWN.
6. How many months is a voucher valid (`voucher_validity_months`)?
7. What is the first consultation price (`consultation_price_cents`)?
8. What retention periods apply to accounts, payments and reviews?
9. Can the student or parent read the consultation review text?
10. Is it acceptable that a dependant who is really an adult stays on a parent's account until someone changes it (no date of birth stored)?
11. When a student's account is erased and a voucher has credit left, is a manual refund by the admin acceptable?
12. Can the school accept a subject saved as an inactive draft without a teacher?

## For the team

1. Does `weekly_availability` need an `active` flag, or is `valid_until` enough?
2. Is `setting_value` stored as `int`? (proposed, not confirmed)
3. Add `audit_log.details` to record old and new values? (proposed, not confirmed)
4. Which Stripe event types does the app handle? List each with what changes in our database. The webhook path is left for later.
5. First password of a teacher created by the admin: a set-password email (a short-lived code, the admin never knows the password) or a temporary password (forced change at first login).
6. First admin: created from `ADMIN_EMAIL` by a seeder. How does the first admin get a password (environment variable or a set-password email)?
7. Is there an extra login step for ADMIN accounts later?
8. Should a deleted time off write audit_log (TIME_OFF_DELETED)?
9. Should `currency` be `varchar(3)` instead of `char(3)`?
10. Values for login (proposed in ADR 0019, to confirm): password 8 to 72 characters, code of 6 digits valid 10 minutes with 5 attempts, token valid 14 days, no refresh tokens. Is it acceptable that a token stays valid after a password change?
11. Rules on GitHub for `main` and `develop`: protect against direct pushes, require a PR and one approval, require a passing build, no force pushes, merge `develop` into `main` with a merge commit (not squash). The ruleset is disabled today.
12. Pom version mismatches (validation starter pinned to 4.1.0 under parent 4.2.0, jjwt artifacts on 0.12.3 and 0.12.6, explicit PostgreSQL version, Flyway and Actuator absent). Left as is until the Docker work is done.
13. Review the position of `policy` in the dependency chain (plain values in, plain answer out) when the first policy is written.
14. One long-lived branch per intern is the current decision. Revisit at a sprint retrospective if merge conflicts become a problem.

## Decided on 2026-12-18

- `SecurityConfig` lives in `common/config`.
- `Role` is a separate enum file, `user/account/Role.java`.
- Setup values follow the code: `com.pacsonmusicschool.backend`, class `App`, one monorepo.
- The Stripe webhook path stays UNKNOWN for now.
