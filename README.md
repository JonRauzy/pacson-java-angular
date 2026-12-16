# Pacson Booking

A web app for Pacson Music School in Brussels. It replaces the Squarespace button, booking by email and Google Sheet and Acuity (Acuity ends in July).

Status: design phase. The database design is documented. How to run the app: UNKNOWN, there is no runnable version yet.

## What the app does

- Students (adults, or children through a parent account) book a **first consultation** with the teacher of a subject. It lasts 60 minutes, is paid, and the teacher writes a review afterwards.  
- After the consultation and the review, a student can buy **themes** of that subject. A theme is 4 weekly group lessons of 90 minutes. A bundle gives 4 different themes under one payment.  
- Teachers set their weekly availability and time off.  
- The admin manages subjects, themes, teachers, runs, settings and prices, and can override rules.  
- Payment goes through Stripe Checkout. Refunds go back to the card or as vouchers.

Out of scope for now: individual lessons, lesson packs, workshops.

## Users

| User | Can do |
| :---- | :---- |
| Student (adult or parent) | Register, book, pay, cancel, see the calendar |
| Teacher | Edit own availability and time off, see own calendar, write reviews |
| Admin | Create teachers, subjects, themes and runs, edit settings and prices, override rules |

## Tech

Java 25, Spring Boot, PostgreSQL, Flyway, Stripe, Angular with FullCalendar. One Spring Boot application, split in packages by feature. Two Git repositories: backend and frontend.

## Documentation

| Document | Content |
| :---- | :---- |
| `docs/setup.md` | Machine setup and environment variables |
| `docs/database/schema.md` | Tables, rules, relations |
| `docs/business-rules.md` | Prices, bookings, refunds, vouchers |
| `docs/adr/` | One page per design decision |
| `docs/api-contract.md` | Endpoints and roles |
| `docs/gdpr-register.md` | Personal data and erasure |
| `docs/glossary.md` | Technical words in plain English |
| `docs/open-questions.md` | Questions still open |
| `docs/definition-of-done.md` | Checklist per ticket |

## Team

Three interns on a three-month internship, working with Scrum. One handles the backend and coordination, one reviews all Java code and is on the backend and deployment, one builds the Angular frontend and some backend.