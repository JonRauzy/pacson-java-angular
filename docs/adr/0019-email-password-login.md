# ADR 0019: Email and password login

Status: Accepted. Supersedes ADR 0012.
Date: 2026-12-18

## Context

ADR 0012 chose login by one-time code. The team changed this. Reason: [to be written by the team in one line].

## Decision

- Login is email + password. Only a BCrypt hash is stored, in `account.password_hash`. A `PasswordEncoder` bean lives in `SecurityConfig`. The backend returns a token (JWT) after login.
- One-time codes remain only for email verification (registration, email change) and password reset. They are stored hashed in the table `verification_code`, with expiry, used time and attempts.
- Teachers are created by the admin with `password_hash` NULL. How they receive their first password is OPEN.
- Values (proposed): password 8 to 72 characters, no other rules. Code of 6 digits, valid 10 minutes, 5 attempts. Token valid 14 days, no refresh tokens.
- Auth classes in `auth`: AuthController, AuthService, JwtService, JwtAuthenticationFilter, AccountPrincipal, LoginDTO, RegisterDTO, ChangePasswordDTO, AuthResponseDTO, VerifyCodeDTO, a mailer, AdminSeeder.

## Alternatives considered

- Keep passwordless codes (ADR 0012): reversed by the team.
- Password plus invitation link for teachers: still a candidate for the first-password flow.
- Refresh tokens: not now. Simplest possible for artists, one login every 14 days.

## Consequences

- We build hashing, reset and attempt-limit code, and test it.
- A stolen database exposes hashes, not passwords. Use BCrypt's default cost.
- BCrypt reads only the first 72 bytes of a password, so the maximum length is 72.
- A token stays valid until it expires, also after a password change. Revocation is not built (see open-questions.md).
- The inbox still controls password reset.
