# MiniBank

A simulated core banking system, built step by step to learn production-grade Java backend development: from plain Java, to Spring Boot, to distributed services with Kafka, to banking-grade security.

> Learning project. Not a real bank. All data is fake.
> Tài liệu học tập viết bằng tiếng Việt nằm trong thư mục [`docs/`](docs/README.md).

## Why this project

I am a backend developer (Python FastAPI, PHP Slim) moving to Java/Spring for remote backend roles, with a focus on banking and fintech.

Instead of following tutorials, I build one realistic system and solve real banking problems along the way:

- Money must never be lost or created: double-entry ledger, transactions, reconciliation.
- Concurrent transfers must stay correct: locking, race conditions, deadlocks.
- A retried request must not charge twice: idempotency.
- Inter-bank transfers can fail halfway: Saga and Outbox patterns over Kafka.
- Customers must only see their own data: authorization, IDOR, OAuth2/Keycloak, audit trails.

Every problem is captured as a failing test first, then solved, then explained in an Architecture Decision Record.

## Roadmap

| Stage | Focus | Status |
|---|---|---|
| 1 | Plain Java: OOP, collections, exceptions, memory model, concurrency (in-memory, CLI) | In progress |
| 2 | Spring Boot, JPA, PostgreSQL, transactions, locking, JWT, Testcontainers | Planned |
| 3 | Concurrency, Redis cache and locks, Docker Compose, ELK, load testing | Planned |
| 4 | Microservices, API gateway, Kafka, Saga/Outbox, Spring Batch, gRPC, Kubernetes | Planned |
| 5 | Security: Keycloak, OTP, maker-checker, OWASP, mTLS, HMAC signing, encryption, audit | Planned |
| 6 | Hardening, reports, demo video | Planned |

Detailed progress: [docs/tien-do.md](docs/tien-do.md)

## Domain

| Module | Responsibility |
|---|---|
| `customer` | Customer profile (CIF), eKYC |
| `account` | Current accounts, balances, holds, daily limits |
| `ledger` | Double-entry general ledger |
| `transfer` | Internal transfers, fees, idempotency, approval for large amounts |
| `iam` | Login, roles, OTP, maker-checker |
| `notification` | Balance change notifications (event-driven) |
| `interbank` | Inter-bank transfers via a simulated clearing house (Saga) |
| `saving` | Term deposits, nightly interest accrual (batch) |
| `reconciliation` | End-of-day reconciliation and statements |
| `audit` | Tamper-evident audit log |

## Repository structure

```
minibank/
├── README.md            This file
├── docs/                Learning documents (Vietnamese)
│   ├── 00-muc-tieu-va-lo-trinh.md   Goals, deliverables, checkpoints, mock interviews
│   ├── 01-mo-ta-bai-toan.md         Problem statement: the bank, modules, scenarios
│   ├── tien-do.md                   Progress tracker
│   ├── giao-an/                     Lesson plans per stage
│   ├── adr/                         Architecture Decision Records
│   └── phong-van/                   Mock interview records
└── core-java/           Stage 1: plain Java, Maven project (run with ./mvnw)
```

Later stages will add `app/` (Spring Boot), `services/` (microservices) and `infra/` (Docker Compose, Kubernetes).

## Tech stack

Java 21, Maven, JUnit 5. Later: Spring Boot 3, Spring Data JPA, PostgreSQL, Flyway, Testcontainers, Redis, Kafka, Keycloak, ELK, k6, Docker, Kubernetes.

## Author

Huỳnh Gia Bảo ([@giabaohb99](https://github.com/giabaohb99)), [portfolio](https://portfolio-giabaohb99s-projects.vercel.app)
