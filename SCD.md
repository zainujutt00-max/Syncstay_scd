# SCD Project — SyncStay (Hostel Management)

**Domain:** Student / Hostel Management (variant of Student Management System)  
**Track:** Web Application (Maven) + legacy Desktop (Swing) in same repo  
**Persistence:** **In-memory H2** via Spring Data JPA (default). Optional **MySQL** profile for Docker/production-style runs. No local `data/` files.

## SCD compliance matrix

| Requirement | Implementation |
|-------------|----------------|
| MVC architecture | `model/`, `controller/`, `service/`, `repository/`, `utility/`, `config/` |
| User authentication | Login, signup, session (`SessionUser`), role-based routes |
| CRUD operations | Students, hostels, rooms, join requests (create/read/update via web + file save) |
| Search / filtering | Gender/hostel matching, roommate suggestions, admin student lists |
| Data persistence | `LocalDataStore` + `File*Repository` → `data/*.txt` |
| Input validation | `ValidationUtil`, `AuthService`, controller redirects with errors |
| Exception handling | Try/catch in persistence; `IllegalArgumentException` in validation |
| UML diagrams | Separate project report (Use Case, Class, Sequence, Activity) |
| JUnit (10–15+ tests) | `src/test/java` — run `mvn test` |
| Docker | `Dockerfile`, `docker-compose.yml` |
| CI/CD | `.github/workflows/scd-ci.yml` |

## Technology mapping (guidelines vs this project)

| SCD guideline | SyncStay |
|---------------|----------|
| Servlets + JSP | **Spring MVC** (`@Controller`) + **Thymeleaf** (server-side views, same role as JSP) |
| JDBC + MySQL | **Spring Data JPA** — H2 (default) or MySQL (`application-mysql.properties`) |
| Maven structure | `pom.xml`, `src/main/java`, `src/main/resources/templates` |
| Session management | `HttpSession` + `WebConfig` interceptor |

## Project structure

```
src/main/java/com/mycompany/pbl/
├── SyncStayApplication.java      # Main entry (web)
├── Student.java, Room.java, ...  # Domain entities (model layer)
├── model/                        # DTOs: SessionUser, HostelJoinRequest, ...
├── controller/                   # Web controllers (MVC Controller)
├── service/                      # Business logic (AppStateService, AuthService, ...)
├── repository/                   # File persistence (MVC Repository)
├── utility/                      # HostelUtils, ValidationUtil, ...
├── config/                       # WebConfig (auth interceptor)
└── (Swing: AppFrame, *Panel)    # Desktop track (legacy)

src/main/resources/templates/     # View layer (Thymeleaf ≈ JSP)
data/                             # Persisted files
docs/                             # Report prompts (optional)
```

## Run & test

```bash
mvn clean test          # JUnit
mvn spring-boot:run     # http://localhost:8080
mvn package -DskipTests
docker build -t syncstay .
docker compose up
```

## UML diagrams

UML diagrams are maintained in the separate SCD report document, not in this repository.

## Evaluation checklist (self-check)

- [x] Requirements & analysis — `SCD.md`, `README.md`
- [x] UML — separate report document
- [x] Implementation — MVC packages + full SyncStay flows
- [x] UI — Thymeleaf web + Swing desktop in repo
- [x] Testing — 15+ JUnit tests (`mvn test`)
- [x] Docker — `Dockerfile`
- [x] CI/CD — GitHub Actions workflow
