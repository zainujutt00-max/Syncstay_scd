# SyncStay — Complete DOCX Generation Prompt

Copy everything below the line and paste into ChatGPT, Claude, Gamma, or any DOCX-generating AI tool.

---

```
Create a professional academic Word document (.docx) for our SCD (Software Construction & Development) final project.

## Project Details
- **Project Name:** SyncStay — Hostel Management & Roommate Matching System
- **Course:** Software Construction & Development (SCD)
- **Group Members:** [INSERT NAMES + ROLL NUMBERS]
- **Supervisor:** [INSERT NAME]
- **Submission Date:** [INSERT DATE]
- **Tech Stack:** Java 21, Spring Boot 3.4.1, Spring MVC, Spring Data JPA, H2 (default) / MySQL (production), Maven, JUnit 5, JaCoCo, Docker, GitHub Actions CI/CD
- **Repository Path:** /home/jutt-saab/5th_sem/SCD/project/pbl

## Document Formatting Rules
- Font: Calibri 11pt body, Arial headings
- Page size: A4, 1-inch margins
- Include: Cover page, Table of Contents (auto), page numbers, header with project name
- Use tables, bullet lists, numbered sections
- Insert placeholder boxes: [INSERT SCREENSHOT HERE] where screenshots are not available
- Professional blue/gray color scheme (academic style)
- Total length: 35–50 pages

---

## DOCUMENT STRUCTURE (follow exactly)

### 1. Cover Page
- University name, department, course title
- Project title: **SyncStay — Hostel Management System**
- Group members, roll numbers, section
- Supervisor name
- Submission date
- Optional: university logo placeholder

### 2. Table of Contents
Auto-generated with page numbers for all sections below.

### 3. Abstract / Executive Summary (1 page)
Brief overview: SyncStay is a web-based hostel management platform supporting 4 user roles (Student, Warden, Owner, Super Admin). It handles hostel registration, student join requests, room assignment, payment verification, roommate matching, and skill sharing. Built using MVC architecture with Spring Boot.

### 4. Introduction (2 pages)
- 4.1 Background & Problem Statement (manual hostel management problems)
- 4.2 Objectives
- 4.3 Scope (in-scope vs out-of-scope)
- 4.4 Target Users (Student, Warden/Admin, Owner, Super Admin)

### 5. Literature Review / Related Work (1 page)
Brief comparison with existing hostel/student management systems.

### 6. Requirements Specification (4–5 pages)

#### 6.1 Functional Requirements (FR) — use table format:
| ID | Requirement | Priority | Role |
|----|-------------|----------|------|
| FR-01 | User registration & login with role-based access | High | All |
| FR-02 | Owner can register new hostel with floors, rooms, location, rent | High | Owner |
| FR-03 | Super Admin approves/rejects owner hostel registration | High | Super Admin |
| FR-04 | Super Admin approves/rejects warden registration | High | Super Admin |
| FR-05 | Owner creates warden accounts | High | Owner |
| FR-06 | Warden assigned to hostel/building | High | Super Admin/Owner |
| FR-07 | Student completes profile (preferences, gender, department) | High | Student |
| FR-08 | Student sends hostel join request (gender-matched) | High | Student |
| FR-09 | Warden approves/rejects student join requests | High | Warden |
| FR-10 | Warden assigns room to individual student or roommate pair | High | Warden |
| FR-11 | Student accepts assigned room | High | Student |
| FR-12 | Student pays monthly room rent (Cash/Bank/Wallet/Card) | High | Student |
| FR-13 | Booking status tracking (NONE → ASSIGNED → ACCEPTED → PAID → CONFIRMED) | High | System |
| FR-14 | Roommate matching with compatibility score (≥75%) | Medium | Student |
| FR-15 | Room preference requests | Medium | Student |
| FR-16 | Skill exchange (teach/learn requests) | Medium | Student |
| FR-17 | Warden blocks/unblocks students | Medium | Warden |
| FR-18 | Student unblock request flow | Medium | Student/Warden |
| FR-19 | Warden hostel fee payment to owner | Medium | Warden |
| FR-20 | Hostel reviews & ratings | Low | Student |
| FR-21 | OSM location search for hostel registration | Low | Owner |
| FR-22 | Notifications & inbox for requests | Medium | Student |

#### 6.2 Non-Functional Requirements (NFR):
| ID | Requirement |
|----|-------------|
| NFR-01 | MVC layered architecture (Controller → Service → Repository → Model) |
| NFR-02 | Response time < 3 seconds for web pages |
| NFR-03 | Input validation on all forms (ValidationUtil, AuthService) |
| NFR-04 | Session-based authentication (HttpSession) |
| NFR-05 | Data persistence via JPA (H2 in-memory / MySQL for production) |
| NFR-06 | Minimum 85% line code coverage (JaCoCo enforced in pom.xml) |
| NFR-07 | Docker containerization support |
| NFR-08 | CI/CD pipeline via GitHub Actions |
| NFR-09 | Cross-browser compatible web UI |
| NFR-10 | Role-based route protection via WebConfig interceptor |

### 7. System Analysis & Design (8–10 pages)

#### 7.1 Use Case Diagram
Insert Use Case diagram (create separately for report — not in code repo).
Describe actors: Student, Warden, Owner, Super Admin
List main use cases per actor.

#### 7.2 Class Diagram
Insert Class diagram (create separately for report).
Describe key classes: Student, Room, Building, PaymentRecord, HostelJoinRequest, AppStateService, Controllers
Include main variables per class for main flow:
- Student: studentId, gender, assignedRoomId, hostelFeeDue, hostelFeePaid, paymentVerified, assignmentStatus
- Building: buildingId, ownerId, assignedAdminId, hostelSide, rentPerMonth, approvalStatus
- Room: roomId, buildingId, capacity, currentOccupancy, monthlyPricePerBed, status
- PaymentRecord: paymentId, userId, amount, paymentMethod, feeMonth, status, kind
- HostelJoinRequest: requestId, studentId, buildingId, adminId, status
- BookingStatus enum: NONE, SUGGESTED, ASSIGNED, ACCEPTED, PAID, CONFIRMED

#### 7.3 Sequence Diagrams
Insert PNGs (create separately for report):
- Sequence — Login flow
- Sequence — Payment flow

#### 7.4 Activity Diagrams
Insert PNGs (create separately for report):
- Activity — Room assignment flow
- Activity — Payment flow

#### 7.5 Main Business Flow (text + flowchart)
Owner registers hostel → Super Admin approves → Warden assigned → Student profile complete → Student join request → Warden approves → Warden assigns room → Student accepts → Student pays → CONFIRMED

#### 7.6 Database Schema
Describe tables: students, rooms, buildings, admins, owners, payments, hostel_join_requests, hostel_registration_requests, roommate_requests, skill_requests, unblock_requests, hostel_reviews, notifications
Reference: src/main/resources/db/schema-mysql.sql

#### 7.7 Architecture Diagram
Layered MVC:
- View Layer: Java Page Views (webview/*)
- Controller Layer: AuthController, StudentController, AdminController, OwnerController, SuperAdminController
- Service Layer: AppStateService, AuthService, HostelJoinService
- Repository Layer: JPA repositories + JpaStudentRepository, JpaRoomRepository, JpaBuildingRepository
- Model Layer: Student, Room, Building, PaymentRecord, etc.
- Database: H2 / MySQL

### 8. Implementation (5–6 pages)

#### 8.1 Technology Stack table
Java 21, Spring Boot 3.4.1, Spring Web MVC, Spring Data JPA, H2, MySQL 8.4, Maven, JUnit 5, JaCoCo, Docker, GitHub Actions

#### 8.2 Project Structure (directory tree)
src/main/java/com/mycompany/pbl/
├── controller/ (12 controllers)
├── service/ (AppStateService — central business logic)
├── repository/ + repository/jpa/
├── model/
├── utility/
├── config/
└── webview/ (page views)

#### 8.3 Key Modules Description:
- Authentication Module (AuthController, AuthService, SessionUser)
- Hostel Management Module (OwnerController, Building, HostelRegistrationRequest)
- Student Booking Module (HostelJoinRequest, BookingStatus)
- Room Assignment Module (AdminController.assignRoom)
- Payment Module (StudentController.pay, PaymentRecord)
- Roommate Matching Module (RoommateMatchingEngine)
- Block/Unblock Module

#### 8.4 Code Snippets (3–4 important ones):
- assignRoom() from AppStateService
- recordPayment() from AppStateService
- login() flow from AuthController
Keep snippets short (10–15 lines each) with syntax highlighting

#### 8.5 Screenshots Section [INSERT SCREENSHOT HERE] for:
- Login page
- Student home (booking stepper)
- Student profile
- Student rooms & payment
- Warden dashboard
- Warden assign room
- Owner add hostel
- Super Admin approve hostel

### 9. Testing (4–5 pages)

#### 9.1 Testing Strategy
- Unit Testing (JUnit 5)
- Integration Testing (Spring Boot Test + H2)
- MVC Testing (MockMvc for controllers)
- Code Coverage (JaCoCo Maven plugin)

#### 9.2 Test Environment
- Java 21, Maven, H2 in-memory database for tests
- Command: mvn clean test

#### 9.3 Test Results Summary Table:
| Metric | Value |
|--------|-------|
| Total Test Cases | 228 |
| Passed | 228 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Test Classes | 50 |
| Build Status | SUCCESS |

#### 9.4 Test Cases Table (sample rows + list all test classes):
| TC-ID | Test Class | Test Method | Description | Expected Result | Status |
|-------|-----------|-------------|-------------|-----------------|--------|
| TC-01 | AuthControllerMvcTest | loginValidStudent | Valid student login | Redirect to /student/home | PASS |
| TC-02 | AuthControllerMvcTest | loginInvalidPassword | Wrong password | Redirect to /login with error | PASS |
| TC-03 | StudentControllerMvcTest | homeRequiresLogin | Unauthenticated access | Redirect to /login | PASS |
| TC-04 | AdminControllerMvcTest | approveJoinRequest | Warden approves join | Status BOOKED | PASS |
| TC-05 | AppStateServiceIntegrationTest | assignRoomSetsFee | Room assign sets hostelFeeDue | Fee = room rent | PASS |
| TC-06 | AppStateServiceRoomFlowTest | recordPaymentConfirms | Full payment confirms booking | BookingStatus.CONFIRMED | PASS |
| TC-07 | StudentTest | recordHostelPayment | Payment updates balance | hostelFeePaid increases | PASS |
| TC-08 | RoomTest | addOccupant | Add student to room | currentOccupancy +1 | PASS |
| TC-09 | RoommateMatchingEngineTest | compatibilityScore | Two similar students | Score ≥ 75 | PASS |
| TC-10 | ValidationUtilTest | validStudentEmail | @student.com email | Returns true | PASS |

List all 50 test classes grouped by layer:
- Controller tests (~15): AuthControllerMvcTest, StudentControllerMvcTest, AdminControllerMvcTest, OwnerControllerMvcTest, SuperAdminBlockedMvcTest, ControllerPostFlowsTest, FullPagesMvcTest, etc.
- Service tests (~10): AppStateServiceIntegrationTest, AppStateServiceRoomFlowTest, AppStateServiceDeepIntegrationTest, AuthServiceTest, HostelJoinServiceTest, etc.
- Domain tests: StudentTest, RoomTest, BuildingTest, RoommateMatchingEngineTest, RequestManagerTest
- Utility tests: ValidationUtilTest, RoomPricingUtilsTest, HostelUtilsTest, LocationUtilsTest, etc.
- WebView tests: WebviewRenderTest, StudentRoomsPageViewTest, AdminRoomsPageViewTest, etc.

#### 9.5 Code Coverage Report (JaCoCo)
Insert screenshot from: target/site/jacoco/index.html

| Package | Instruction Coverage | Branch Coverage |
|---------|---------------------|-----------------|
| com.mycompany.pbl.service | 85% | 57% |
| com.mycompany.pbl.controller | 78% | 54% |
| com.mycompany.pbl.model | 85% | 85% |
| com.mycompany.pbl.utility | 97% | 82% |
| com.mycompany.pbl.repository | 100% | 100% |
| **TOTAL** | **84%** | **59%** |

Note: Minimum line coverage threshold = 85% (configured in pom.xml jacoco.line.coverage.minimum)

#### 9.6 How to Generate Coverage Report:
mvn clean test
Report at: target/site/jacoco/index.html

### 10. Deployment (3–4 pages)

#### 10.1 Deployment Options

**Option A — Local Development (H2 in-memory):**
mvn spring-boot:run
Open http://localhost:8080

**Option B — MySQL (Local):**
docker compose up mysql -d
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
DB: syncstay, user/pass: syncstay, port: 3306

**Option C — Full Docker Deployment:**
mvn package -DskipTests
docker compose up --build
App: http://localhost:8080
MySQL: localhost:3306

**Option D — JAR Deployment:**
mvn package -DskipTests
java -jar target/pbl-1.0-SNAPSHOT.jar

#### 10.2 Docker Architecture
- mysql:8.4 container (port 3306, volume syncstay_mysql_data)
- syncstay app container (port 8080, profile: mysql)
- docker-compose.yml orchestrates both

#### 10.3 CI/CD Pipeline
GitHub Actions workflow: .github/workflows/scd-ci.yml
Steps: checkout → JDK 21 setup → mvn test → JaCoCo coverage check → build

#### 10.4 Demo Accounts Table:
| Role | Email | Password |
|------|-------|----------|
| Super Admin | admin@syncstay.com | 123456 |
| Owner | Sign up @owner.com | — |
| Warden | Sign up @warden.com | — |
| Student | Sign up @student.com | — |

#### 10.5 Deployment Screenshots [INSERT SCREENSHOT HERE]:
- Terminal: mvn spring-boot:run successful startup
- Browser: localhost:8080 login page
- Docker: docker compose ps (both containers running)
- MySQL: database tables in MySQL Workbench/phpMyAdmin
- CI/CD: GitHub Actions green checkmark

### 11. User Manual (2–3 pages)
Step-by-step guide for each role:

**Student:** Signup → Complete Profile → Browse Hostels → Send Join Request → Wait for Approval → View Assigned Room → Accept Room → Pay Monthly Rent → Booking CONFIRMED

**Warden:** Login → View Pending Join Requests → Approve/Reject → View Students Awaiting Room → Assign Room (single or pair) → Update Room Amenities → Verify Student Payments → Block/Unblock Students if needed

**Owner:** Login → Register New Hostel (name, floors, rooms, location, rent) → Track Registration Status → Create Warden Accounts → Assign Wardens to Hostels → View Hostel List & Reviews

**Super Admin:** Login → Approve/Reject Owner Hostel Registrations → Approve/Reject Warden Signups → View All Students, Owners, Wardens, Hostels → Manage Platform

Include URLs:
- Login: /login
- Student home: /student/home
- Warden dashboard: /admin/dashboard
- Owner dashboard: /owner/dashboard
- Super Admin: /superadmin/dashboard

### 12. Conclusion & Future Work (1 page)

**Achievements:**
- Complete MVC hostel management web application with 4 user roles
- 228 automated tests, 0 failures, 84% code coverage
- UML diagrams (Use Case, Class, Sequence, Activity)
- Docker + MySQL deployment ready
- CI/CD pipeline with GitHub Actions
- Roommate matching algorithm with compatibility scoring
- End-to-end booking flow: join → assign → accept → pay → confirm

**Future Work:**
- Mobile application (Android/iOS)
- SMS/Email push notifications
- Real online payment gateway (JazzCash, Easypaisa, Stripe)
- Admin analytics dashboard with charts
- Multi-language support (Urdu/English)
- Biometric attendance integration

### 13. References
1. Spring Boot Documentation — https://spring.io/projects/spring-boot
2. Spring Data JPA Reference — https://spring.io/projects/spring-data-jpa
3. JUnit 5 User Guide — https://junit.org/junit5/docs/current/user-guide/
4. PlantUML Documentation — https://plantuml.com/
5. JaCoCo Code Coverage — https://www.jacoco.org/jacoco/trunk/doc/
6. Docker Documentation — https://docs.docker.com/
7. MySQL 8.4 Reference Manual — https://dev.mysql.com/doc/
8. Maven Documentation — https://maven.apache.org/guides/

### 14. Appendices

**Appendix A: Full Class List**
List main classes from `src/main/java` (115 types across packages):
- com.mycompany.pbl (domain): Building, Room, Student, RequestManager, RoommateMatchingEngine, etc.
- com.mycompany.pbl.model: AdminAccount, OwnerAccount, PaymentRecord, HostelJoinRequest, etc.
- com.mycompany.pbl.service: AppStateService, AuthService, HostelJoinService, OsmLocationService
- com.mycompany.pbl.controller: 12 controllers
- com.mycompany.pbl.repository + jpa: 21 repository classes
- com.mycompany.pbl.utility: 9 utility classes
- com.mycompany.pbl.webview: 38 page view classes

**Appendix B: UML Diagrams**
Diagrams are included in the submitted report document (Use Case, Class, Sequence Login, Sequence Payment, Activity Assign Room, Activity Payment). Not stored in the code repository.

**Appendix C: pom.xml Key Dependencies**
- spring-boot-starter-web 3.4.1
- spring-boot-starter-data-jpa
- h2 (runtime)
- mysql-connector-j (runtime)
- spring-boot-starter-test
- junit-jupiter
- jacoco-maven-plugin 0.8.13

**Appendix D: Database Schema SQL**
Files:
- src/main/resources/db/schema-h2.sql (default in-memory)
- src/main/resources/db/schema-mysql.sql (MySQL production)
- src/main/resources/db/setup-localhost-mysql.sql (local MySQL setup)

Key tables: students, rooms, buildings, admins, owners, payments, hostel_join_requests, hostel_registration_requests, roommate_requests, skill_requests, room_preference_requests, unblock_requests, hostel_reviews, notifications, app_meta

---

## Assets to Embed (if available):
- UML diagrams: create in separate report (Draw.io, PlantUML, or Word)
- JaCoCo report screenshot from target/site/jacoco/index.html
- Maven test output screenshot showing "Tests run: 228, Failures: 0"
- Application UI screenshots (login, dashboards, payment page)

Generate the complete .docx file with all sections filled in professionally. Use placeholder text [INSERT SCREENSHOT HERE] where images are not available.
```
