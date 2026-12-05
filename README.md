# Academic ERP · Course Specialisations

A full stack Spring Boot and React implementation of **2.1 Course Specialisation CRUD**. Admin department users can create, read, update, and delete specialisations. Selecting a specialisation displays its registered courses.

## Run locally

Requirements: Java 17+, Maven 3.9+, Node.js 20+. Google OAuth Web client credentials are required for sign-in.

1. Start the API with the downloaded Google client credentials. In PowerShell, supply the Google account that should have the Admin role:

   ```powershell
   cd backend
   .\run-local.ps1 -AdminEmail "admin@example.com"
   ```

   The script reads the client ID and secret from the downloaded credentials JSON without displaying or copying the secret. Add any additional Admin accounts in a comma-separated `ADMIN_EMAILS` value if needed. All other signed-in Google accounts receive the Normal User role. This local OAuth launch uses a fresh in-memory demo database to avoid locking or migrating any existing H2 file; its sample data resets when the backend stops.

2. In another terminal, start the UI:

   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

3. Open the Vite URL printed in the terminal (normally `http://localhost:5173`). The Google OAuth client must have `http://localhost:5173` as an authorized JavaScript origin and `http://localhost:8080/login/oauth2/code/google` as an authorized redirect URI. The API runs at `http://localhost:8080`; H2 persists its database in `backend/data/`.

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

Duplicate names are rejected without regard to case. Names are required and limited to 120 characters. A specialisation with registered courses cannot be deleted; move the courses first. Course records can be seeded or managed through the course API.

## Database design

`database/schema.sql` gives the relational schema based on the supplied Academic-ERP reference. `specialisation_course` is the many-to-many join table between courses and specialisations. The join table's foreign key restricts deleting a specialisation that still has registered courses, matching the API's conflict response. On startup, existing H2 databases are migrated from the earlier direct `courses.specialisation_id` relationship so their course assignments are preserved. The old column is left in place on upgraded databases but is no longer used by the application.

The single-file database design deliverable, including the conceptual model, logical mapping, and SQL examples, is [`database/course-specialisation-database-design.pdf`](database/course-specialisation-database-design.pdf).
