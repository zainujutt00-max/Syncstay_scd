Project Workflow — Hostel Roommate Matching System

Overview
- Purpose: GUI-based system for students, admins, and the owner to manage hostel rooms, buildings, roommate matching, and payments.
- Actors: Owner, Admin, Student

Data Storage
- Files under `data/`: `students.txt`, `rooms.txt`, `requests.txt`, `buildings.txt`, `building_requests.txt`.
- Models: `Student`, `Room`, `Building`, `RoommateRequest`, `BuildingTransferRequest`.

Developer: Build & Test
- Compile:

```bash
mvn -DskipTests compile
```

- Run the application (jar):

```bash
mvn package
java -jar target/hostel-system.jar
```

- Run tests (JUnit 5):

```bash
mvn test
```

User Workflows

1) Owner
- Login as owner (use credentials configured in `LoginPanel` UI).
- Add Building: Owner → Buildings → Add Building (set name, side, floors, rooms-per-floor).
- Assign Admin: Owner can set `assignedAdminId` on a Building which grants the admin permission to manage rooms in that building.
- Review Transfer Requests: Approve or Decline requests sent by admins to change building assignment.

2) Admin
- Login as admin (one admin per building or multiple admins if assigned).
- Manage Rooms: Create/Edit rooms in assigned building, set capacity, features (AC, attached bathroom), view occupancy.
- Handle Roommate Requests: View incoming roommate requests, accept/decline; accepted requests still require admin to assign room pairings.
- Request Transfer: Admin can request to change building assignment; owner receives a `BuildingTransferRequest` and may approve/decline.

3) Student
- Sign Up / Login: Create account and complete profile.
- Browse Rooms: View available rooms filtered by building/hostel side.
- Send Roommate Request: Send a request to another student; both sides can accept.
- Payments: View `hostelFeeDue`, `hostelFeePaid`. Payment status shows `Not Set`, `Pending`, `Partial`, or `Paid` based on amounts.

Persistence & Compatibility Notes
- When buildings are added, rooms should be created or migrated to include `buildingId`.
- If `buildings.txt` is missing, the application derives buildings from room `blockName` at startup.
- Tests are located under `src/test/java` and use JUnit 5.

Troubleshooting
- Ensure `JAVA_HOME` points to a JDK (matching Maven compiler target 21).
- If tests or build fail, run `mvn -X test` for verbose diagnostics.

Contact / Next Steps
- To add more automated integration tests, expand the test suite under `src/test/java/com/mycompany/pbl`.
- For UI polish, review `AdminDashboardPanel`, `OwnerDashboardPanel`, and `LoginPanel`.

Diagram

```mermaid
flowchart LR
	subgraph Actors
		Owner[Owner]
		Admin[Admin]
		Student[Student]
	end

	subgraph App[Application UI / AppFrame]
		Rooms[Rooms]
		Buildings[Buildings]
		Requests[Requests]
		Payments[Payments]
	end

	Student -->|Sign Up / Login| App
	Student -->|Browse Rooms| Rooms
	Student -->|Send Roommate Request| Requests
	Student -->|Make Payment| Payments

	Admin -->|Manage Rooms| Rooms
	Admin -->|View/Respond Requests| Requests
	Admin -->|Request Building Transfer| Owner

	Owner -->|Add / Configure Buildings| Buildings
	Owner -->|Approve/Decline Transfer| Requests

	Buildings --> Rooms
	Requests --> Admin
	Requests --> Owner

	classDef actor fill:#f9f,stroke:#333,stroke-width:1px;
	class Owner,Admin,Student actor;
```

