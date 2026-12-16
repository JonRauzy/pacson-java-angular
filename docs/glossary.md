# Glossary

Purpose: plain definitions of the technical words used in this project, each with a small example. Last updated: 2026-12-15.

| Term | Plain definition | Example |
|---|---|---|
| ADR | Architecture Decision Record. A short page that explains one decision, the alternatives and the consequences | `docs/adr/0004-room-rule-on-subject.md` |
| Account | The login identity of a person. A parent, an adult student, a teacher or the admin has one | Sofia's account holds her children's student rows |
| Admin override | An admin action that breaks a normal rule, always written to audit_log | Steffi refunds a theme after the 7-day deadline |
| Anonymise | Replace personal data with neutral values, but keep the row | Anna Smith becomes "anonymised student", the payment stays |
| Audit log | An insert-only table that records who did what | "PRIMARY_CHANGE on subject 1, actor Steffi" |
| Backup teacher | A teacher who can replace the primary teacher of a subject | Louis replaces Eva when she is sick |
| Base class | A Java class that several entities extend so they share fields | One class with `created_at` and `updated_at` |
| Bundle | Four different themes bought together under one payment | 655 EUR, 4 enrollments |
| CHECK constraint | A rule the database tests on every insert or update | `ends_at > starts_at` |
| Composite key | A key made of two columns | Unique (teacher_id, subject_id) |
| Crow's foot | A way to draw relations: `1`, `0..1`, `0..N` | `account 1 ---- 0..N student` |
| Dependant | A student managed by the account holder, usually a child | Lea, 9, under Sofia's account |
| Enrollment | What a student bought for one theme run: a ticket for 4 lessons | Anna's enrollment 30 for run 14 |
| Entity | A Java class that represents a database table | `Session`, `Payment` |
| Exclusion constraint | A database rule that refuses rows whose time ranges overlap | Teacher Eva cannot have two sessions at 10:00 |
| First consultation (FC) | A paid 60-minute meeting with the subject's primary teacher. It must happen before themes can be bought | Anna's Piano FC on 12 January |
| Flush | The moment Hibernate sends pending changes to the database | A "slot just taken" error appears at flush or commit, not at `save()` |
| Flyway | A tool that applies numbered SQL files (migrations) to the database in order | `V1__create_tables.sql` |
| Foreign key (FK) | A column that points to a row in another table | `session.room_id = 3` |
| GDPR | The EU data protection law | Why we store no sick notes |
| Hibernate | The library that maps Java classes to database tables | It reads and writes `Session` rows |
| Hold | A short reservation of a slot while the student pays | PENDING_PAYMENT until 10:15 |
| Idempotent | Safe to run twice with the same result | The webhook handler runs twice and books once |
| Index | A lookup structure that makes a query fast. PostgreSQL does not create one for foreign keys automatically | Index on `session_student.enrollment_id` |
| ISO weekday | Numbering where Monday is 1 and Sunday is 7 | `day_of_week = 2` is Tuesday |
| JPA | The Java standard for talking to a database through entities. Hibernate implements it | `@Entity` |
| Lazy loading | Hibernate loads related rows only when you touch them. Looping over many rows can cause the N+1 problem | Loading 100 sessions, then 100 separate queries for their rooms |
| Migration | One versioned change to the database structure | Adding a column in `V5__add_details.sql` |
| N+1 problem | One query for a list plus one more query for each row | Calendar endpoint that asks for the room of each session separately |
| One-time code | A short code sent by email that logs the user in once | Anna enters 482913 and is logged in |
| Partial unique index | A unique rule that applies only to rows matching a condition | One PRIMARY teacher per subject |
| Payment intent | Stripe's record of one attempt to collect money (`pi_...`) | Stored in `payment.stripe_payment_intent_id` |
| Pessimistic lock | A lock that makes other transactions wait for the same row | Locking Anna's student row while booking |
| Primary key (PK) | The column that identifies one row | `session.id` |
| Primary teacher | The one teacher who gives the first consultation of a subject | Eva for Piano |
| Refund | Money returned to the payer, by card or as a voucher | 18500 cents, reason CUSTOMER_CANCEL |
| Seat | One student's place in one session (`session_student`) | Anna in lesson 2 of run 14 |
| Seeder | Code that inserts starting data at startup | Creates the first admin |
| Session | One event with a teacher, a room and a time | Lesson 1 of run 14 |
| Slot | A free time a student can book. Calculated, never stored | Tuesday 10:00 |
| Snapshot | A copy of a value at a moment, so later changes do not affect it | `price_paid_cents` keeps the price paid |
| Stripe Checkout | Stripe's hosted payment page | Anna pays 2125 cents there |
| Subject | A thing the school teaches. Formerly "course" | Piano, Drums |
| Theme | One of the 4 parts of a subject | Piano Theme 2 |
| Theme run | One scheduled edition of a theme with 4 lessons | Run 14 in January |
| TIMESTAMPTZ | A database type for a real moment in time, with time zone | `starts_at` |
| Transaction | A group of database changes that all succeed or all fail | Booking creates a payment, an enrollment and 4 seats together |
| Unlock | The condition for buying themes: FC completed and a review exists | Anna can now buy Piano themes |
| Voucher | Credit with an expiry date, created by a refund or by the admin | 16375 cents, expires in 12 months |
| Webhook | A message Stripe sends to our server when something happens | "checkout.session.completed" |
