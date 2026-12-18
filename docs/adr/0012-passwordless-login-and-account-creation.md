# ADR 0012: Passwordless login, teachers created by the admin

Status: Superseded by ADR 0019 (2026-12-18). Kept for history.
Date: 2026-12-14

## Context

The team does not want usernames and passwords. Teachers are created by the admin. The first account must come from somewhere.

## Decision

Login: the user enters an email, receives a one-time code, then stays logged in with a long-lived token. The first successful code sets `email_verified_at`. Public registration creates CUSTOMER accounts only. The admin creates TEACHER accounts. The privacy policy columns are nullable, with a CHECK that CUSTOMER accounts must have them. `school_setting.updated_by_account_id` is nullable, so no SYSTEM account is needed.

## Alternatives considered

- Password plus an invitation link: rejected by the team (reversed in ADR 0019).
- A seeded SYSTEM account: removed, null already means "system" in audit_log and refund.
- The first admin created by a seeder reading `ADMIN_EMAIL`: proposed, not yet confirmed.

## Consequences

- The email inbox is the only key. Whoever controls it controls the account. An extra step for admins may follow later.
- Changing an email needs a code on the new address [PENDING].
- Tables for one-time codes and tokens are designed in Phase 2.

Parts of this ADR that still hold after ADR 0019: public registration creates CUSTOMER accounts only, the admin creates TEACHER accounts, the nullable privacy policy columns and the nullable `updated_by_account_id`.
