# Open questions

Purpose: questions waiting for an answer from the school or the team. Last updated: 2026-12-15.

## For the school

1. If a theme run cannot continue, are students refunded in full, and in what form (card or voucher)? Today the rule is "refund through Stripe or voucher, reason RUN_CANCELED".
2. If a student is sick, can the lesson be rescheduled, and under which rule?
3. Does a parent see all children in one calendar, or switch between children?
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
4. Which Stripe event types does the app handle? List each with what changes in our database.
5. Login design for Phase 2: tables for one-time codes and long-lived tokens, code lifetime, attempt limits, how long a user stays logged in.
6. Is there an extra login step for ADMIN accounts later?
7. Should a deleted time off write audit_log (TIME_OFF_DELETED)?
8. Is the first admin created from `ADMIN_EMAIL` by a seeder?
9. Should `currency` be `varchar(3)` instead of `char(3)`?
