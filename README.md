# Job Portal Backend

A role-based job portal REST API built with **Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA, MySQL/H2, Docker**.
Recruiters post jobs and manage applicants; candidates build profiles, upload resumes, apply, and track application status.

## Features
- JWT authentication with role-based access (**CANDIDATE**, **RECRUITER**)
- Recruiters: create, update, and close jobs; view applicants; download resumes; move applications through the hiring pipeline
- Candidates: manage profile, upload resume (PDF/DOCX, max 2MB, stored under a UUID name), apply, track status
- Public job search with keyword, location, and job-type filters plus pagination
- Duplicate-application prevention (DB unique constraint plus a service check)
- Ownership checks: a recruiter can only manage their own jobs and applications
- Application lifecycle: `APPLIED -> UNDER_REVIEW -> SHORTLISTED -> INTERVIEW -> SELECTED / REJECTED`
- Global exception handling, request validation, Swagger UI, unit tests (JUnit 5 + Mockito), Docker support

## Screenshots

### API Overview
![Swagger](screenshots/01-swagger-overview.png)

### Job Search with Filters
![Job Search](screenshots/04-job-search.png)

### Application Tracking
![Update Status](screenshots/06-update-status.png)

## Tech Stack
Java 17 | Spring Boot 3.2 | Spring Security + JWT (jjwt) | Spring Data JPA (Hibernate) | MySQL / H2 | Maven | Lombok | springdoc-openapi | JUnit 5 + Mockito | Docker

## Run Locally (no database setup needed)
Maven is not required: the project includes the Maven Wrapper (only JDK 17+ is needed).
```bash
# Windows
mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```
Uses an in-memory H2 database by default. Open Swagger UI at http://localhost:8080/swagger-ui.html

### With MySQL
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```
Configure with env vars `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`.

### With Docker
```bash
docker compose up --build
```

## Run Tests
```bash
./mvnw test
```

## API Overview

| Method | Endpoint | Role | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register candidate or recruiter |
| POST | `/api/auth/login` | Public | Login, returns JWT |
| GET | `/api/jobs` | Public | Search jobs (`keyword`, `location`, `type`, `page`, `size`) |
| GET | `/api/jobs/{id}` | Public | Job details |
| GET/PUT | `/api/candidate/profile` | Candidate | View or update profile |
| POST | `/api/candidate/resume` | Candidate | Upload resume (multipart, field `file`) |
| POST | `/api/jobs/{id}/apply` | Candidate | Apply to a job |
| GET | `/api/candidate/applications` | Candidate | Track my applications |
| POST | `/api/recruiter/jobs` | Recruiter | Post a job |
| GET | `/api/recruiter/jobs` | Recruiter | List my jobs |
| PUT | `/api/recruiter/jobs/{id}` | Recruiter | Update a job |
| DELETE | `/api/recruiter/jobs/{id}` | Recruiter | Close a job |
| GET | `/api/recruiter/jobs/{id}/applications` | Recruiter | View applicants |
| PATCH | `/api/recruiter/applications/{id}/status` | Recruiter | Update application status |
| GET | `/api/recruiter/applications/{id}/resume` | Recruiter | Download applicant resume |

In Swagger UI, click **Authorize** and paste the JWT from the login response. In VS Code, `requests.http` has ready-made requests (install the REST Client extension).

## Project Structure
```
src/main/java/com/jobportal
  config/      SecurityConfig, SwaggerConfig
  controller/  Auth, Job (public), Recruiter, Candidate
  dto/         request and response records
  entity/      User, CandidateProfile, Company, Job, Application
  enums/       Role, JobType, JobStatus, ApplicationStatus
  exception/   custom exceptions + GlobalExceptionHandler
  repository/  Spring Data JPA repositories
  security/    JwtUtil, JwtFilter, UserDetailsServiceImpl
  service/     business logic
  util/        FileStorageService
```

## Future Improvements
Email notifications on status change, Redis caching for job listings, resume storage on AWS S3, job recommendations by skill match, admin module.
