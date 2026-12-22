# GDPR register

Purpose: which personal data the app holds, who sees it, and what happens on erasure. Last updated: 2026-12-18.

Retention periods are UNKNOWN. The school has not stated them yet (see open-questions.md).

## Principles

- Children are handled through a parent's account. A child student has no login.
- Rows that carry money or history are never deleted. People are anonymised.
- No medical data is stored anywhere. Teacher time off has no reason field. The time-off note is for non-medical comments only. Sick notes are not stored.
- Card data is never seen or stored. Payment happens on Stripe's page.
- Passwords are never stored. Only a BCrypt hash is stored (`account.password_hash`). Verification codes are stored hashed.

## Personal data by table

| Table                    | Personal data                                                                         | Who sees it                                                   | On erasure                                                                                                      |
| ------------------------ | ------------------------------------------------------------------------------------- | ------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------- |
| account                  | name, email, telephone, password hash, policy acceptance date and version, last login | The owner, the admin (never the hash)                         | Anonymised: names replaced, telephone null, email replaced by a unique placeholder, `password_hash` set to NULL |
| student                  | first name, last name, relationship, age group                                        | The account owner, the admin, the teacher of a booked session | Anonymised                                                                                                      |
| teacher                  | bio, photo, consent date                                                              | Public (bio and photo, with consent), the admin               | Anonymised through the account. Profile data removed                                                            |
| time_off                 | free-text note (non-medical)                                                          | The teacher and the admin only, never students                | Kept (no financial value), note cleared if the teacher is erased                                                |
| consultation_review      | text written by the teacher about the student                                         | The teacher, the admin. Student or parent visibility: UNKNOWN | Deleted                                                                                                         |
| session, session_student | who attended which lesson                                                             | The teacher of the session, the admin, the student            | Kept. The student is anonymised                                                                                 |
| payment, refund          | amounts, dates, Stripe ids, payer account                                             | The admin, the payer                                          | Kept (financial record). The payer is anonymised                                                                |
| voucher                  | code, balance, owner account                                                          | The owner, the admin                                          | The admin refunds the remaining credit manually, then the voucher is set CANCELED **[PENDING]**                 |
| audit_log                | actor account id, action, reason (never medical)                                      | The admin                                                     | Kept. The actor is anonymised through the account                                                               |
| stripe_event             | Stripe event id and type, no personal data                                            | Developers                                                    | Kept                                                                                                            |
| verification_code        | hashed code, new email (for an email change)                                          | Nobody                                                        | Deleted when used or expired, and on account erasure                                                            |

Login tokens (JWT) are not stored in the database in the first version.

## Minors

- The student table stores an age group (UNDER13, TEENUPTO18, ADULT), not a date of birth.
- Because there is no date of birth, the system cannot detect when a child grows up. The parent or the admin changes the age group by hand, and a yearly email reminds the parent **[PENDING]**.
- Accepted risk: a DEPENDANT who is in fact an adult may stay on a parent's account until someone changes it.
- A dependant becoming an adult moves to their own account through an admin override, with an audit_log row **[PENDING]**.

## Erasure steps

1. Anonymise the account (including `password_hash` = NULL) and its students.
2. Delete verification_code rows of the account.
3. Delete consultation_review rows of those students.
4. Refund remaining voucher credit manually, then set the vouchers CANCELED **[PENDING]**.
5. Keep sessions, session_student rows, payments, refunds and audit_log rows (financial and reporting records).

## Consent

- Teacher profile (bio and photo): `teacher.profile_consent_at`.
- Privacy policy: `account.privacy_policy_accepted_at` and `privacy_policy_version`. Customers accept at registration. Teachers and admins accept at first login.
