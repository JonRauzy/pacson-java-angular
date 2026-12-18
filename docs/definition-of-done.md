# Definition of done Elena 3333

Purpose: the checklist a ticket must pass before it counts as finished. Last updated: 2026-12-15.

Items marked (team) come from the project rules. Items marked (proposed) come from design conversations and are not yet agreed.

## For every ticket

- [ ] The code works and is merged after review. Jon reviews all Java code (team).
- [ ] Documentation is updated. Documentation is part of the definition of done (team).
- [ ] Configuration comes from environment variables. No secrets in Git (team).
- [ ] Method signatures shared with other developers were agreed before the work started (team).

## When the ticket changes the database (proposed)

- [ ] A Flyway migration exists. Hibernate does not create or change tables.
- [ ] Every foreign key has an index, unless a unique constraint already covers it.
- [ ] `docs/database/schema.md` and the Figma diagram match the migration.
- [ ] Spelling follows the schema: `CANCELED`, `enrollment`.
- [ ] Status columns that are mapped to Java enums use the same names in code and database.
- [ ] Every database error that the user can cause (slot taken, duplicate) is caught and turned into a clear message. The error appears at flush or commit, so the code flushes inside the try block.

## When the ticket changes a rule (proposed)

- [ ] `docs/business-rules.md` is updated.
- [ ] A decision that has alternatives gets an ADR in `docs/adr/`.
- [ ] If the rule is checked in the service, a test covers the success case and the failure case.

## When the ticket touches personal data (proposed)

- [ ] `docs/gdpr-register.md` is updated.
- [ ] Erasure still works: the new data is anonymised or deleted.
- [ ] No medical information is stored.

## When the ticket touches money (proposed)

- [ ] Only the payment package calls Stripe.
- [ ] Only the webhook sets a payment to PAID.
- [ ] The webhook is safe to run twice. A test sends the same event twice.
- [ ] Amounts add up: the enrollments of one payment equal amount plus voucher discount.
- [ ] A test covers an expired hold, including restoring the voucher.

## Tests that the primary-teacher rules need (proposed)

1. Changing the primary leaves exactly one PRIMARY, and the old one becomes BACKUP.
2. Promoting a backup without a video is rejected.
3. Disabling the last primary of an active subject is rejected.
4. An active subject cannot be saved without a primary. An inactive draft can.
5. An old session keeps its teacher after the primary changes.

## Admin and test data (proposed)

- [ ] Admin edits of the catalogue write audit_log.
- [ ] Test data is created only by a seeder in the `dev` profile.
