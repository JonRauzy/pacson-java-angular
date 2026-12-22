# Business rules

Purpose: the rules the app must follow, with numbers. Table definitions are in `docs/database/schema.md`. Reasons for decisions are in `docs/adr/`.

Last updated: 2026-12-18. Values marked UNKNOWN are not decided yet.

## What the school sells

| Product                 | Details                                                                                           |
| ----------------------- | ------------------------------------------------------------------------------------------------- |
| First consultation (FC) | 60 minutes, paid, with the primary teacher of the subject. The teacher writes a review afterwards |
| Group theme             | 4 weekly lessons of 90 minutes on explicit dates. Price 185 EUR (18500 cents)                     |
| Bundle                  | 4 different themes, 4 enrollments, one payment. Price 655 EUR (65500 cents)                       |

Prices and durations are global settings in `school_setting`, not per subject. They can change, so every payment keeps a snapshot of what was charged. The FC price is UNKNOWN.

Out of scope for now: individual lessons, lesson packs, workshops. They may be added later.

## Subjects, themes and runs

- The school has 12 subjects (the number may grow). Each subject has 4 themes.
- A theme run is one edition of a theme with 4 lessons. Example: Piano Theme 2 runs in January (run 14) and again in May (run 22).
- Students may join at any theme, but only after the unlock (see below).
- A run needs about 10 students (`min_students`, flexible).
- Lessons are on explicit dates entered by the admin.

## The unlock

A student can buy themes of a subject only when:

1. their first consultation in that subject is COMPLETED, and
2. a consultation_review exists for it.

## Rooms

- Rooms are A, B and C.
- Drums, Vocals, Violin and Electric guitar: room C only. Production: room A only.
- All other subjects: any room, tried in the order A, B, C.
- Implementation: `subject.required_room_id` (set for the exceptions) and `room.priority`. `RoomAssignmentPolicy` reads these columns from the database and contains no subject names.

## Booking rules

| Rule                                  | Value                                                      |
| ------------------------------------- | ---------------------------------------------------------- |
| Minimum notice, all bookings          | 48 hours (`booking_min_notice_hours`)                      |
| Start-time step for slots             | 15 minutes (`slot_step_minutes`)                           |
| Hold on an unpaid booking             | about 15 minutes (`hold_minutes`)                          |
| Overlapping bookings for one student  | not allowed (service check with a lock on the student row) |
| Double booking of a teacher or a room | impossible (database exclusion constraints)                |

A **hold** means the slot is reserved for the student while they pay. Example: Anna picks a slot at 10:00. The seat is PENDING_PAYMENT until 10:15. If Stripe has not confirmed the payment by then, a job releases the slot.

Free slots are calculated: the teacher's weekly windows, minus time off, minus existing sessions, with a free allowed room.

## Cancellation and refunds

| Case                                                               | Rule                                                                                                                                   |
| ------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------- |
| FC, cancelled at least 48 h before                                 | Refund (Stripe or voucher, per admin setting). Slot becomes free                                                                       |
| FC, cancelled later                                                | No refund                                                                                                                              |
| Theme or bundle, up to 7 days before the FIRST lesson of the theme | Refund of `price_paid_cents` for that enrollment                                                                                       |
| Theme, later                                                       | Not refundable. Single group lessons are never cancelled alone                                                                         |
| Teacher sick, group lesson                                         | A backup teacher replaces. If none is free, the admin moves the dates and the students stay                                            |
| Teacher sick, FC                                                   | Session cancelled, student refunded, student can rebook                                                                                |
| Run cannot continue                                                | Admin cancels the run. All enrollments are CANCELED and refunded (reason RUN_CANCELED). The exact rule is OPEN (see open-questions.md) |
| Payment arrives after the hold expired                             | If the slot is still free, confirm it. Otherwise refund fully (PAYMENT_AFTER_EXPIRY)                                                   |
| Admin override                                                     | Allowed for any rule. Always writes audit_log                                                                                          |

Refund limits:

- The total refunded for a payment never exceeds what was paid in total (card part plus voucher part).
- The card part goes back through Stripe. The voucher part can only come back as a new voucher.
- Cancellation, refund and voucher rules are configurable by the admin, with a logged override.
- No sick notes are stored (GDPR).

## Vouchers

A voucher is credit with an expiry date.

**How it is issued**

1. By a refund in voucher form. Example: Anna cancels a 185 EUR theme 8 days before lesson 1 and the setting says "refund as voucher". The service creates a refund row (18500, VOUCHER, SUCCEEDED) and a voucher (owner = the payer account, amount 18500, expires after `voucher_validity_months`, random code).
2. By the admin (goodwill or gift), with an optional owner. This writes audit_log (VOUCHER_CREATED).

Students cannot create vouchers.

**How it is used**

- One voucher per payment. The rest is paid by card.
- Discount = the smaller of the voucher's remaining amount and the total due.
- The voucher is deducted at checkout, under a lock on the voucher row, so it cannot be spent twice.
- If the payment expires or fails, the amount goes back to the voucher.
- If nothing is left to pay by card, Stripe is skipped and the payment is marked PAID in the same transaction.
- If the card part would be 1 to 49 cents, the discount is reduced so the card pays at least 50 cents, which is Stripe's minimum for EUR **[PENDING]**.
- A voucher with an owner can only be used by that account. A voucher without an owner needs its code.

Examples (theme at 18500 cents):

| Voucher before | Discount | Card pays | Voucher after |
| -------------- | -------- | --------- | ------------- |
| 16375          | 16375    | 2125      | 0 (USED)      |
| 20000          | 18500    | 0         | 1500 (ACTIVE) |
| 18480          | 18000    | 500       | 480 (ACTIVE)  |

## Bundle split

The total is split in four: `floor(total / 4)` for each enrollment, the remainder on the last one. Example: 65500 / 4 = 16375 each, no remainder. If the price becomes 65501, the enrollments are 16375, 16375, 16375, 16376.

## Primary teacher changes

Each subject has exactly one PRIMARY teacher while it is active. Others are BACKUP.

- Creating or activating a subject needs a primary in the same transaction. Without one it can only be saved inactive.
- A teacher cannot be disabled, and a PRIMARY row cannot be deleted or demoted, while it is the last primary of an active subject. The admin promotes a replacement first.
- Changing the primary is one transaction, in this order: set the new teacher's video, demote the old primary to BACKUP, promote the new one. Demote first because only one primary may exist.
- The primary is read at booking time. `session.teacher_id` stores it, so old sessions are not rewritten.
- Sessions already booked with the old primary keep that teacher. If he is unavailable, the normal replacement flow applies.
- The review author is `session.teacher_id`, not the current primary.
- The booking page shows only subjects that are active and have an active primary with a video.
- The admin screen flags: an active subject without a primary, a primary whose account is inactive, a primary without a video.

## Session rules

- A group lesson has a run and a lesson number 1 to 4. A first consultation has neither.
- A group lesson's subject equals the subject of the run's theme.
- A run has exactly four lessons in date order.
- A first consultation uses the subject's primary teacher and the consultation duration.
- A teacher replacement must be a backup of that subject and free at that time.
- Moving a lesson changes the dates only. Cancelling sets CANCELED.
- Capacity (`max_students`) is checked against the run's enrollments in PENDING_PAYMENT and ACTIVE.

## Payment flow (Stripe Checkout and webhook)

A **webhook** is a message that Stripe's server sends to our server when something happens, for example "payment completed". Only this message makes a booking real.

1. The backend saves what is being bought (payment PENDING, hold on the slot).
2. The backend asks Stripe to create a Checkout Session and stores its id (`cs_...`). Stripe returns a URL.
3. The student pays on Stripe's page. We never see card data.
4. Stripe sends the browser back to our success page. This page proves nothing. It shows "processing" and reads our database.
5. Stripe calls our webhook with a signed message. The handler verifies the signature, inserts a stripe*event row (a duplicate stops here), finds the payment, stores the payment intent id (`pi*...`), sets PAID, and confirms the booking.
6. Stripe retries failed deliveries for up to three days, so the handler must be safe to run twice.
7. If the student abandons, a cleanup job (every minute) expires the hold, releases the slot, sets the payment EXPIRED, restores any voucher amount and asks Stripe to expire the session.
8. Some payment methods settle later. Treat a payment as paid only when Stripe says so.

## Booking flows

**First consultation**

1. Student picks a subject. Teacher = the subject's primary. The teacher's video is shown.
2. The app lists slots. The student picks one.
3. One transaction: lock the student row, pick the room, insert the session (FIRST_CONSULTATION, 60 minutes), insert the payment (PENDING), insert the session_student (PENDING_PAYMENT, hold).
4. Two students taking the same slot: the exclusion constraint rejects the second one ("slot just taken").
5. Stripe payment. The webhook sets the payment PAID and the seat BOOKED.
6. After `ends_at` a job sets the session COMPLETED. The teacher writes the review.

**Theme or bundle**

1. The student picks a theme run (needs the unlock). At least 48 hours before lesson 1.
2. One transaction: payment (PENDING), enrollment (PENDING_PAYMENT), and 4 seats on the 4 existing sessions of the run (PENDING_PAYMENT). A bundle creates 4 enrollments and 16 seats.
3. Stripe payment. The webhook sets the payment PAID, enrollments ACTIVE and seats BOOKED.

**Admin creates a run**
The admin enters 4 dates. The backend creates 4 sessions (GROUP_LESSON, SCHEDULED, teacher, room by rule). Nothing is paid yet.

## Accounts and login

- Login is email + password. Only a BCrypt hash is stored (`account.password_hash`). After login the backend returns a token, valid 14 days, no refresh tokens **[PENDING]**.
- Password: 8 to 72 characters, no other rules **[PENDING]**. The aim is the simplest possible login for the school's artists.
- One-time codes are used only to verify an email (registration, email change) and to reset a password. A code has 6 digits, is valid 10 minutes and allows 5 attempts **[PENDING]**. Codes are stored hashed in `verification_code`.
- Customers register themselves (adult account, then children as students). They cannot log in before their email is verified **[PENDING]**.
- The admin creates teacher accounts. How a teacher gets the first password: OPEN (set-password email or temporary password).
- The first admin is created by a seeder from the environment variable `ADMIN_EMAIL`. How the first admin gets a password: OPEN.
- Test data (several teachers, parents, children, a run) is created only in the `dev` profile, never in production.
- Rooms and the default settings are inserted by a Flyway migration.

## Where each rule lives (policies)

A policy is a small class in the `policy` package that holds one rule. It receives plain values (numbers, dates, ids) and returns a plain answer. It does not import entities from other packages and does not call the database. The service that calls it loads the data, reads the settings and passes the values. This is the first version of the idea. It will be reviewed when the first policy is written (see open-questions.md).

| Policy                   | Rule it holds                                               |
| ------------------------ | ----------------------------------------------------------- |
| BookingNoticePolicy      | At least 48 hours between now and the start                 |
| HoldPolicy               | When a hold expires                                         |
| CancellationPolicy       | Whether a first consultation can be cancelled with a refund |
| RefundPolicy             | How much of a theme enrollment is refundable                |
| UnlockPolicy             | Whether a student can buy themes of a subject               |
| RoomAssignmentPolicy     | Which room a session gets                                   |
| StudentOverlapPolicy     | Whether a student already has a session at that time        |
| CapacityPolicy           | Whether a run still has room                                |
| BundlePricingPolicy      | The split of a bundle price into four                       |
| VoucherPolicy            | How much of a voucher can be used                           |
| PrimaryTeacherPolicy     | The rules for changing or disabling a primary teacher       |
| TeacherReplacementPolicy | Whether a backup teacher can replace a teacher              |

Examples:

- CancellationPolicy: Anna's first consultation is on Tuesday 12 January 2027 at 10:00, and the setting is 48 hours. She cancels on Saturday 9 January at 10:00, which is 72 hours before: refund. She cancels on Monday 11 January at 10:00, which is 24 hours before: no refund.
- RefundPolicy: lesson 1 of run 14 is on Wednesday 20 January 2027, and the setting is 7 days. Anna paid 18500 cents. On 12 January (8 days before) the answer is 18500. On 15 January (5 days before) the answer is 0.
- CapacityPolicy: the run has `max_students` 10. With 9 enrollments in PENDING_PAYMENT or ACTIVE there is room. With 10 there is none. A run without `max_students` has no limit (to confirm).
- BundlePricingPolicy: 65501 becomes 16375, 16375, 16375, 16376.
- RoomAssignmentPolicy: Piano has no required room, A is busy, so the answer is B. Drums has required room C. If C is busy the booking fails.

## Erasure (GDPR)

See `docs/gdpr-register.md`.
