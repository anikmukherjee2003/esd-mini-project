# Academic ERP · Course Specialisations

A full stack Spring Boot and React implementation of **2.1 Course Specialisation CRUD**. Admin department users can create, read, update, and delete specialisations. Selecting a specialisation displays its registered courses.

## Run locally

Requirements: Java 17+, Maven 3.9+, Node.js 22.12+ (or compatible Vite-supported release).

1. Start the API:

   ```powershell
   cd backend
   mvn spring-boot:run
   ```

2. In another terminal, start the UI:

   ```powershell
   cd frontend
   npm ci
   npm run dev
   ```

3. Open the Vite URL printed in the terminal (normally `http://localhost:5173`). The API runs at `http://localhost:8080`; H2 persists its database in `backend/data/`.

The first API startup seeds example specialisations and courses if the database is empty. Delete them through the UI or database before using this as a real catalogue.

## API

| Method | Route | Purpose |
|---|---|---|
| GET | `/api/specialisations` | List specialisations with their courses |
| GET | `/api/specialisations/{id}` | Read one specialisation with its courses |
| POST | `/api/specialisations` | Create (`name`, optional `description`) |
| PUT | `/api/specialisations/{id}` | Update (`name`, optional `description`) |
| DELETE | `/api/specialisations/{id}` | Delete when no courses are assigned |
| GET | `/api/courses` | List courses |
| POST | `/api/courses` | Add a course (`code`, `title`, optional `specialisationId`) |
| PUT | `/api/courses/{id}/specialisation` | Reassign a course; send `{"specialisationId":null}` to unassign |

Duplicate names are rejected without regard to case. Names are required and limited to 120 characters. A specialisation with registered courses cannot be deleted; move the courses first. Course records can be seeded or managed through the course API.

## Database design

`database/schema.sql` gives the relational schema. A specialisation has many courses; each course references at most one specialisation. The nullable course foreign key allows courses to be unassigned. The foreign key restricts deleting a specialisation with courses, matching the API's conflict response.

## Architecture and verification

React UI → REST controller → transactional SpecialisationService → Spring Data JPA repositories → H2.
The course helper endpoints use transactional controller methods. DTOs keep persistence entities out of JSON.
Run the integration tests (isolated in-memory H2, sample seeding disabled):

```sh
cd backend
mvn test
cd ../frontend
npm ci
npm run build
```

The tests cover CRUD, validation, case-insensitive duplicate names, missing IDs, linked course display, and referential deletion protection. The UI is a local academic prototype: "Admin Department" is a role label, not authentication. Deploy only behind real authentication/authorization and HTTPS; do not expose the local H2 console. Case-insensitive duplicate checks are application-level; concurrent case-variant writes would need a normalized database uniqueness constraint. The schema is the project's local ERP slice, not a verified copy of the institute's full database reference.

To run without sample data, set `APP_SEED_ENABLED=false` before starting the backend.
