# Job App

A small, single-user job board built with React, Java 17, Spring Boot, Spring Security and Spring Data JPA. Search by role, description or skill. Create, edit and delete jobs from one page.

## Run locally

Install a JDK 17, Maven 3.9+, Node.js 22 or 24 and npm. Run these commands in a terminal.

```sh
git clone https://github.com/Shrinivas3s1/job-app.git
cd job-app
npm --prefix frontend ci
npm --prefix frontend run build
mvn clean package
java -jar target/job-app-1.0.0.jar
```

Open [Job App](http://127.0.0.1:8097). Sign in as **admin** with the password printed next to **Using generated security password** in the Spring Boot terminal. This temporary password changes on restart. Select **Load examples** on an empty board to add five sample roles, or choose **New job** to write your own.

Spring Boot serves the React bundle and API on the same port. Run the npm build again after editing the UI, then repackage and restart the JAR. If you already have the source, start at the npm commands from the project root.

## Local configuration

| Environment variable | Default |
| --- | --- |
| PORT | 8097 |
| JOB_USER | admin |
| SPRING_SECURITY_USER_PASSWORD | Generated at startup |

Keep credentials outside Git. This demo listens on the loopback address. It uses a single Spring Security account with a session cookie and CSRF protection. Jobs persist in the local H2 database under `data/` relative to the directory where you launch Java. Use the same working directory on each launch. No database server or cloud account is required.

## API

The browser first requests `GET /api/session` for the username and CSRF token. Sign in by posting form fields `username` and `password` to `/api/login`. Keep the session cookie, send the token as `X-CSRF-TOKEN` for writes, and fetch a fresh token after signing in. Use `POST /api/logout` to end the session.

| Action | Endpoint |
| --- | --- |
| List jobs or search titles and descriptions | GET /api/jobs?q=java |
| Read one | GET /api/jobs/{id} |
| Create | POST /api/jobs |
| Edit | PUT /api/jobs/{id} |
| Delete | DELETE /api/jobs/{id} |
| Populate an empty board | POST /api/examples |

Example JSON for a new job

```json
{
  "postProfile": "Java Developer",
  "postDesc": "Build APIs for a small booking platform.",
  "reqExperience": 2,
  "postTechStack": ["Java", "Spring Boot", "SQL"]
}
```

The server assigns IDs. The UI searches skills locally as well. The board also recognizes the course-style jobPost and jobPosts routes. Editing uses PUT. Loading examples requires an authenticated POST to /load or /api/examples.

## Tests

Run `mvn test` for the HTTP integration test. It starts an isolated in-memory database and tests authentication, CSRF, validation, CRUD, search, example loading and logout. Run `npm --prefix frontend audit` to inspect frontend dependencies.

## Background

This independent implementation follows the job posting exercise in [Navin Reddy's Spring course](https://github.com/navinreddy20/spring6-course/tree/80e0c059c5c259ef6009838a934ed9e92865c3d7). The [secured REST lesson](https://github.com/navinreddy20/spring6-course/tree/80e0c059c5c259ef6009838a934ed9e92865c3d7/13%20Securing%20Job%20app/13.4%20Job%20App%20Is%20Secure%20Now/spring-boot-rest) and [React CRUD example](https://github.com/navinreddy20/spring6-course/tree/80e0c059c5c259ef6009838a934ed9e92865c3d7/React%20UI/CRUD%20UI) informed the workflow. This repository has its own source, session authentication, H2 storage and React interface.
