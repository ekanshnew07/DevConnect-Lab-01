# DevConnect API (Spring Boot Lab 01 – Group A)

## Project Overview

DevConnect is a Spring Boot REST API for managing **Developers**, **Projects**, **Skills**, and **Project Memberships** using a layered architecture (`Controller` → `Service` → `Repository` → `PostgreSQL`), with strict DTO boundaries at the API layer.

- **Group:** Group A (`DevConnect-2`)
- **Modules:** Developer Module (`/api/v1/developers`) and Project Module (`/api/v1/projects`)

---

## Technology Stack

- **Java:** 17 (source/target release 17)
- **Framework:** Spring Boot 4.1.2 (Spring WebMVC, Spring Data JPA, Spring Validation)
- **ORM:** Hibernate ORM
- **Database:** PostgreSQL
- **Build Tool:** Apache Maven (`mvnw` / `mvnw.cmd`)

---

## Prerequisites

- JDK 17+
- PostgreSQL running locally on port `5000`
- Maven (or Maven Wrapper `./mvnw` / `.\mvnw.cmd`)
- Postman (optional, for importing `DevConnect_Lab01.postman_collection.json`)

---

## Database Setup Instructions

1. Ensure PostgreSQL is running on `localhost:5000`.
2. Create the local database and user (if not already created):

```sql
CREATE DATABASE devconnect_lab;
CREATE USER devconnect_local WITH PASSWORD 'your_local_password';
GRANT ALL PRIVILEGES ON DATABASE devconnect_lab TO devconnect_local;
\c devconnect_lab
GRANT ALL ON SCHEMA public TO devconnect_local;
```

3. `src/main/resources/application.properties` is pre-configured with:
   - `server.port=8080`
   - `spring.datasource.url=jdbc:postgresql://localhost:5000/devconnect_lab`
   - `spring.datasource.username=devconnect_local`
   - `spring.datasource.password=${DB_PASSWORD}`
   - `spring.jpa.hibernate.ddl-auto=update`

---

## Environment Variable Configuration

Set the `DB_PASSWORD` environment variable before starting the application (never hardcode or commit passwords):

**Windows PowerShell:**
```powershell
$env:DB_PASSWORD = "your_local_password"
```

**macOS / Linux:**
```bash
export DB_PASSWORD="your_local_password"
```

---

## How to Run the Application

```powershell
# Compile
.\mvnw.cmd compile

# Run on port 8080
.\mvnw.cmd spring-boot:run
```

Verify the server is up:
- `GET http://localhost:8080/health`
- `GET http://localhost:8080/api/v1/status`

---

## Implemented API Endpoints

### Health Endpoints
| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `GET` | `/health` | Plain-text health check | `200 OK` |
| `GET` | `/api/v1/status` | JSON status metadata | `200 OK` |

### Developer Endpoints (`/api/v1/developers`)
| Method | Endpoint | Description | Success Status | Error Statuses |
|---|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a new developer | `201 Created` | `400`, `409` |
| `GET` | `/api/v1/developers` | List all developers (summary DTOs) | `200 OK` | — |
| `GET` | `/api/v1/developers/{id}` | Retrieve a developer by ID | `200 OK` | `404` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Case-insensitive skill search | `200 OK` | `400` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement update of permitted fields | `200 OK` | `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of supplied fields | `200 OK` | `400`, `404`, `409` |

### Project Endpoints (`/api/v1/projects`)
| Method | Endpoint | Description | Success Status | Error Statuses |
|---|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a new project | `201 Created` | `400`, `404`, `409` |
| `GET` | `/api/v1/projects` | List all projects (summary DTOs) | `200 OK` | — |
| `GET` | `/api/v1/projects/{id}` | Retrieve a project by ID | `200 OK` | `404` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Case-insensitive tech stack search | `200 OK` | `400` |
| `GET` | `/api/v1/projects/developers/{id}` | Projects owned by or enrolling developer `id` | `200 OK` | `404` |
| `PUT` | `/api/v1/projects/{id}` | Full replacement update of permitted fields | `200 OK` | `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of supplied fields | `200 OK` | `400`, `404`, `409` |

---

## Request and Response Field Descriptions

### Server-Controlled Fields
- `id`, `createdAt`, `updatedAt`, `joinedAt`, `activeProjectCount`, and `memberCount` are server-managed/computed and are never accepted from request DTOs.

### Developer DTOs

#### `CreateDeveloperRequestDTO` (`POST`) & `UpdateDeveloperRequestDTO` (`PUT`)
| Field | Type | Required | Constraints / Behavior |
|---|---|---|---|
| `name` | `String` | Yes | 2–100 chars, non-blank |
| `email` | `String` | Yes | Valid email, unique (case-insensitive) |
| `phoneNumber` | `String` | Yes | E.164 format (`+...`, 8–16 chars), unique |
| `bio` | `String` | Yes | Non-blank, max 2000 chars |
| `yearsOfExperience` | `Double` | Yes | 0 to 60 |
| `githubUrl` | `String` | No | Valid URL; on `PUT`, omitted/`null` clears the field |
| `linkedInUrl` | `String` | No | Valid URL; on `PUT`, omitted/`null` clears the field |
| `skills` | `List<String>` | No | Skill names (case-insensitive match or auto-created); on `PUT`, omitted/`null` clears skills |

#### `PatchDeveloperRequestDTO` (`PATCH`)
- All fields above are optional.
- **Omitted and explicit `null` handling:** Both omitted fields and explicit `null` values leave the existing persisted value unchanged. Non-null `name`, `email`, `phoneNumber`, or `bio` cannot be blank (`400 Bad Request`). Passing an empty string `""` for optional `githubUrl` or `linkedInUrl` clears the URL to `null`. Passing an empty list `[]` for `skills` clears existing skills.

#### `DeveloperResponseDTO` (Single-Object Response)
- `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (`List<String>`), `activeProjectCount` (`int`), `createdAt`, `updatedAt`.

#### `DeveloperSummaryDTO` (List Response)
- `id`, `name`, `email`, `yearsOfExperience`, `skills` (`List<String>`), `activeProjectCount`.

---

### Project DTOs

#### `CreateProjectRequestDTO` (`POST`) & `UpdateProjectRequestDTO` (`PUT`)
| Field | Type | Required | Constraints / Behavior |
|---|---|---|---|
| `projectTitle` | `String` | Yes | 2–150 chars, unique per owner (case-insensitive) |
| `description` | `String` | Yes | Non-blank, max 2000 chars |
| `ownerId` | `Long` | Yes | Must reference an existing `Developer` (`404` if missing) |
| `techStack` | `List<String>` | No | Skill names; on `PUT`, omitted/`null` clears tech stack |
| `githubUrl` | `String` | No | Valid URL; on `PUT`, omitted/`null` clears the field |
| `members` | `List<{developerId, role}>` | No | `role` defaults to `CONTRIBUTOR` (`OWNER`, `ADMIN`, `MENTOR`, `CONTRIBUTOR`); duplicate `developerId` returns `409 Conflict` |

#### `PatchProjectRequestDTO` (`PATCH`)
- All fields above are optional.
- **Omitted and explicit `null` handling:** Omitted fields and explicit `null` values leave existing values unchanged. Non-null `projectTitle` or `description` must not be blank. Passing `""` for `githubUrl` clears it to `null`. Passing `[]` for `techStack` or `members` clears that collection.

#### `ProjectResponseDTO` (Single-Object Response)
- `id`, `projectTitle`, `description`, `techStack` (`List<String>`), `owner` (`{ id, name, email }`), `members` (`List<{ developerId, developerName, role, joinedAt }>`), `memberCount`, `githubUrl`, `createdAt`.

#### `ProjectSummaryDTO` (List Response)
- `id`, `projectTitle`, `description`, `techStack` (`List<String>`), `ownerId`, `ownerName`, `memberCount`, `githubUrl`, `createdAt`.

---

## Testing Instructions

1. Import [`DevConnect_Lab01.postman_collection.json`](./DevConnect_Lab01.postman_collection.json) into Postman.
2. Ensure the application is running at `http://localhost:8080` with PostgreSQL active on port `5000`.
3. Execute the requests in order:
   - **Health**: verify `/health` and `/api/v1/status`.
   - **Developers**: create two developers, verify `409 Conflict` on duplicate email/phone, list developers, get by ID, verify `404` on unknown ID, test skill search (matching and nonmatching), test `PUT` full replacement, and test `PATCH` partial update confirming untouched fields stay unchanged.
   - **Projects**: create a project with `ownerId`, `techStack`, and `members`, verify `404` for unknown owner and `409` for duplicate project title under the same owner, list projects, get by ID, search by matching/nonmatching skill, retrieve projects by developer ID (both owned and enrolled), test `PUT` full replacement, and test `PATCH` partial update.
4. Restart the application and execute `GET /api/v1/developers` and `GET /api/v1/projects` to confirm data persists in PostgreSQL.

---

## Verification Results

All checks below were executed against the running Spring Boot (`4.1.2`) application on `http://localhost:8080` connected to PostgreSQL (`localhost:5000/devconnect_lab`) using the requests in [`DevConnect_Lab01.postman_collection.json`](./DevConnect_Lab01.postman_collection.json) and edge-case checks (`33/33` requests passed):

- **Build & Startup:** `.\mvnw.cmd clean compile` compiled all 36 source files (`BUILD SUCCESS`); Spring Boot started cleanly on port `8080` with PostgreSQL connected.
- **Health Endpoints:** `GET /health` and `GET /api/v1/status` returned `200 OK`.
- **Developer CRUD & Updates:**
  - `POST /api/v1/developers` created developers (`201 Created`) with server-generated `id`, `createdAt`, `updatedAt`, and resolved `skills`.
  - `GET /api/v1/developers` returned `200 OK` with `DeveloperSummaryDTO` items; `GET /api/v1/developers/{id}` returned `200 OK` with `DeveloperResponseDTO` (including computed `activeProjectCount`).
  - `PUT /api/v1/developers/{id}` replaced all permitted fields (clearing omitted optional `linkedInUrl` to `null` and updating `skills`) while preserving `id` and `createdAt`.
  - `PATCH /api/v1/developers/{id}` updated only supplied fields and left omitted and explicit `null` fields unchanged.
- **Project CRUD, Relationships & Updates:**
  - `POST /api/v1/projects` created a project (`201 Created`) resolving `ownerId`, `techStack`, and `members` (`OWNER` and `CONTRIBUTOR`).
  - `GET /api/v1/projects` (`ProjectSummaryDTO`) and `GET /api/v1/projects/{id}` (`ProjectResponseDTO`) returned bounded owner and member summaries without recursive entity relationships.
  - `GET /api/v1/projects/developers/{id}` returned distinct projects for both the owner (`id=1`) and enrolled member (`id=2`).
  - `PUT /api/v1/projects/{id}` replaced permitted fields and updated `members` roles (`OWNER`, `ADMIN`) without violating unique constraints; `PATCH /api/v1/projects/{id}` updated only supplied fields.
- **Skill Searches:**
  - Case-insensitive matching searches (`?skill=java` on developers, `?skill=postgresql` on projects) returned `200 OK` with distinct results.
  - Nonmatching searches (`?skill=Haskell` on developers, `?skill=Rust` on projects) returned `200 OK` with `[]`.
- **Error & Conflict Handling:**
  - Unknown IDs (`99999`) on developer lookup, project lookup, project owner resolution, and projects-by-developer returned `404 Not Found` with `ErrorResponseDTO`.
  - Duplicate developer email/phone (`POST` and `PUT`), duplicate project title for the same owner, and duplicate member `developerId` in a project returned `409 Conflict`.
  - Validation failures, blank PATCH strings, and blank `skill` query parameters returned `400 Bad Request`.
- **Restart Persistence:** Confirmed after restarting the Spring Boot server (new PID `9304` on port `8080` replacing previous PID `9580`) without resetting PostgreSQL:
  - `GET /api/v1/developers`, `GET /api/v1/developers/1`, and `GET /api/v1/developers/2` returned `200 OK` with all PUT/PATCH edits, `skills`, and `activeProjectCount` intact.
  - `GET /api/v1/projects`, `GET /api/v1/projects/1`, `GET /api/v1/projects/developers/1`, and `GET /api/v1/projects/developers/2` returned `200 OK` with `techStack`, `owner`, and `members` (`OWNER` and `ADMIN` roles) intact.
- **Incomplete Functionality:** None for Lab 01 scope.

