# SkillConnect – Online Course Management Platform

SkillConnect is a full-stack online course management platform built with **React JS**, **Spring Boot (two independent microservices)**, **Spring Data JPA / Hibernate**, and **MySQL 8**.

## Architecture

- **Course Service** (`course-service`, Port `8081`): Manages courses (`id`, `title`, `category`, `description`, `duration`, `trainer`, `fee`), search by name/category, and Admin-only course mutations (`POST`, `PUT`, `DELETE`).
- **Enrollment Service** (`enrollment-service`, Port `8082`): Manages users (`STUDENT` / `ADMIN` roles), registration, login, HTTP Basic authentication verification, duplicate-enrollment checks, and student enrollments. Communicates with Course Service via `RestTemplate` (`GET /api/courses/{id}`) to verify course availability before enrolling and to enrich enrollment details.
- **React Frontend** (`frontend`, Port `5173`): React Router SPA with role-protected routes, Axios integration, client-side validation, and responsive UI.

## Project Structure

```text
skillconnect/
├── course-service/        # Spring Boot Microservice 1 (Port 8081)
├── enrollment-service/    # Spring Boot Microservice 2 (Port 8082)
├── frontend/              # React JS + React Router + Axios (Port 5173)
├── database/init.sql      # MySQL 8 database creation script
└── .env.example           # Sample environment variables
```

## Prerequisites

- Java 21+ (or Java 17+)
- Maven 3.9+
- Node.js 18+ and npm
- MySQL 8 running on `localhost:3306`

## Setup & Running Locally

### 1. Configure MySQL 8
Run `database/init.sql` in MySQL (or let `createDatabaseIfNotExist=true` create the schemas automatically):
```sql
CREATE DATABASE IF NOT EXISTS skillconnect_course_db;
CREATE DATABASE IF NOT EXISTS skillconnect_enrollment_db;
```
Set your MySQL credentials in environment variables (PowerShell example):
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

### 2. Start Enrollment Service (`8082`)
When admin seeding is enabled (`SEED_ADMIN=true`, the default), set the initial Admin password in your local environment before starting `enrollment-service`:
```powershell
$env:ADMIN_PASSWORD="your_admin_password"
cd enrollment-service
mvn spring-boot:run
```
On first startup, if no `ADMIN` user exists yet, an Admin account is seeded using `ADMIN_EMAIL` (default `admin@skillconnect.com`) and the `ADMIN_PASSWORD` value you configured. Set `$env:SEED_ADMIN="false"` to skip automatic admin seeding.

### 3. Start Course Service (`8081`)
```powershell
cd course-service
mvn spring-boot:run
```
On first startup, 4 starter courses are seeded automatically if the `courses` table is empty.

### 4. Start React Frontend (`5173`)
```powershell
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.

## REST API Endpoints

### Course Service (`http://localhost:8081`)
- `GET /api/courses` — List all courses (supports `?keyword=` and `?category=`)
- `GET /api/courses/search?keyword=&category=` — Search courses by title or category
- `GET /api/courses/{id}` — Get course details
- `POST /api/courses` — Add a course (**Admin Basic Auth required**)
- `PUT /api/courses/{id}` — Update a course (**Admin Basic Auth required**)
- `DELETE /api/courses/{id}` — Delete a course (**Admin Basic Auth required**)

### Enrollment Service (`http://localhost:8082`)
- `POST /api/auth/register` — Register a new `STUDENT`
- `POST /api/auth/login` — Authenticate `STUDENT` or `ADMIN`
- `GET /api/auth/verify` — Verify Basic Auth header (used by Course Service)
- `POST /api/enrollments` — Enroll authenticated `STUDENT` in a course (verifies course with Course Service and blocks duplicates)
- `GET /api/enrollments/student/{studentId}` — View enrollments for a student (**Owner Student or Admin Basic Auth required**)
- `GET /api/enrollments/my` — View enrollments for the authenticated student

## Running Tests

```powershell
# Course Service tests
mvn -f course-service/pom.xml test

# Enrollment Service tests
mvn -f enrollment-service/pom.xml test

# Frontend production build verification
npm --prefix frontend run build
```
