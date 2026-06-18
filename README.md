# SyncStay — SCD Hostel Management Project

Java **Maven** project for **Software Construction & Development (SCD)**.  
Web app: Spring Boot + Java page views. Desktop: Swing (legacy, same domain models).  
**Persistence: in-memory H2 by default (no local database files). Optional MySQL via Docker profile.**

Full SCD mapping: see **[SCD.md](SCD.md)**.

## Quick start

```bash
mvn spring-boot:run
# http://localhost:8080
```

### Database

| Mode | How to run |
|------|------------|
| **In-memory H2 (default)** | `mvn spring-boot:run` — data clears on restart |
| **MySQL** | `docker compose up` then app with profile `mysql` |

On startup, SQL schema runs from `src/main/resources/db/schema-h2.sql`.  
No local `data/` folder or file database is created.

## Accounts

| Role | How to sign in |
|------|----------------|
| Platform admin | `admin@syncstay.com` / `123456` (built-in) |
| Owner | Sign up with `@owner.com` email |
| Warden | Sign up with `@warden.com` email + gender |
| Student | Sign up with `@student.com` email + gender |

## SCD deliverables in this repo

- **MVC layers:** `controller`, `service`, `repository`, `model`, `utility`
- **JUnit:** `mvn test` (15+ cases)
- **Docker:** `mvn package && docker build -t syncstay .`
- **CI/CD:** `.github/workflows/scd-ci.yml`
- **UML:** diagrams included in separate project report (not stored in this repo)

## Desktop (Swing)

```bash
mvn exec:java -Dexec.mainClass="com.mycompany.pbl.SyncStayApp"
```
# Syncstay_scd
