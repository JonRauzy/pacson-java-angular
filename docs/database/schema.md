# Database schema

Purpose: facts about every table, column, rule and relation. The reasons behind decisions are in `docs/adr/`. Booking and money flows are in `docs/business-rules.md`.

Last updated: 2026-12-21. Status: design only, no SQL yet. Diagrams are in Figma (crow's foot notation). 19 tables. `verification_code` is deferred to Phase 2 and is not part of this design.

Lines marked **[PENDING]** were proposed during the design and are not yet confirmed by the team.

## How to read this page

- `PK` = primary key, the column that identifies one row. All PK ids are `int`, NOT NULL, generated identity (the database numbers the rows 1, 2, 3...).
- `FK` = foreign key, a column that points to the PK of another table. Example: `session.room_id = 3` points to room C.
- CHECK = a rule the database tests on every insert and update. Example: `ends_at > starts_at`.
- Unique = no two rows may share the value. A partial unique only applies to rows that match a condition.
- Crow's foot: `1` exactly one, `0..1` zero or one, `0..N` zero or many, `1..N` one or many. Example: `account 1 ---- 0..N student` means every student has exactly one account, and an account has zero, one or many students.
- Spelling in code and data: `CANCELED`, `enrollment`, `DEPENDENT`.
- Rows with money or history are never deleted. People are anonymised (personal data replaced) instead.
- Rule of thumb for where a rule lives: the database enforces what is invalid by definition (keys, uniqueness, single-row CHECKs, exclusion constraints). The service enforces rules that depend on settings, time or other rows (notice periods, refund windows, capacity, unlock).

## The layers

| Layer             | Tables                                                                             | Meaning                                    |
| ----------------- | ---------------------------------------------------------------------------------- | ------------------------------------------ |
| People and config | account, student, teacher, school_setting, audit_log                               | Who uses the app, global settings, history |
| Catalogue         | subject, theme, teacher_subject, room                                              | What the school offers. No dates           |
| Calendar          | weekly_availability, time_off, theme_run, session, enrollment, consultation_review | Who is where, and when                     |
| Money             | payment, refund, voucher, stripe_event                                             | Who paid for what                          |

Three words are easy to mix up:

- `session` = the event (teacher + room + time). Example: Piano lesson 1 of run 14, Tuesday 18:00-19:30, room A.
- `enrollment` = one student's place in one session. A first consultation is 1 row, a theme is 4 rows (one per lesson), a bundle is 16 rows. Run 14 with 10 students has 40 rows (4 sessions x 10).
- `payment` = what was paid, by one account, for one or more enrollments.

## Where tables live in code

Packages follow ADR 0018, base package `com.pacsonmusicschool.backend`.

| Package        | Tables                                                       |
| -------------- | ------------------------------------------------------------ |
| `user`         | account (with the `Role` enum), student, teacher             |
| `auth`         | no table in Phase 1 (`verification_code` arrives in Phase 2) |
| `catalog`      | subject, theme, room, teacher_subject                        |
| `availability` | weekly_availability, time_off                                |
| `scheduling`   | theme_run, session, consultation_review (folder `review`)    |
| `enrollment`   | enrollment                                                   |
| `payment`      | payment, refund, voucher, stripe_event                       |
| `policy`       | school_setting                                               |
| `audit`        | audit_log                                                    |

## Timestamp policy

| Columns                                        | Tables                                                                                                   |
| ---------------------------------------------- | -------------------------------------------------------------------------------------------------------- |
| created_at + updated_at                        | account, student, weekly_availability, session, theme_run                                                |
| created_at only                                | time_off, enrollment, payment (plus `paid_at`), refund, voucher (plus `expires_at`), consultation_review |
| none (admin-only edits, recorded in audit_log) | teacher, teacher_subject, subject, theme, room                                                           |
| special                                        | school_setting (`updated_at`), audit_log (`created_at`), stripe_event (`processed_at`)                   |

Rule: a row gets `updated_at` if a customer or teacher can edit it, or if its status changes and no dedicated timestamp records the change (for example session and theme_run). Rows changed only by the system keep `created_at` plus their own time columns (`paid_at`, `canceled_at`, `hold_expires_at`, `expires_at`). If only the admin edits a row, `audit_log` records the change.

## People and config

### account

- PK id (int, NOT NULL)
- email (varchar(254), NOT NULL)
- email_verified_at (TIMESTAMPTZ, nullable, set when verified)
- password_hash (varchar(100), nullable)
- first_name (varchar(100), NOT NULL)
- last_name (varchar(100), NOT NULL)
- telephone (varchar(30), nullable)
- role (varchar(20), NOT NULL, CUSTOMER/TEACHER/ADMIN)
- active (boolean, NOT NULL, default true)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)
- last_login_at (TIMESTAMPTZ, nullable)
- anonymized_at (TIMESTAMPTZ, nullable)
- privacy_policy_accepted_at (TIMESTAMPTZ, nullable)
- privacy_policy_version (varchar(30), nullable)

RULES

- Unique on `lower(email)`: Anna@x.be and anna@x.be are the same address.
- CHECK role in (CUSTOMER, TEACHER, ADMIN). There is no SYSTEM account: jobs and seeds use a null actor.
- CHECK `role <> 'CUSTOMER' OR (privacy_policy_accepted_at IS NOT NULL AND privacy_policy_version IS NOT NULL)`. Teachers and admins accept the policy at first login. The service blocks them until they do.
- Login is email + password. Only the BCrypt hash is stored in `password_hash` (60 characters, the column has room for more). The plain password is never stored or logged. Example: Anna has `$2a$10$...`. Eva, created by the admin, has `password_hash` NULL until she gets a password, and cannot log in before that.
- Password length is 8 to 72 characters (BCrypt reads only the first 72 bytes). Checked in the service **[PENDING]**.
- The token after login is a JWT, valid 14 days, not stored in the database **[PENDING]**.
- Phase 1: `email_verified_at` stays NULL and login does not check it. Phase 2 adds the table `verification_code` by migration: a code then sets `email_verified_at`, confirms an email change and resets a password. Until then there is no self-service password reset: the admin sets a new password by hand **[PENDING]**.
- Phase 1 email change: applied directly, only after the current password is entered **[PENDING]**. From Phase 2 a code goes to the new address and a notice to the old one.
- In Java, `role` is the enum `Role` in its own file (`user/account/Role.java`). Admin is `role = ADMIN`, not a separate entity. `/api/student` is for CUSTOMER accounts.
- Public registration creates CUSTOMER accounts only. The admin creates TEACHER accounts (account row + teacher row in one transaction).
- The first ADMIN is created by a Java seeder at startup, using the environment variable `ADMIN_EMAIL`, only if no admin exists. How the first admin gets a password is OPEN **[PENDING]**.
- Anonymising: names replaced, telephone null, `password_hash` null, email replaced by a unique placeholder, `anonymized_at` set. The row is never deleted.
- Example: Anna (account 1, CUSTOMER), Marc (account 2, CUSTOMER), Eva (account 3, TEACHER), Steffi (account 4, ADMIN).

### student

- PK id (int, NOT NULL)
- FK account_id (int, NOT NULL)
- first_name (varchar(100), NOT NULL)
- last_name (varchar(100), NOT NULL)
- relationship (varchar(20), NOT NULL, SELF/DEPENDENT)
- age_group (varchar(20), NOT NULL, UNDER13/TEENUPTO18/ADULT)
- active (boolean, NOT NULL, default true)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)
- anonymized_at (TIMESTAMPTZ, nullable)

RULES

- CHECK: SELF requires ADULT. DEPENDENT requires UNDER13 or TEENUPTO18.
- Partial unique (account_id) WHERE relationship = 'SELF': at most one adult per account **[PENDING]**.
- Names are always filled, so the participant list of a session reads them from `student` alone. For a SELF student the service keeps the names equal to the account names: changing the account name updates the SELF student in the same transaction. The database cannot check this equality.
- A parent who does not attend needs no student row.
- Children never log in. Only the account does.
- No date of birth is stored. The age group is set by hand.
- Changing a DEPENDENT between UNDER13 and TEENUPTO18: the parent may do it alone, and it writes audit_log (actor null, the owner is `student.account_id`) **[PENDING]**.
- A DEPENDENT who becomes an adult: the same student row is moved by an admin override to the adult's own account (`account_id` changes, relationship = SELF, age_group = ADULT), with an audit_log row. History, reviews and unlocks stay with the person **[PENDING]**.
- Once a year an email asks the parent to check the age groups **[PENDING]**.
- No cascading delete. Students are anonymised.
- Index: (account_id).
- Example: student 1 = Anna (account 1, SELF, ADULT). Student 2 = Lea (account 2 = Marc, DEPENDENT, UNDER13). Marc attends nothing, so he has no student row.

### teacher

- PK id (int, NOT NULL)
- FK account_id (int, NOT NULL, unique)
- bio (text, nullable)
- photo_url (varchar(500), nullable)
- profile_consent_at (TIMESTAMPTZ, nullable)
- active (boolean, NOT NULL, default true)

RULES

- Unique (account_id) already gives its index.
- Created and edited by the admin only. Changes go to audit_log (TEACHER_CREATED, TEACHER_UPDATED, TEACHER_DISABLED).
- The linked account must have `role = TEACHER` (service check).
- `profile_consent_at` is the consent for showing bio and photo publicly.

### school_setting

- PK id (int, NOT NULL)
- setting_key (varchar(100), NOT NULL, unique)
- setting_value (int, NOT NULL, >= 0) **[PENDING]**
- description (text, nullable)
- updated_at (TIMESTAMPTZ, NOT NULL)
- FK updated_by_account_id (int, nullable, null = seeded by Flyway or a system job)

RULES

- Unique (setting_key). An unknown or missing key stops the application at startup.
- Values are whole numbers: minutes, hours, days, months, and prices in cents. Range checks (for example `slot_step_minutes > 0`) are in the service.
- Seeded by Flyway with `updated_by_account_id` NULL.
- Keys: slot_step_minutes, booking_min_notice_hours, hold_minutes, consultation_duration_minutes, group_duration_minutes, cancel_hours_consultation, theme_refund_days_before_first_lesson, voucher_validity_months, consultation_price_cents, theme_price_cents, theme_bundle_price_cents.
- Seeded values known so far: slot_step_minutes = 15, consultation_duration_minutes = 60, group_duration_minutes = 90, theme_price_cents = 18500, theme_bundle_price_cents = 65500, booking_min_notice_hours = 48, cancel_hours_consultation = 48, theme_refund_days_before_first_lesson = 7, hold_minutes = about 15. consultation_price_cents and voucher_validity_months: UNKNOWN.
- Every change writes an audit_log row (PRICE_CHANGE for prices, SETTING_CHANGE for the rest).
- Prices are settings, not columns on subject or theme. Every payment keeps the amounts actually charged, so a later price change never rewrites history.

### audit_log

- PK id (int, NOT NULL)
- FK actor_account_id (int, nullable, null = system job)
- action (varchar(50), NOT NULL, for example BOOKING_OVERRIDE, PRICE_CHANGE)
- entity_type (varchar(50), NOT NULL)
- entity_id (int, NOT NULL)
- details (varchar(500), nullable, for example "theme_price_cents 18500 -> 19000", never medical) **[PENDING]**
- reason (varchar(500), nullable, never medical)
- created_at (TIMESTAMPTZ, NOT NULL)

RULES

- Insert only: no update, no delete.
- Index (entity_type, entity_id): "what happened to this booking or this refund".
- Written for every admin override, every setting or price change, every refund or voucher created by an admin, and every admin edit of subject, theme, teacher (create, update, disable), teacher_subject (including PRIMARY_CHANGE), room and theme_run (create, cancel).
- This table is the only history of "who did it". Other tables (for example refund) do not store the actor.
- Example actions: BOOKING_OVERRIDE, PRICE_CHANGE, SETTING_CHANGE, PRIMARY_CHANGE, SUBJECT_UPDATE, THEME_UPDATE, TEACHER_CREATED, TEACHER_UPDATED, TEACHER_DISABLED, ROOM_UPDATE, RUN_CANCELED, REFUND_CREATED, VOUCHER_CREATED. TIME_OFF_DELETED is optional **[PENDING]**.
- Example: Steffi (account 4) refunds Anna's late theme: one audit row, action BOOKING_OVERRIDE, entity_type REFUND, entity_id = the refund id, actor 4.

## Catalogue

### room

- PK id (int, NOT NULL)
- name (varchar(50), NOT NULL, unique; A, B, C for now)
- priority (int, NOT NULL, unique; A=1, B=2, C=3)
- active (boolean, NOT NULL, default true)

RULES

- Free rooms are tried in priority order. Inactive rooms are skipped.
- If a subject has no required room, `RoomAssignmentPolicy` tries the active rooms in priority order. Example: Piano on Tuesday 18:00 with A busy gets B (priority 2).
- Adding room D = one new row with priority 4. No code change.

### subject

- PK id (int, NOT NULL)
- name (varchar(100), NOT NULL, unique)
- description (text, nullable)
- FK required_room_id (int, nullable, null = any room by priority)
- active (boolean, NOT NULL, default true)

RULES

- Unique (name).
- Service: an ACTIVE subject must have exactly one PRIMARY teacher in teacher_subject. An inactive draft may have none (for example "Harp, planned for autumn").
- Service: if `required_room_id` is set, every session of the subject uses that room. Example: Drums = room C, Production = room A, Piano = null.
- `RoomAssignmentPolicy` reads this column. If the required room is busy or inactive, the booking fails. There is no fallback to another room. The policy never contains subject names such as "Drums".
- Index: (required_room_id).

### theme

- PK id (int, NOT NULL)
- FK subject_id (int, NOT NULL)
- position (int, NOT NULL, 1-4)
- name (varchar(100), NOT NULL)
- description (text, nullable)
- active (boolean, NOT NULL, default true)

RULES

- Unique (subject_id, position). CHECK position between 1 and 4.
- "Exactly four themes per subject" is checked in the service.
- A theme belongs to the subject, not to a teacher. A new primary teacher teaches the existing themes.

### teacher_subject

- PK id (int, NOT NULL)
- FK teacher_id (int, NOT NULL)
- FK subject_id (int, NOT NULL)
- role (varchar(10), NOT NULL, PRIMARY/BACKUP)
- video_url (varchar(500), nullable)

RULES

- Unique (teacher_id, subject_id): one role per teacher per subject.
- CHECK role in (PRIMARY, BACKUP).
- Partial unique (subject_id) WHERE role = 'PRIMARY': at most one primary per subject.
- CHECK `role <> 'PRIMARY' OR video_url IS NOT NULL`: a primary always has a video. A backup's video is optional but recommended, so promotion is instant.
- Example: Piano has Eva (PRIMARY, video) and Louis (BACKUP). Louis is also PRIMARY of Drums.
- Service rules: see `docs/business-rules.md`, section "Primary teacher changes".
- Index: (subject_id), which serves primaries and backups. (teacher_id) is covered by the unique.

## Calendar

### theme_run

- PK id (int, NOT NULL)
- FK theme_id (int, NOT NULL)
- min_students (int, NOT NULL, default 10, flexible)
- max_students (int, nullable)
- status (varchar(20), NOT NULL, OPEN/CONFIRMED/RUNNING/COMPLETED/CANCELED)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)

RULES

- CHECK min_students >= 1. CHECK max_students >= min_students when set.
- A run has no dates. Its dates are its 4 sessions.
- Cancelling a run: the service cancels its sessions and enrollments and creates refund rows with reason RUN_CANCELED.
- Index (theme_id, status).

### weekly_availability

- PK id (int, NOT NULL)
- FK teacher_id (int, NOT NULL)
- day_of_week (int, NOT NULL, 1-7, ISO: Monday = 1)
- start_time (TIME, NOT NULL, Brussels local time)
- end_time (TIME, NOT NULL)
- valid_from (DATE, NOT NULL)
- valid_until (DATE, nullable, null = no end)
- active (boolean, NOT NULL, default true) **[PENDING]** (the team has not decided whether this table needs a flag at all, because closing a window uses `valid_until`)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)

RULES

- CHECK day_of_week between 1 and 7. CHECK end_time > start_time. CHECK valid_until >= valid_from when set.
- Two windows of the same teacher must not overlap (same weekday, overlapping times, overlapping valid periods). Checked in the service; an exclusion constraint may follow.
- Several windows per day are fine (Saturday 09:00-12:00 and 14:00-18:00).
- A one-off opening has valid_from = valid_until.
- Plain TIME in Brussels time, so "Tuesday 14:00" stays 14:00 when the clocks change.
- To change a schedule, close the old window with `valid_until` and add a new one.
- Free slots are calculated, never stored: windows valid on that date, minus time_off, minus sessions, cut on `slot_step_minutes`. The length comes from school_setting.
- A window has no type and belongs to the teacher, not to a subject.
- Teachers edit their own windows. The admin is notified.
- Index (teacher_id, day_of_week).

### time_off

- PK id (int, NOT NULL)
- FK teacher_id (int, NOT NULL)
- starts_at (TIMESTAMPTZ, NOT NULL)
- ends_at (TIMESTAMPTZ, NOT NULL)
- note (varchar(500), nullable, non-medical only)
- created_at (TIMESTAMPTZ, NOT NULL)

RULES

- CHECK ends_at > starts_at.
- The note is visible to the admin and the teacher, never to students. The screen shows a placeholder saying so. There is no reason field (GDPR).
- Hard delete is allowed (no financial value). There is no edit: a change is a delete and a new row.
- The database does not block a time off that overlaps booked sessions. The service finds them and notifies the admin and the backup teachers of the subjects where this teacher is primary. The admin override flow handles the students.
- A time off removes the overlapping time from free slots immediately.
- Index (teacher_id, starts_at).

### session

- PK id (int, NOT NULL)
- FK teacher_id (int, NOT NULL)
- FK subject_id (int, NOT NULL)
- FK room_id (int, NOT NULL)
- FK theme_run_id (int, nullable)
- lesson_number (int, nullable, 1-4)
- session_type (varchar(20), NOT NULL, GROUP_LESSON/FIRST_CONSULTATION)
- starts_at (TIMESTAMPTZ, NOT NULL)
- ends_at (TIMESTAMPTZ, NOT NULL)
- status (varchar(20), NOT NULL, SCHEDULED/COMPLETED/CANCELED)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)

RULES

- Unique (theme_run_id, lesson_number). Rows with nulls never clash.
- CHECK ends_at > starts_at. CHECK lesson_number between 1 and 4 when set.
- CHECK session_type in (GROUP_LESSON, FIRST_CONSULTATION). CHECK status in (SCHEDULED, COMPLETED, CANCELED).
- CHECK GROUP_LESSON requires theme_run_id and lesson_number NOT NULL. FIRST_CONSULTATION requires both null.
- Exclusion constraints (extension `btree_gist`, created in the first migration), ignoring CANCELED rows: teacher_id + time range, and room_id + time range. They make a double booking impossible.
- Service: a GROUP_LESSON's subject = the subject of the run's theme, and its teacher = the subject's primary at creation. A FIRST_CONSULTATION's teacher = the subject's primary, with the consultation duration.
- Service: a teacher replacement must be a BACKUP of that subject and free at that time.
- Service: room = `subject.required_room_id` if set, otherwise the first free active room by `room.priority`.
- Service: a run has exactly four lessons, in date order. The duration is read from school_setting when the session is created and stored in `ends_at`.
- Moving a lesson changes the dates only. Cancelling sets CANCELED.
- Indexes: (teacher_id, starts_at), (theme_run_id), (subject_id). Room and teacher ranges are covered by the exclusion constraints.

### enrollment

- PK id (int, NOT NULL)
- FK session_id (int, NOT NULL)
- FK student_id (int, NOT NULL)
- FK payment_id (int, NOT NULL)
- status (varchar(20), NOT NULL, PENDING_PAYMENT/BOOKED/CANCELED)
- hold_expires_at (TIMESTAMPTZ, nullable)
- canceled_at (TIMESTAMPTZ, nullable)
- created_at (TIMESTAMPTZ, NOT NULL)

RULES

- Partial unique (session_id, student_id) WHERE status in (PENDING_PAYMENT, BOOKED). It also blocks Anna buying run 14 twice.
- CHECK hold_expires_at NOT NULL when PENDING_PAYMENT. CHECK canceled_at NOT NULL when CANCELED.
- One row per student per session: 1 for a first consultation, 4 for a theme, 16 for a bundle. The 4 rows of one theme (same student, same run through `session.theme_run_id`) are created, confirmed and cancelled in one transaction (service rule). A bundle = 4 different themes, one payment (service check).
- Theme share = (`amount_cents` + `voucher_discount_cents`) / number of themes in the payment (1 for THEME, 4 for THEME_BUNDLE). The remainder goes to the highest `theme_run_id` of the payment. The share is never stored. A theme refund is one share.
- Capacity (`max_students`) = rows on lesson 1 of the run in PENDING_PAYMENT or BOOKED, counted under a lock on the `theme_run` row, so two students cannot take the last seat together.
- CANCELED covers student cancellation, expired holds and cancelled runs. The refund row gives the reason.
- Unlock = a consultation_review exists for this student and subject (enrollment, then session.subject_id).
- Indexes: (session_id), (student_id), (payment_id), and partial (hold_expires_at) WHERE status = PENDING_PAYMENT, for the cleanup job. PostgreSQL does not index foreign keys by itself.
- Example: Anna's theme = enrollments 60 to 63 (sessions 1 to 4 of run 14, payment 101, BOOKED). Marc's bundle for Lea = 16 rows on payment 102, 16375 cents per theme. If the bundle price were 65501 the shares are 16375, 16375, 16375, 16376.

### consultation_review

- PK id (int, NOT NULL)
- FK enrollment_id (int, NOT NULL, unique)
- FK teacher_id (int, NOT NULL, the author)
- review_text (text, NOT NULL)
- created_at (TIMESTAMPTZ, NOT NULL)

RULES

- Unique (enrollment_id): one review per consultation.
- Service: the enrollment's session is FIRST_CONSULTATION and COMPLETED, and `teacher_id` = `session.teacher_id`.
- A review is never edited. A correction is an admin override with an audit_log row.
- Unlock = a review exists for this student and subject (enrollment, then session.subject_id).
- Deleted on erasure. The enrollment row stays and is anonymised through the student.
- Index (teacher_id).

## Money

### payment

- PK id (int, NOT NULL)
- FK payer_account_id (int, NOT NULL, the parent or the adult student)
- FK voucher_id (int, nullable, the voucher used)
- payment_type (varchar(30), NOT NULL, CONSULTATION/THEME/THEME_BUNDLE)
- amount_cents (int, NOT NULL, >= 0, what Stripe charges)
- voucher_discount_cents (int, NOT NULL, default 0, >= 0)
- currency (varchar(3), NOT NULL, default 'EUR') **[PENDING]** (the first draft used char(3), which often fails Hibernate validation)
- status (varchar(30), NOT NULL, PENDING/PAID/FAILED/EXPIRED/PARTIALLY_REFUNDED/REFUNDED)
- stripe_checkout_session_id (varchar(255), nullable, unique)
- stripe_payment_intent_id (varchar(255), nullable, unique)
- created_at (TIMESTAMPTZ, NOT NULL)
- paid_at (TIMESTAMPTZ, nullable)

RULES

- Unique (stripe_checkout_session_id), unique (stripe_payment_intent_id).
- CHECK status in (PAID, PARTIALLY_REFUNDED, REFUNDED) requires paid_at NOT NULL.
- CHECK voucher_id is null if and only if voucher_discount_cents = 0.
- CHECK amount_cents = 0 requires voucher_id NOT NULL.
- Discount = the smaller of the voucher's remaining amount and the total due. Stripe's minimum charge in EUR is 0.50: if the card part would be 1 to 49 cents, the service lowers the discount so the card pays at least 50 cents. Example: total 18500, voucher 18480 would leave 20 cents, so the discount is 18000, the card pays 500 and 480 stays on the voucher **[PENDING]**. If the card part is 0, Stripe is skipped and the payment is PAID in the same transaction.
- On EXPIRED or FAILED the service restores `voucher.remaining_amount_cents`.
- Only the Stripe webhook sets PAID. The success page never does.
- PARTIALLY_REFUNDED and REFUNDED come from the sum of SUCCEEDED refunds only.
- Nothing outside the payment package calls Stripe.
- Indexes: (payer_account_id), (voucher_id), (status, created_at) for the cleanup job.

### refund

- PK id (int, NOT NULL)
- FK payment_id (int, NOT NULL)
- refund_method (varchar(20), NOT NULL, STRIPE/VOUCHER)
- amount_cents (int, NOT NULL, > 0)
- reason (varchar(30), NOT NULL, CUSTOMER_CANCEL/TEACHER_SICK/RUN_CANCELED/PAYMENT_AFTER_EXPIRY/ADMIN_OVERRIDE)
- status (varchar(20), NOT NULL, SUCCEEDED/PENDING/FAILED)
- stripe_refund_id (varchar(255), nullable, unique)
- FK issued_voucher_id (int, nullable, unique, the voucher created by this refund)
- created_at (TIMESTAMPTZ, NOT NULL)

RULES

- CHECK STRIPE requires issued_voucher_id null. VOUCHER requires issued_voucher_id NOT NULL and stripe_refund_id null.
- Service: the sum of SUCCEEDED and PENDING refunds per payment <= `amount_cents` + `voucher_discount_cents`.
- Service: the sum of STRIPE refunds per payment <= `amount_cents`. The part paid with a voucher can only be refunded as a new voucher.
- Voucher refunds are SUCCEEDED immediately.
- An admin-created refund writes an audit_log row (the override action, entity REFUND, refund id). That row is the history. The refund table stores no actor.
- Index (payment_id).
- Example: Steffi refunds Anna's late theme: refund 5 (18500, VOUCHER, ADMIN_OVERRIDE, SUCCEEDED) plus an audit row with actor Steffi.

### voucher

- PK id (int, NOT NULL)
- code (varchar(30), NOT NULL, unique)
- FK account_id (int, nullable, null = usable by anyone)
- initial_amount_cents (int, NOT NULL, > 0)
- remaining_amount_cents (int, NOT NULL, >= 0)
- status (varchar(20), NOT NULL, ACTIVE/USED/EXPIRED/CANCELED)
- expires_at (TIMESTAMPTZ, NOT NULL)
- created_at (TIMESTAMPTZ, NOT NULL)

RULES

- Unique (code). CHECK remaining_amount_cents <= initial_amount_cents.
- One voucher per payment. The rest is paid by card.
- The remaining amount is deducted at checkout, under a pessimistic lock on the voucher row (no double spend), and restored if the payment expires or fails.
- USED when remaining = 0. EXPIRED is set by a daily job.
- A voucher with an owner can only be used when `payment.payer_account_id` = `voucher.account_id`.
- A voucher created by an admin (goodwill or gift) writes audit_log (VOUCHER_CREATED).
- Examples for a theme at 18500: voucher 16375 gives discount 16375, card 2125, remaining 0, USED. Voucher 20000 gives discount 18500, card 0, remaining 1500, ACTIVE. Voucher 18480 gives discount 18000, card 500, remaining 480, ACTIVE.
- GDPR: when an account is anonymised, the admin refunds the remaining credit manually (audit_log, ADMIN_OVERRIDE), then the voucher is set CANCELED **[PENDING]**.
- Index (account_id).

### stripe_event

- PK id (int, NOT NULL)
- stripe_event_id (varchar(255), NOT NULL, unique)
- event_type (varchar(100), NOT NULL)
- processed_at (TIMESTAMPTZ, NOT NULL)

RULES

- Unique (stripe_event_id).
- The row is inserted first, in the same transaction as the booking confirmation. A duplicate delivery hits the unique key and is skipped.

## Relations

```
account 1 ---- 0..N student            (parent has many children, adult has one)
account 1 ---- 0..1 teacher
account 1 ---- 0..N payment            (payer)
account 0..1 ---- 0..N voucher         (owner, null = anyone)
account 0..1 ---- 0..N school_setting  (updated by, null = seeded)
account 0..1 ---- 0..N audit_log       (actor, null = system job)
teacher 1 ---- 0..N teacher_subject
subject 1 ---- 0..N teacher_subject
room 0..1 ---- 0..N subject            (required room, null = any)
teacher 1 ---- 0..N weekly_availability
teacher 1 ---- 0..N time_off
subject 1 ---- 4 theme
theme 1 ---- 0..N theme_run
theme_run 0..1 ---- 0..4 session       (one per lesson_number; consultations have none)
teacher 1 ---- 0..N session
subject 1 ---- 0..N session
room 1 ---- 0..N session
session 1 ---- 0..N enrollment         (consultation: 1, group lesson: many)
student 1 ---- 0..N enrollment
payment 1 ---- 1..N enrollment         (1 consultation, 4 theme, 16 bundle)
enrollment 1 ---- 0..1 consultation_review
teacher 1 ---- 0..N consultation_review
payment 1 ---- 0..N refund
voucher 0..1 ---- 0..N payment         (voucher used)
refund 0..1 ---- 0..1 voucher          (voucher issued by a refund)
stripe_event: no relations (standalone log)
```

## Example rows

Anna (student 1, account 1) has a first consultation in Piano, then buys Theme 2 with a voucher.

| Table                 | Row                                                                                       |
| --------------------- | ----------------------------------------------------------------------------------------- |
| teacher_subject       | (Eva, Piano, PRIMARY, video set), (Louis, Piano, BACKUP)                                  |
| session 10            | FIRST_CONSULTATION, teacher Eva, subject Piano, room A, 2027-01-12 10:00-11:00, SCHEDULED |
| payment 100           | CONSULTATION, PAID                                                                        |
| enrollment 50         | session 10, student Anna, payment 100, BOOKED                                             |
| consultation_review 1 | enrollment 50, teacher Eva, text written after the session                                |
| theme_run 14          | theme "Piano Theme 2", min_students 10, OPEN                                              |
| voucher 7             | account Anna, initial 16375, remaining 16375, ACTIVE                                      |
| payment 101           | THEME, amount_cents 2125, voucher_discount_cents 16375, voucher 7                         |
| enrollment 60-63      | the 4 sessions of run 14, Anna, payment 101, BOOKED                                       |
| voucher 7 (after)     | remaining 0, USED                                                                         |

Marc buys a 4-theme bundle for Lea (student 2): payment 102 (THEME_BUNDLE, 65500) and 16 enrollment rows, 16375 cents per theme. If Marc cancels one theme 8 days before its lesson 1, its 4 rows become CANCELED, one refund of 16375 is created and payment 102 becomes PARTIALLY_REFUNDED. The other 12 rows stay BOOKED.
