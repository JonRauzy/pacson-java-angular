# Database schema

Purpose: facts about every table, column, rule and relation. The reasons behind decisions are in `docs/adr/`. Booking and money flows are in `docs/business-rules.md`.

Last updated: 2026-12-18. Status: design only, no SQL yet. Diagrams are in Figma (crow's foot notation). 21 tables.

Lines marked **[PENDING]** were proposed during the design and are not yet confirmed by the team.

## How to read this page

- `PK` = primary key, the column that identifies one row. All PK ids are `int`, NOT NULL, generated identity (the database numbers the rows 1, 2, 3...).
- `FK` = foreign key, a column that points to the PK of another table. Example: `session.room_id = 3` points to room C.
- CHECK = a rule the database tests on every insert and update. Example: `ends_at > starts_at`.
- Unique = no two rows may share the value. A partial unique only applies to rows that match a condition.
- Crow's foot: `1` exactly one, `0..1` zero or one, `0..N` zero or many. Example: `account 1 ---- 0..N student` means every student has exactly one account, and an account has zero, one or many students.
- Spelling in code and data: `CANCELED`, `enrollment`.
- Rows with money or history are never deleted. People are anonymised (personal data replaced) instead.

## The layers

| Layer             | Tables                                                                                  | Meaning                                                                     |
| ----------------- | --------------------------------------------------------------------------------------- | --------------------------------------------------------------------------- |
| People and config | account, student, teacher, verification_code, school_setting, audit_log                 | Who uses the app, proof of email, global settings, history of admin changes |
| Catalogue         | subject, theme, teacher_subject, room                                                   | What the school offers. No dates                                            |
| Calendar          | weekly_availability, time_off, theme_run, session, session_student, consultation_review | Who is where, and when                                                      |
| Money             | payment, enrollment, refund, voucher, stripe_event                                      | Who paid for what                                                           |

Three words are easy to mix up:

- `session` = the event (teacher + room + time). Example: Piano lesson 1 of run 14, Tuesday 18:00-19:30, room A.
- `session_student` = one student's seat in one session. Run 14 with 10 students has 40 seats (4 sessions x 10).
- `enrollment` = what the student bought: the "ticket" for the 4 lessons of one theme run.

## Where tables live in code

Packages follow ADR 0018, base package `com.pacsonmusicschool.backend`.

| Package        | Tables                                                                                     |
| -------------- | ------------------------------------------------------------------------------------------ |
| `user`         | account (with the `Role` enum), student, teacher                                           |
| `auth`         | verification_code                                                                          |
| `catalog`      | subject, theme, room, teacher_subject                                                      |
| `availability` | weekly_availability, time_off                                                              |
| `scheduling`   | theme_run, session, session_student (folder `seat`), consultation_review (folder `review`) |
| `enrollment`   | enrollment                                                                                 |
| `payment`      | payment, refund, voucher, stripe_event                                                     |
| `policy`       | school_setting                                                                             |
| `audit`        | audit_log                                                                                  |

## Timestamp policy

| Columns                                        | Tables                                                                                                         |
| ---------------------------------------------- | -------------------------------------------------------------------------------------------------------------- |
| created_at + updated_at                        | account, student, weekly_availability, time_off, session, session_student, theme_run, payment, refund, voucher |
| created_at only                                | consultation_review, verification_code                                                                         |
| enrolled_at + updated_at                       | enrollment (`enrolled_at` is its creation time)                                                                |
| none (admin-only edits, recorded in audit_log) | teacher, teacher_subject, subject, theme, room                                                                 |
| special                                        | school_setting (`updated_at`), audit_log (`created_at`), stripe_event (`processed_at`)                         |

Rule: if a customer or teacher can edit the row, the row has `updated_at`. If only the admin edits it, `audit_log` records the change.

## People and config

### account

- PK id (int, NOT NULL)
- email (varchar(254), NOT NULL)
- email_verified_at (TIMESTAMPTZ, nullable)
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
- CHECK `role <> 'CUSTOMER' OR (privacy_policy_accepted_at IS NOT NULL AND privacy_policy_version IS NOT NULL)`. Teachers and admins accept the policy at first login. The service blocks them until they do.
- Login is email + password. Only the BCrypt hash is stored in `password_hash` (60 characters, the column has room for more). The plain password is never stored or logged. Example: Anna has `$2a$10$...`. Eva, created by the admin, has `password_hash` NULL until she sets a password, and cannot log in before that.
- Password length is 8 to 72 characters (BCrypt reads only the first 72 bytes). Checked in the service **[PENDING]**.
- The first successful verification code sets `email_verified_at`. A login is refused while it is NULL **[PENDING]**.
- The token after login is a JWT, valid 14 days, not stored in the database **[PENDING]**.
- In Java, `role` is the enum `Role` in its own file (`user/account/Role.java`). Admin is `role = ADMIN`, not a separate entity. `/api/student` is for CUSTOMER accounts.
- Public registration creates CUSTOMER accounts only. The admin creates TEACHER accounts (account row + teacher row in one transaction).
- The first ADMIN is created by a Java seeder at startup, using the environment variable `ADMIN_EMAIL`, only if no admin exists. How the first admin gets a password is OPEN **[PENDING]**.
- Changing the email: a code goes to the new address and the change applies only after it is entered. A notice goes to the old address. `email_verified_at` is set again **[PENDING]**.
- Anonymising: names replaced, telephone null, `password_hash` null, email replaced by a unique placeholder, `anonymized_at` set. The row is never deleted.

### student

- PK id (int, NOT NULL)
- FK account_id (int, NOT NULL)
- first_name (varchar(100), NOT NULL)
- last_name (varchar(100), NOT NULL)
- relationship (varchar(20), NOT NULL, SELF/DEPENDANT)
- age_group (varchar(20), NOT NULL, UNDER13/TEENUPTO18/ADULT)
- active (boolean, NOT NULL, default true)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)
- anonymized_at (TIMESTAMPTZ, nullable)

RULES

- CHECK: SELF requires ADULT. DEPENDANT requires UNDER13 or TEENUPTO18.
- Partial unique (account_id) WHERE relationship = 'SELF': at most one adult per account **[PENDING]**.
- A parent who does not attend needs no student row.
- Children never log in. Only the account does.
- No date of birth is stored. The age group is set by hand.
- Changing a DEPENDANT between UNDER13 and TEENUPTO18: the parent may do it alone, and it writes audit_log **[PENDING]**.
- A DEPENDANT who becomes an adult: the same student row is moved by an admin override to the adult's own account (`account_id` changes, relationship = SELF, age_group = ADULT), with an audit_log row. History, reviews and unlocks stay with the person **[PENDING]**.
- Once a year an email asks the parent to check the age groups **[PENDING]**.
- No cascading delete. Students are anonymised.
- Index: (account_id).

### teacher

- PK id (int, NOT NULL)
- FK account_id (int, NOT NULL, unique)
- bio (text, nullable)
- photo_url (varchar(500), nullable)
- profile_consent_at (TIMESTAMPTZ, nullable)
- active (boolean, NOT NULL, default true)

RULES

- Created and edited by the admin only. Changes go to audit_log (TEACHER_CREATED, TEACHER_UPDATED, TEACHER_DISABLED).
- `profile_consent_at` is the consent for showing bio and photo publicly.

### verification_code

- PK id (int, NOT NULL)
- FK account_id (int, NOT NULL)
- purpose (varchar(30), NOT NULL, EMAIL_VERIFICATION/EMAIL_CHANGE/PASSWORD_RESET)
- code_hash (varchar(100), NOT NULL)
- new_email (varchar(254), nullable, only for EMAIL_CHANGE)
- expires_at (TIMESTAMPTZ, NOT NULL)
- used_at (TIMESTAMPTZ, nullable)
- attempts (int, NOT NULL, default 0, >= 0)
- created_at (TIMESTAMPTZ, NOT NULL)

RULES

- Only the hash is stored. The plain code exists only in the email.
- CHECK `purpose <> 'EMAIL_CHANGE' OR new_email IS NOT NULL`.
- A new request for the same account and purpose marks older unused rows as used.
- A code is valid if `used_at` IS NULL, `expires_at` is in the future and `attempts` < 5 **[PENDING]**. A code has 6 digits and is valid 10 minutes **[PENDING]**.
- Example: Anna asks for a reset at 10:00. The row has expires_at 10:10, attempts 0. She types 3 wrong codes, so attempts = 3. The right code at 10:04 sets used_at = 10:04 and the code is spent.
- A 6-digit code has only 1,000,000 possible values, so a plain hash can be cracked in seconds. The real protection is the attempt limit and the short expiry.
- A daily job deletes rows that are used or expired.
- Index (account_id, purpose).

### school_setting

- PK id (int, NOT NULL)
- setting_key (varchar(100), NOT NULL, unique)
- setting_value (int, NOT NULL, >= 0) **[PENDING]**
- description (varchar(255), nullable)
- updated_at (TIMESTAMPTZ, NOT NULL)
- FK updated_by_account_id (int, nullable, null = seeded by Flyway or a system job)

RULES

- Unique (setting_key). An unknown or missing key stops the application at startup.
- Values are whole numbers: minutes, hours, days, months, and prices in cents. Range checks (for example `slot_step_minutes > 0`) are in the service.
- Keys: slot_step_minutes, booking_min_notice_hours, hold_minutes, consultation_duration_minutes, group_duration_minutes, cancel_hours_consultation, theme_refund_days_before_first_lesson, voucher_validity_months, consultation_price_cents, theme_price_cents, theme_bundle_price_cents.
- Seeded values known so far: slot_step_minutes = 15, consultation_duration_minutes = 60, group_duration_minutes = 90, theme_price_cents = 18500, theme_bundle_price_cents = 65500, booking_min_notice_hours = 48, cancel_hours_consultation = 48, theme_refund_days_before_first_lesson = 7, hold_minutes = about 15. consultation_price_cents and voucher_validity_months: UNKNOWN.
- Every change writes audit_log (PRICE_CHANGE for prices, SETTING_CHANGE for the rest).

### audit_log

- PK id (int, NOT NULL)
- FK actor_account_id (int, nullable, null = system job)
- action (varchar(50), NOT NULL)
- entity_type (varchar(50), NOT NULL)
- entity_id (int, NOT NULL)
- details (varchar(500), nullable, for example "theme_price_cents 18500 -> 19000") **[PENDING]**
- reason (varchar(500), nullable, never medical)
- created_at (TIMESTAMPTZ, NOT NULL)

RULES

- Insert only: no update, no delete.
- Index (entity_type, entity_id), to answer "what happened to this booking".
- Written for every admin override, every setting or price change, and every admin edit of subject, theme, teacher, teacher_subject, room and theme_run.
- Example actions: BOOKING_OVERRIDE, PRICE_CHANGE, SETTING_CHANGE, PRIMARY_CHANGE, SUBJECT_UPDATE, THEME_UPDATE, TEACHER_CREATED, TEACHER_UPDATED, TEACHER_DISABLED, ROOM_UPDATE, RUN_CANCELED. TIME_OFF_DELETED is optional **[PENDING]**.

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

- An ACTIVE subject must have exactly one PRIMARY teacher in teacher_subject. An inactive draft may have none.
- If `required_room_id` is set, every session of the subject uses that room (checked in the service). Example: Drums = room C, Production = room A, Piano = null.
- `RoomAssignmentPolicy` reads this column. If the required room is busy or inactive, the booking fails. There is no fallback to another room. The policy never contains subject names such as "Drums".
- Indexes: (required_room_id).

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
- Index: (subject_id). (teacher_id) is covered by the unique.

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
- Cancelling a run: the service cancels its sessions and seats and enrollments, and creates refund rows with reason RUN_CANCELED.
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
- Free slots are calculated, never stored: windows valid on that date, minus time_off, minus sessions, cut on `slot_step_minutes`.
- Teachers edit their own windows. The admin is notified.
- Index (teacher_id, day_of_week).

### time_off

- PK id (int, NOT NULL)
- FK teacher_id (int, NOT NULL)
- starts_at (TIMESTAMPTZ, NOT NULL)
- ends_at (TIMESTAMPTZ, NOT NULL)
- note (varchar(500), nullable, non-medical only)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)

RULES

- CHECK ends_at > starts_at.
- The note is visible to the admin and the teacher, never to students. There is no reason field (GDPR).
- Hard delete is allowed.
- The database does not block a time off that overlaps booked sessions. The service finds them, notifies the admin and the backup teachers, and the admin override flow handles the students.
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
- CHECK GROUP_LESSON requires theme_run_id and lesson_number NOT NULL. FIRST_CONSULTATION requires both null.
- Exclusion constraints (extension `btree_gist`), ignoring CANCELED rows: teacher_id + time range, and room_id + time range. They make a double booking impossible.
- Indexes: (teacher_id, starts_at), (theme_run_id), (subject_id).
- Service rules: see `docs/business-rules.md`.

### session_student

- PK id (int, NOT NULL)
- FK session_id (int, NOT NULL)
- FK student_id (int, NOT NULL)
- FK enrollment_id (int, nullable)
- FK payment_id (int, nullable)
- status (varchar(20), NOT NULL, PENDING_PAYMENT/BOOKED/CANCELED)
- hold_expires_at (TIMESTAMPTZ, nullable)
- canceled_at (TIMESTAMPTZ, nullable)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)

RULES

- CHECK exactly one of enrollment_id and payment_id is filled. Group seats have enrollment_id. First-consultation seats have payment_id.
- CHECK hold_expires_at NOT NULL when PENDING_PAYMENT. CHECK canceled_at NOT NULL when CANCELED.
- Partial unique (session_id, student_id) WHERE status in (PENDING_PAYMENT, BOOKED).
- Indexes: (session_id), (student_id), (enrollment_id), (payment_id), and partial (hold_expires_at) WHERE status = PENDING_PAYMENT, for the cleanup job. PostgreSQL does not index foreign keys by itself.
- A group seat's enrollment must belong to the session's run (service check).

### consultation_review

- PK id (int, NOT NULL)
- FK session_student_id (int, NOT NULL, unique)
- FK teacher_id (int, NOT NULL, the author)
- review_text (text, NOT NULL)
- created_at (TIMESTAMPTZ, NOT NULL)

RULES

- One review per consultation (unique session_student_id).
- Service: the session is FIRST_CONSULTATION and COMPLETED, and teacher_id = session.teacher_id.
- A review is never edited. A correction is an admin override with an audit_log row.
- Unlock = a review exists for this student and subject (through session_student, then session.subject_id).
- Deleted on erasure. The session_student row stays and is anonymised through the student.
- Index (teacher_id).

## Money

### enrollment

- PK id (int, NOT NULL)
- FK student_id (int, NOT NULL)
- FK theme_run_id (int, NOT NULL)
- FK payment_id (int, NOT NULL)
- status (varchar(20), NOT NULL, PENDING_PAYMENT/ACTIVE/CANCELED)
- price_paid_cents (int, NOT NULL, >= 0, this enrollment's share of the payment)
- enrolled_at (TIMESTAMPTZ, NOT NULL)
- canceled_at (TIMESTAMPTZ, nullable)
- updated_at (TIMESTAMPTZ, NOT NULL)

RULES

- Partial unique (student_id, theme_run_id) WHERE status in (PENDING_PAYMENT, ACTIVE).
- Sum of price_paid_cents of one payment = payment.amount_cents + payment.voucher_discount_cents.
- Bundle split: floor(total / 4) for each enrollment, remainder on the last.
- A bundle = 4 enrollments, one payment, 4 different themes (service check).
- Created together with its 4 session_student seats in one transaction.
- CANCELED covers student cancellation, expired holds and cancelled runs. The refund row gives the reason.
- Indexes: (payment_id), (student_id), (theme_run_id, status).

### payment

- PK id (int, NOT NULL)
- FK payer_account_id (int, NOT NULL)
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
- updated_at (TIMESTAMPTZ, NOT NULL)

RULES

- CHECK status in (PAID, PARTIALLY_REFUNDED, REFUNDED) requires paid_at NOT NULL.
- CHECK voucher_id is null if and only if voucher_discount_cents = 0.
- CHECK amount_cents = 0 requires voucher_id NOT NULL.
- Only the Stripe webhook sets PAID. The success page never does.
- PARTIALLY_REFUNDED and REFUNDED come from the sum of SUCCEEDED refunds only.
- Nothing outside the payment package calls Stripe.
- Indexes: (payer_account_id), (voucher_id), (status, created_at).

### refund

- PK id (int, NOT NULL)
- FK payment_id (int, NOT NULL)
- refund_method (varchar(20), NOT NULL, STRIPE/VOUCHER)
- amount_cents (int, NOT NULL, > 0)
- reason (varchar(30), NOT NULL, CUSTOMER_CANCEL/TEACHER_SICK/RUN_CANCELED/PAYMENT_AFTER_EXPIRY/ADMIN_OVERRIDE)
- status (varchar(20), NOT NULL, SUCCEEDED/PENDING/FAILED)
- stripe_refund_id (varchar(255), nullable, unique)
- FK issued_voucher_id (int, nullable, unique, the voucher created by this refund)
- FK created_by_account_id (int, nullable, null = automatic)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)

RULES

- CHECK STRIPE requires issued_voucher_id null. VOUCHER requires issued_voucher_id NOT NULL and stripe_refund_id null.
- Service: the sum of SUCCEEDED and PENDING refunds per payment <= amount_cents + voucher_discount_cents.
- Service: the sum of STRIPE refunds per payment <= amount_cents. The part paid with a voucher can only be refunded as a new voucher.
- Voucher refunds are SUCCEEDED immediately.
- Index (payment_id).

### voucher

- PK id (int, NOT NULL)
- code (varchar(30), NOT NULL, unique)
- FK account_id (int, nullable, null = usable by anyone)
- initial_amount_cents (int, NOT NULL, > 0)
- remaining_amount_cents (int, NOT NULL, >= 0)
- status (varchar(20), NOT NULL, ACTIVE/USED/EXPIRED/CANCELED)
- expires_at (TIMESTAMPTZ, NOT NULL)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)

RULES

- CHECK remaining_amount_cents <= initial_amount_cents.
- One voucher per payment. The rest is paid by card.
- The remaining amount is deducted at checkout, under a lock on the voucher row, and restored if the payment expires or fails.
- USED when remaining = 0. EXPIRED is set by a daily job.
- A voucher with an owner can only be used when payment.payer_account_id = voucher.account_id.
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
account 1 ---- 0..N verification_code
account 1 ---- 0..N payment            (payer)
account 0..1 ---- 0..N voucher         (owner, null = anyone)
account 0..1 ---- 0..N school_setting  (updated by, null = seeded)
account 0..1 ---- 0..N audit_log       (actor, null = system job)
account 0..1 ---- 0..N refund          (created by, null = automatic)
teacher 1 ---- 0..N teacher_subject
subject 1 ---- 0..N teacher_subject
room 0..1 ---- 0..N subject            (required room)
teacher 1 ---- 0..N weekly_availability
teacher 1 ---- 0..N time_off
subject 1 ---- 4 theme
theme 1 ---- 0..N theme_run
theme_run 0..1 ---- 0..4 session       (one per lesson_number; consultations have none)
teacher 1 ---- 0..N session
subject 1 ---- 0..N session
room 1 ---- 0..N session
session 1 ---- 0..N session_student
student 1 ---- 0..N session_student
enrollment 0..1 ---- 0..N session_student   (4 per group theme enrollment)
payment 0..1 ---- 0..1 session_student      (first consultation only)
session_student 1 ---- 0..1 consultation_review
teacher 1 ---- 0..N consultation_review
student 1 ---- 0..N enrollment
theme_run 1 ---- 0..N enrollment
payment 1 ---- 0..N enrollment         (4 for a bundle, 0 for a consultation)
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
| session_student 50    | session 10, student Anna, payment 100, status BOOKED                                      |
| consultation_review 1 | session_student 50, teacher Eva, text written after the session                           |
| theme_run 14          | theme "Piano Theme 2", min_students 10, OPEN                                              |
| voucher 7             | account Anna, initial 16375, remaining 16375, ACTIVE                                      |
| payment 101           | THEME, amount_cents 2125, voucher_discount_cents 16375, voucher 7                         |
| enrollment 30         | Anna, run 14, payment 101, price_paid_cents 18500, ACTIVE                                 |
| session_student 60-63 | the 4 sessions of run 14, Anna, enrollment 30, BOOKED                                     |
| voucher 7 (after)     | remaining 0, USED                                                                         |
