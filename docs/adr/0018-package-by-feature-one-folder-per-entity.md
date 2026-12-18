# ADR 0018: Package by feature, one folder per entity

Status: Accepted (policy position to be reviewed when the code is written)
Date: 2026-12-18

## Context

A layered layout (all controllers together, all services together) makes three people edit the same folders. Work is assigned by feature, and mostly Jon reviews Java code. The first code (`App`, `SecurityConfig`, `toBeErased/Tbe*`) lives in `com.pacsonmusicschool.backend`.

## Decision

The code is split by feature. Inside each feature, every entity has its own folder. A folder holds only the files it needs, among `Xxx`, `XxxRepository`, `XxxService`, `XxxDTO`, `XxxController`.

Packages: `user` (account, student, teacher), `auth`, `catalog` (subject, theme, room, teachersubject), `availability` (weekly, timeoff), `scheduling` (themerun, session, seat, review), `enrollment`, `payment` (payment, refund, voucher, stripeevent), `policy`, `calendar`, `audit`, `common`.

- `Role` is an enum in its own file, `user/account/Role.java`. Admin is `account.role = ADMIN`, not a separate entity.
- `SecurityConfig` lives in `common/config`.
- Booking rules are plain classes named `...Policy` in the `policy` package: BookingNoticePolicy, HoldPolicy, CancellationPolicy, RefundPolicy, UnlockPolicy, RoomAssignmentPolicy, StudentOverlapPolicy, CapacityPolicy, BundlePricingPolicy, VoucherPolicy, PrimaryTeacherPolicy, TeacherReplacementPolicy. `SchoolSetting` is also in `policy`.
- A policy receives plain values (numbers, dates, ids) and returns a plain answer. It does not import entities from other packages. The calling service loads the data and passes the values.
- `calendar` is read-only: no entities, services `FreeSlotService` and `CalendarService`, three controllers (student, teacher, admin).
- `common` (not `shared`) holds `exception`, `config`, helpers and a clock. Exceptions: BusinessException, NotFoundException, ConflictException, ForbiddenOperationException, BookingRuleViolationException, SlotTakenException, InvalidLoginCodeException, PaymentException, ErrorCode, ApiError, GlobalExceptionHandler.
- Spelling: `enrollment` in code, data and package names.
- Dependency direction: payment -> enrollment -> scheduling -> availability, catalog, policy. Nothing outside `payment` calls payment.

## Alternatives considered

- Layered packages (controller, service, repository): rejected, three people would edit the same folders.
- One folder per feature with all its entities mixed: rejected, the folders become large.
- Policy code inside the services that use it: rejected for now, rules are easier to find and test in one place. To be reviewed when the first policy is written.

## Consequences

- More folders and small files.
- Moving a class means moving its folder.
- The reviewer checks that a package imports only the packages below it in the chain.
- `SecurityConfig` in `common/config` needs the JWT filter from `auth`. This is accepted for simplicity.
