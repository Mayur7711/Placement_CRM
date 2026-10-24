# Placement CRM

A full stack campus placement management system. Students register, build a profile with a PDF resume, get approved for placement, search jobs, check their eligibility, and apply. Admins review registrations, manage job openings, and move applications through the hiring stages.

## Features

**Student**
- Register and log in (access after admin approval)
- Profile with completion percentage and PDF resume upload
- Register for placement once the profile is 100% complete
- Search and filter jobs by keyword, location, company and package
- Automatic eligibility check (minimum CGPA and required skills) with the reason shown
- Apply once per job with a cover note (duplicate applications are blocked)
- Track application status and read notifications
- Personal dashboard

**Admin**
- Approve or reject student registrations and placement requests, with remarks
- Create, edit, publish, close and delete job openings
- View applicants, open their resumes, and mark them Shortlisted, Selected or Rejected
- Dashboard with key numbers

## Tech stack

| Layer | Technology |
| --- | --- |
| Backend | Java, Spring Boot, Spring Security, Spring Data JPA (Hibernate), Bean Validation, Lombok |
| Auth | JWT with role-based access (Admin and Student), BCrypt password hashing |
| Database | MySQL 8 |
| Frontend | React (Vite), React Router, Axios |
| Build | Maven, npm |

## Architecture

The backend follows a layered MVC structure with one responsibility per package:

```
backend/src/main/java/com/placementcrm/backend
  config        security rules, CORS, default admin creation
  security      JWT creation and request filter
  controller    REST endpoints
  service       business rules (eligibility, approvals, applications)
  repository    database access (Spring Data JPA)
  entity        database tables
  dto           request and response objects
  enums         fixed status values
  exception     global error handling
```

Request flow: React -> JWT filter -> Controller -> Service -> Repository -> MySQL.

## Getting started

**Requirements:** JDK 17 or higher, Node.js 18 or higher, MySQL 8.

1. Create the database:
   ```sql
   CREATE DATABASE placement_crm;
   ```
2. Configure the backend: copy `backend/src/main/resources/application-local.properties.example` to `application-local.properties` in the same folder and set your MySQL password, a long JWT secret, and the admin login.
3. Run the backend:
   ```
   cd backend
   .\mvnw.cmd spring-boot:run
   ```
   It starts on http://localhost:8080 and creates the tables and the admin account automatically.
4. Run the frontend:
   ```
   cd frontend
   npm install
   npm run dev
   ```
   Open http://localhost:5173.

## Main API endpoints

| Area | Endpoints |
| --- | --- |
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Student | `/api/student/profile`, `/api/student/placement`, `/api/student/jobs`, `/api/student/applications`, `/api/student/dashboard` |
| Admin | `/api/admin/registrations`, `/api/admin/placements`, `/api/admin/jobs`, `/api/admin/applications/{id}/status`, `/api/admin/dashboard` |
| Shared | `/api/notifications`, `/api/users/me` |

## Business rules

- New registrations are pending until an admin approves them.
- Placement registration needs a 100% complete profile and admin approval.
- Only placement-approved students can view and apply to jobs.
- A student is eligible if their CGPA meets the minimum and they have every required skill.
- One application per student per job, enforced in code and by a unique database constraint.
- Jobs move Draft, Open, Closed. A job with applications cannot be deleted, only closed.

## Future improvements

- Unit and integration tests
- Pagination and database-level search
- Email notifications and refresh tokens
- Docker setup and cloud deployment

## Author

Mayur Dattatraya Ekshinge