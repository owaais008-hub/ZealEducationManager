# Zeal Education Manager

A full-stack Education Management System built with **Jakarta EE (Tomcat 10)**,
JSP, Servlets, JDBC, and MySQL, following the MVC architecture. Built with
Maven as a standard `war` project.

## Technology Stack

- Java 17
- Maven (war packaging)
- Jakarta Servlet API 6.0 / JSP / JSTL 3.0 (Tomcat 10.1+)
- JDBC with Apache Commons DBCP2 connection pooling
- MySQL 8
- BCrypt (jBCrypt) password hashing
- Bootstrap 5 (via CDN)

## Modules

| # | Module | Status |
|---|--------|--------|
| 1 | Login / Authentication | Complete |
| 2 | Candidate Management | Complete |
| 3 | Faculty Management | Complete |
| 4 | Course Management | Complete |
| 5 | Batch Management | Complete |
| 6 | Exam Management | Complete |
| 7 | Enquiry Management | Complete |
| 8 | Reports | Complete (read-only aggregates) |

Every CRUD module supports: create, update, delete, search, pagination, and
server-side validation, and is protected by session-based authentication.

---

## 1. Prerequisites

- **JDK 17** or higher
- **Apache Maven 3.8+**
- **Apache Tomcat 10.1.x** (Jakarta EE 10 / Servlet 6.0 - Tomcat 10.0.x uses
  Servlet 5.0 and is **not** compatible with this project's dependency
  versions without adjustment)
- **MySQL 8.x**

## 2. Database Setup

1. Start MySQL.
2. Run the schema script:
   ```
   mysql -u root -p < database/schema.sql
   ```
   This creates the `zeal_education_manager` database, all 8 tables with
   foreign keys and indexes, and seed data (3 courses, 2 faculty, and one
   admin login).
3. Update `src/main/resources/db.properties` if your MySQL credentials
   differ from the defaults (`root` / `root`).

## 3. Build

```
mvn clean package
```

This produces `target/zeal-education-manager.war`.

> **Note:** this project was developed and reviewed in an environment
> without Maven/a JDK compiler installed, so the build could not be
> executed end-to-end here. The steps below cover what was manually
> verified in place of an actual `mvn clean package` run - see
> "What Was Verified" below.

## 4. Deploy

Copy the WAR file into Tomcat's `webapps/` folder:

```
cp target/zeal-education-manager.war $TOMCAT_HOME/webapps/
```

Start Tomcat, then open:

```
http://localhost:8080/zeal-education-manager/
```

Default login:
- **Username:** `admin`
- **Password:** `Admin@123`

## 5. IDE Import (Eclipse / IntelliJ)

Import as an existing Maven project. Both IDEs will read `pom.xml` and set
up the source folders (`src/main/java`, `src/main/resources`,
`src/main/webapp`) automatically. Set the project's target runtime to
Tomcat 10.1.

---

## 6. What Was Verified (Static Review)

Since this environment has no Maven or JDK compiler installed and no
network access to install them, a full `mvn clean package` could not be
executed. Instead, the following was verified manually across every file:

- **No stray `javax.*` imports** - everything uses `jakarta.*`, correct for Tomcat 10.
- **Every internal (`com.zeal.edumanager.*`) import resolves** to a class that actually exists in the source tree.
- **No duplicate `@WebServlet` URL mappings** - all 12 servlets have unique paths.
- **Every `jsp:include` path** (`header.jsp`, `sidebar.jsp`, `footer.jsp`) resolves to a real file.
- **Every servlet's `RequestDispatcher.forward()` target** resolves to a real JSP under `WEB-INF/views/`.
- **Every JSTL taglib URI** is the Jakarta EE form (`jakarta.tags.core`, `jakarta.tags.fmt`), not the legacy `java.sun.com` URIs (which don't work on Tomcat 10).
- **Every EL property access in every JSP** (e.g. `${candidate.fullName}`) matches an actual getter on the corresponding model class - checked module by module.
- **Every DAO's SQL column name** matches a real column in `database/schema.sql`, checked table by table.
- **Foreign key `ON DELETE` behavior** was reviewed against what each module's delete action does (see Known Limitations below).
- **`pom.xml` dependencies** cover every third-party import actually used in the code (`jakarta.servlet.*`, `org.mindrot.jbcrypt`, `org.apache.commons.dbcp2`).

This is not a substitute for actually compiling and running the project,
but it catches the class of errors (typos, missing files, mismatched
names, wrong namespaces) that a build would normally catch. **Before
your first real deployment, run `mvn clean package` yourself** and fix
anything environment-specific (e.g. local MySQL driver quirks) that a
static review can't see.

### Known Limitations

- **Course and Faculty deletion**: `courses` and `faculty` are referenced
  by `batches` with `ON DELETE RESTRICT`. If you try to delete a course
  or faculty member that still has batches, MySQL will reject the delete
  and the app will show a generic error page (500) rather than a friendly
  "this course has active batches" message. This is intentional data
  protection, but the UX could be improved with an explicit try/catch in
  `CourseServlet`/`FacultyServlet` around the delete action - a good next
  enhancement.
- **`exam_results`** (marks per candidate per exam) has a table in the
  schema and is summarized in Reports, but has no dedicated CRUD module -
  it wasn't in the original module list. Recording marks would be a
  natural Module 9 if needed later.

---

## 7. Complete Project Folder Structure

```
zeal-education-manager/
├── pom.xml
├── README.md
├── database/
│   └── schema.sql
├── src/
│   └── main/
│       ├── java/com/zeal/edumanager/
│       │   ├── model/
│       │   │   ├── User.java
│       │   │   ├── Candidate.java
│       │   │   ├── Faculty.java
│       │   │   ├── Course.java
│       │   │   ├── Batch.java
│       │   │   ├── Exam.java
│       │   │   └── Enquiry.java
│       │   ├── dao/
│       │   │   ├── UserDAO.java
│       │   │   ├── CandidateDAO.java
│       │   │   ├── FacultyDAO.java
│       │   │   ├── CourseDAO.java
│       │   │   ├── BatchDAO.java
│       │   │   ├── ExamDAO.java
│       │   │   ├── EnquiryDAO.java
│       │   │   └── ReportDAO.java
│       │   ├── controller/
│       │   │   ├── LoginServlet.java
│       │   │   ├── LogoutServlet.java
│       │   │   ├── RootRedirectServlet.java
│       │   │   ├── DashboardServlet.java
│       │   │   ├── CandidateServlet.java
│       │   │   ├── FacultyServlet.java
│       │   │   ├── CourseServlet.java
│       │   │   ├── BatchServlet.java
│       │   │   ├── ExamServlet.java
│       │   │   ├── EnquiryServlet.java
│       │   │   └── ReportServlet.java
│       │   ├── filter/
│       │   │   └── AuthenticationFilter.java
│       │   └── util/
│       │       ├── DBConnection.java
│       │       ├── PasswordUtil.java
│       │       ├── ValidationUtil.java
│       │       └── PaginationUtil.java
│       ├── resources/
│       │   └── db.properties
│       └── webapp/
│           ├── WEB-INF/
│           │   ├── web.xml
│           │   └── views/
│           │       ├── common/
│           │       │   ├── header.jsp
│           │       │   ├── sidebar.jsp
│           │       │   ├── footer.jsp
│           │       │   ├── error-404.jsp
│           │       │   └── error-500.jsp
│           │       ├── login/
│           │       │   └── login.jsp
│           │       ├── dashboard.jsp
│           │       ├── candidates/
│           │       │   ├── candidate-list.jsp
│           │       │   └── candidate-form.jsp
│           │       ├── faculty/
│           │       │   ├── faculty-list.jsp
│           │       │   └── faculty-form.jsp
│           │       ├── courses/
│           │       │   ├── course-list.jsp
│           │       │   └── course-form.jsp
│           │       ├── batches/
│           │       │   ├── batch-list.jsp
│           │       │   └── batch-form.jsp
│           │       ├── exams/
│           │       │   ├── exam-list.jsp
│           │       │   └── exam-form.jsp
│           │       ├── enquiries/
│           │       │   ├── enquiry-list.jsp
│           │       │   └── enquiry-form.jsp
│           │       └── reports/
│           │           └── reports.jsp
│           └── assets/
│               ├── css/style.css
│               └── js/app.js
```

## 8. Database Schema Overview

8 tables: `users`, `courses`, `faculty`, `batches`, `candidates`, `exams`,
`exam_results`, `enquiries` - full DDL, foreign keys, indexes, and seed
data (including a BCrypt-hashed default admin password) are in
`database/schema.sql`.
