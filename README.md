# DevConnect API (Lab 01)

**Group:** Group A (`DevConnect-2`)

## Setup & Database Instructions
1. Ensure **Java 17+** and **PostgreSQL** are installed locally.
2. Create a PostgreSQL database named `devConnect`:
   ```sql
   CREATE DATABASE "devConnect";
   ```
3. Provide your local database password without committing credentials—either:
   - Set environment variable `DB_PASSWORD` (and optionally `DB_URL`, `DB_USERNAME`), **or**
   - Create `src/main/resources/application-local.properties` (gitignored):
     ```properties
     spring.datasource.password=YOUR_POSTGRES_PASSWORD
     ```
4. Run the application:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   *(On startup, 5 starter skills—Java, Spring Boot, PostgreSQL, React, Docker—are seeded if the `skills` table is empty.)*

## API Endpoints

### Developer (`/api/v1/developers`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create developer | `201`, `400`, `404`, `409` |
| `GET` | `/api/v1/developers` | List all developers | `200` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200`, `404` |
| `PUT` | `/api/v1/developers/{id}` | Full update developer | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update developer | `200`, `400`, `404`, `409` |
| `GET` | `/api/v1/developers/search?skill=` | Search developers by skill name | `200` |

### Project (`/api/v1/projects`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create project | `201`, `400`, `404`, `409` |
| `GET` | `/api/v1/projects` | List all projects | `200` |
| `GET` | `/api/v1/projects/{id}` | Get project by ID | `200`, `404` |
| `PUT` | `/api/v1/projects/{id}` | Full update project | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update project | `200`, `400`, `404`, `409` |
| `GET` | `/api/v1/projects/search?skill=` | Search projects by skill name | `200` |
| `GET` | `/api/v1/projects/developers/{id}` | Get projects owned by or enrolling a developer | `200`, `404` |

## DTO Contracts
- **Server-controlled fields:** `id`, `createdAt`, and `updatedAt` are never accepted in request DTOs and remain unchanged on updates.
- **Developer Request DTOs** (`CreateDeveloperRequestDTO`, `UpdateDeveloperRequestDTO`, `PatchDeveloperRequestDTO`): `name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skillIds` (`List<Long>`).
- **Developer Response DTO** (`DeveloperResponseDTO`): `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (`List<String>`), `activeProjectCount`, `createdAt`, `updatedAt`.
- **Project Request DTOs** (`CreateProjectRequestDTO`, `UpdateProjectRequestDTO`, `PatchProjectRequestDTO`): `projectTitle`, `description`, `ownerId` (`Long`), `githubUrl`, `techStackIds` (`List<Long>`).
- **Project Response DTO** (`ProjectResponseDTO`): `id`, `projectTitle`, `description`, `githubUrl`, `ownerId`, `ownerName`, `techStack` (`List<String>`), `memberCount`, `createdAt`.
- **PUT vs. PATCH behavior:**
  - `PUT` replaces all editable fields (including optional fields and skill/tech-stack lists).
  - `PATCH` applies only non-null fields; `null` values (whether omitted from JSON or sent explicitly as `null`) leave the existing entity field unchanged.

## Verification Performed
- Ran `.\mvnw.cmd test` (`DevConnectApplicationTests`) against PostgreSQL `devConnect`.
- Verified Developer and Project `POST`, `GET` (single and list), `PUT`, `PATCH` (confirming untouched fields remain unchanged), matching and non-matching skill searches, `GET /api/v1/projects/developers/{id}`, unknown ID `404` responses, and duplicate email/phone/project-title `409` responses.
- Restarted the application and confirmed saved updates persisted in PostgreSQL.
- Postman collection included in `DevConnect-Lab01.postman_collection.json`.

## Incomplete Work
None — all required Developer and Project endpoints, DTOs, services, and JPA repository methods are implemented.
