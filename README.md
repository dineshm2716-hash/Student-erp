# ChalkLine — School ERP

A full-stack School ERP: **React + Vite** frontend, **Spring Boot 3 (Java 21)** backend, **MySQL** database, **JWT** authentication with refresh-token rotation and role-based access for `SUPER_ADMIN`, `ADMIN`, `TEACHER`, `STUDENT`, `PARENT`.

```
chalkline-erp/
├── backend/          Spring Boot API   (com.schoolerp.*)
│   ├── pom.xml
│   ├── .env.example  ← copy to .env
│   └── src/main/java/com/schoolerp/
│       ├── config/       SecurityConfig, OpenApiConfig, DataSeeder
│       ├── controller/   REST endpoints (no business logic)
│       ├── dto/          Dtos.java – all request/response records
│       ├── entity/       22 JPA entities = 22 tables
│       ├── repository/   Spring Data interfaces
│       ├── service/      business rules + AccessService (ownership checks)
│       ├── security/     JwtService, JwtAuthFilter, LoginAttemptService
│       ├── exception/    ApiException + GlobalExceptionHandler
│       └── util/         GradeUtil, CsvUtil, TokenUtil, Roles
├── frontend/         React app
│   └── src/ components/ context/ hooks/ layouts/ pages/{auth,admin,teacher,student,parent}/ routes/ services/ utils/
├── docs/ER-diagram.md
└── postman/ChalkLine-ERP.postman_collection.json
```

## 1. Install the tools (once)
| Tool | Version | Check |
|---|---|---|
| JDK | 21 | `java -version` |
| Maven | 3.9+ (or let VS Code / IntelliJ run it) | `mvn -v` |
| Node.js | 20 or 22 | `node -v` |
| MySQL Server | 8.x | `mysql --version` |

## 2. Connect the database — step by step

**Step 1 – Start MySQL.** Windows: Services → *MySQL80* → Start (or just open MySQL Workbench). macOS: `brew services start mysql`. Linux: `sudo systemctl start mysql`.

**Step 2 – Open a SQL console** with your root password: either MySQL Workbench → click your local connection, or in a terminal: `mysql -u root -p`.

**Step 3 – Create the database and a dedicated user** (recommended instead of using root):
```sql
CREATE DATABASE school_erp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'erp_user'@'localhost' IDENTIFIED BY 'ChooseAStrongPassword!1';
GRANT ALL PRIVILEGES ON school_erp.* TO 'erp_user'@'localhost';
FLUSH PRIVILEGES;
```
(If you prefer root, skip the user and use `root` below. The app can even create the database itself because the URL has `createDatabaseIfNotExist=true`.)

**Step 4 – Create your `.env` file.** In the `backend` folder: copy `.env.example` to `.env` and edit:
```
DB_HOST=localhost
DB_PORT=3306
DB_NAME=school_erp
DB_USERNAME=erp_user
DB_PASSWORD=ChooseAStrongPassword!1
JWT_SECRET=<any random text, 32+ characters>
```
`.env` is in `.gitignore`, so your passwords never reach GitHub. Spring reads it automatically (`spring.config.import` in `application.yml`) **as long as you start the app from inside the `backend` folder.**

**Step 5 – Run the backend.**
```bash
cd backend
mvn spring-boot:run
```
First start: Hibernate creates all 22 tables automatically (`ddl-auto: update`) and `DataSeeder` inserts demo data. Look for `Started SchoolErpApplication` in the console.

**Step 6 – Verify in MySQL Workbench:** `USE school_erp; SHOW TABLES;` → you should see `users, roles, students, …`. Also open http://localhost:8080/swagger-ui.html.

**Common errors**
| Message | Fix |
|---|---|
| `Access denied for user` | wrong `DB_USERNAME` / `DB_PASSWORD` in `.env`, or `.env` is not in the folder you run from |
| `Communications link failure` | MySQL not running, or wrong port |
| `JWT_SECRET must be at least 32 characters` | make the secret longer |
| `Port 8080 already in use` | stop the other app or set `server.port` |

## 3. Run the frontend
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173. In development Vite forwards `/api/*` to `http://localhost:8080`, so there are no CORS or cookie problems.

### Demo logins (created on first run; password `Chalk@123`)
`superadmin` · `admin` · `teacher` · `student` · `parent` — on the login page (dev mode) click the chips to fill them in. **Change these before any real use** (set `SEED_PASSWORD` or `app.seed.enabled=false`).

## 4. Push to GitHub from VS Code
1. Open the **`chalkline-erp`** folder in VS Code (File → Open Folder).
2. Install Git if needed. Click the **Source Control** icon (left bar) → **Initialize Repository**.
3. Check that `.env` is **not** listed in the changes (it is ignored). Type a message such as `Initial commit` → **Commit** (✓).
4. Click **Publish Branch** → sign in to GitHub when asked → choose **Public** or **Private** → VS Code creates the repo and pushes.
5. Later changes: edit → Commit → **Sync Changes**.

Terminal alternative:
```bash
git init && git add . && git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/<you>/chalkline-erp.git
git push -u origin main
```

## 5. What each role can do (enforced in the backend)
| Role | Access |
|---|---|
| SUPER_ADMIN | everything, and is the only role that can create/deactivate ADMIN accounts |
| ADMIN | students, teachers, classes, attendance, fees, exams, timetable, announcements, users (not admins), reports |
| TEACHER | only sections they teach (class teacher or in timetable): students, attendance, marks, timetable |
| STUDENT | own profile, attendance, published results, timetable, fees, announcements |
| PARENT | same, for linked children only |

Role checks are `@PreAuthorize` on controllers; **ownership** checks (e.g. a parent opening someone else's child, a teacher opening another class) are in `AccessService`.

## 6. Security summary
BCrypt hashes · signed JWT access token (15 min, kept in JS memory only) · refresh token in an `HttpOnly`, `SameSite` cookie, stored hashed, **rotated** on every use and revoked on logout/password change · 5 wrong passwords lock a login for 15 minutes · same error for unknown user/wrong password · reset tokens are hashed, single-use, 30 minutes · strong-password validation · CORS limited to `CORS_ORIGINS` · generic 500 messages, no stack traces · CSV formula-injection guard.
**Production checklist:** HTTPS, `COOKIE_SECURE=true`, new `JWT_SECRET`, `ddl-auto: validate` + Flyway migrations, replace `MailService` (it only prints the reset link to the console in dev), disable the demo seed.

## 7. API
Interactive docs: http://localhost:8080/swagger-ui.html (Authorize → paste the access token). Postman: import `postman/ChalkLine-ERP.postman_collection.json`, run **Login** first.

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/login · refresh · logout · forgot-password · reset-password · change-password`, `GET /api/auth/me` |
| Users | `GET/POST /api/users`, `PATCH /api/users/{id}/status` |
| Students | `GET /api/students` (page, size, sort, q, classId, sectionId), `GET/PUT/DELETE /api/students/{id}`, `POST /api/students` |
| Teachers | `GET/POST /api/teachers`, `PUT/DELETE /api/teachers/{id}` |
| Academics | `/api/classes · sections · subjects · academic-years` (GET/POST/PUT) |
| Attendance | `GET/POST /api/attendance`, `GET /api/attendance/student/{id}`, `GET /api/attendance/class/{sectionId}?month=yyyy-MM` |
| Fees | `GET/POST /api/fees`, `/api/fees/categories`, `POST /api/fees/payments`, `GET /api/fees/student/{id}`, `GET /api/fees/payments/{id}/receipt` |
| Exams | `GET/POST /api/exams`, `POST /api/exams/{id}/publish`, `GET /api/exams/marks`, `POST /api/exams/results`, `GET /api/exams/results/student/{id}` |
| Other | `/api/timetable/section/{id}`, `/api/timetable/me`, `/api/announcements`, `/api/dashboard/{admin,teacher,student,parent}`, `/api/reports/{students,teachers,fees,attendance}` (CSV) |

## 8. Tests
```bash
cd backend  && mvn test      # JUnit 5 + Mockito + MockMvc on in-memory H2 (auth, validation, 401/403 checks)
cd frontend && npm test      # Vitest + Testing Library (login validation / error display)
```

## 9. Honest notes — what is simplified
- Services are concrete classes (no `service.impl` interfaces) to keep the code compact.
- Reports export **CSV** (opens in Excel); receipts and report cards use **Print → Save as PDF**.
- Student photo is a URL field (no file upload yet).
- Login lockout is in-memory (single server). Tables are generated by Hibernate rather than SQL migration files.
- The class-wise attendance endpoint takes a **section** id (the real roll-call group).
- This project was written without being able to download Maven/npm packages in the build environment, so it was syntax-checked but **not compiled or run there**. If `mvn` or `npm` reports an error on your machine, send me the exact message and I will fix it.
