# Academic ERP · Course Specialisations

A full stack Spring Boot and React implementation of **2.1 Course Specialisation CRUD**. Admin department users can create, read, update, and delete specialisations. Selecting a specialisation displays its registered courses.

## Run locally

Requirements: Java 17+, Maven 3.9+, Node.js 20+.

1. Start the API:

   ```powershell
   cd backend
   mvn spring-boot:run
   ```

2. In another terminal, start the UI:

   ```powershell
   cd frontend
   npm install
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

Duplicate names are rejected without regard to case. Names are required and limited to 120 characters. A specialisation with registered courses cannot be deleted; move the courses first. Course records can be seeded or managed through the course API.

## Database design

`database/schema.sql` gives the relational schema. A specialisation has many courses; each course references at most one specialisation. The nullable course foreign key allows courses to be unassigned. The foreign key restricts deleting a specialisation with courses, matching the API's conflict response.
