# ADR 0009: Vouchers belong to an account and cover one payment

Status: Accepted
Date: 2026-12-14

## Context

A voucher is created from a refund or by the admin. The payer, often a parent, receives the refund. A voucher may cover only part of a price.

## Decision

`voucher.account_id` (nullable, null = anyone). A payment uses at most one voucher (`payment.voucher_id`) and the rest is paid by card. The table `voucher_redemption` is removed. The amount is deducted at checkout and restored if the payment expires or fails. `refund.issued_voucher_id` names the voucher a refund created.

## Alternatives considered

- voucher_redemption table: needed only if one payment could use several vouchers. The team chose one voucher per payment.
- Voucher owned by a student: rejected, the payer is an account.

## Consequences

- Fewer tables.
- The voucher part of a payment can only be refunded as a new voucher.
- If the card part would be 1 to 49 cents, the discount is reduced so the card pays 50 cents (Stripe minimum) [PENDING].
- On erasure the admin refunds remaining credit manually, then cancels the voucher [PENDING].
