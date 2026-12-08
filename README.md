# Academic ERP - Course Specialisations

A full-stack Spring Boot and React implementation of **2.1 Course Specialisation CRUD**. Admin users can create, read, update, and delete specialisations. Selecting a specialisation displays its registered courses.

## What the application does

- Displays the course specialisation catalogue and the courses linked to each specialisation.
- Lets Admin users create, edit, and delete specialisations; deletion is blocked while courses are assigned.
- Uses Google sign-in to distinguish Admin users from read-only Normal Users.
- Stores catalogue data in H2, with a file-backed database for regular local runs and an in-memory database for the OAuth demo script.

## Run locally

Requirements: Java 17+, Maven 3.9+, and Node.js 20.19+ or 22.12+. A Google OAuth Web client is required for sign-in.

1. Create a Google OAuth Web client. Add `http://localhost:5173` as an authorized JavaScript origin and `http://localhost:8080/login/oauth2/code/google` as an authorized redirect URI. Download the client credentials JSON.
2. Start the API in PowerShell, supplying the Admin account and downloaded credentials path:

   ```powershell
   cd backend
   .\run-local.ps1 -AdminEmail "admin@example.com" -CredentialsPath "$HOME\Downloads\google-oauth.json"
   ```

   The script reads the client ID and secret without displaying them. This launch uses a fresh in-memory database with sample rows; data resets when the backend stops. Accounts not listed in `ADMIN_EMAILS` receive the Normal User role.
3. In a second terminal, start the UI:

   ```powershell
   cd frontend
   npm ci
   npm run dev
   ```

4. Open the Vite URL (normally `http://localhost:5173`) and sign in with Google. Use a separate Google account not configured as an Admin to demonstrate the Normal User role.

The default Spring configuration uses a file-backed H2 database at `backend/data/`; `run-local.ps1` deliberately overrides this with a fresh in-memory database for repeatable OAuth demos.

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
| PUT | `/api/courses/{id}/specialisation` | Move a course; send `{"specialisationId":null}` to unassign |

Duplicate specialisation names are rejected without regard to case. Names are required and limited to 120 characters. A specialisation with registered courses cannot be deleted; move or unassign the courses first.

## Database design

The database design document is available in [`Database_Design_MT2026007.pdf`](./Database_Design_MT2026007.pdf). The executable SQL schema is in [`database/schema.sql`](./database/schema.sql).

The schema defines three tables:

- `course_specialisations` stores each specialisation's unique name and optional description.
- `courses` stores each course's unique code and title.
- `specialisation_course` links courses to specialisations. Its composite primary key prevents duplicate links; foreign keys protect specialisations with assigned courses and clean up links when a course is deleted.

The backend maps these tables to JPA entities and uses H2. The default configuration stores data under `backend/data/`; the OAuth demo script uses a fresh in-memory database instead.

## Architecture, verification, and demo

React UI -> REST controllers -> transactional service/repositories -> JPA entities -> H2. Google OAuth assigns `ADMIN` to addresses listed in `ADMIN_EMAILS`; other signed-in accounts receive `USER`. Writes require Admin, while both roles can read the catalogue.

## Project structure

```text
backend/      Spring Boot REST API, security, persistence, and tests
database/     SQL schema and sample-data scripts
frontend/     React and Vite application
Database_Design_MT2026007.pdf
              Database design document
```

Run backend integration tests and build the frontend:

```powershell
cd backend
mvn test
cd ..\frontend
npm ci
npm run build
```

Suggested viva demo:

1. Sign in as a Normal User; show the catalogue is readable and writes are denied.
2. Sign in as Admin; create, edit, and delete an unassigned specialisation.
3. Demonstrate blank-name validation, duplicate handling with a case-variant name, and delete protection for a specialisation that has courses.
4. Reassign or unassign a course through `PUT /api/courses/{id}/specialisation`, then retry the delete.

Code map: the React screen and session-aware controls are in `frontend/src/main.jsx`; specialisation routes are in `SpecialisationController` and `SpecialisationService`; course routes are in `CourseController`; persistence mappings are in `Specialisation` and `Course`; role mapping and route permissions are in `SecurityConfig`; exception responses are in `ApiExceptionHandler`.
