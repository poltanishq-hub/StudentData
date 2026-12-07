
# StudentData — Student Management System

StudentData is a Java web application intended to provide student registration, login, profile information, and course-management capabilities. The repository currently contains a Spring Boot MVC application, Thymeleaf pages, JPA entities and repositories, and configuration for a MySQL database.

This README documents the code visible in the repository at the review date. It distinguishes implemented backend behavior from interface elements and future product intentions. A dashboard button or form is **not** evidence that the corresponding backend workflow exists.

---

## 1. Project purpose

### 1.1 Product goal

The application is intended to give students a place to register and access a student dashboard. The dashboard UI also presents concepts for viewing a profile and managing courses across academic terms and campuses.

The visible product concepts are:

- Student registration.
- Student login.
- A student dashboard.
- A student profile area.
- Adding, removing, updating, and deleting courses.
- Course term and campus information.

### 1.2 Current implementation boundary

The current backend includes page routes for login, registration, and dashboard; a registration handler that persists a `Student`; and a login handler that looks up a student using submitted username and password values.

The dashboard is currently a server-rendered HTML page containing placeholder profile/course data and forms. In the inspected source, there are no controller handlers or service-layer workflows that process the dashboard's profile or course-management actions.

### 1.3 Status vocabulary

| Status | Meaning |
|---|---|
| **Implemented** | Corresponding application code is present in the inspected source. |
| **Partial** | Supporting code or UI exists, but the complete user workflow is not connected. |
| **Not implemented** | No implementation was found in the inspected source. |
| **Needs runtime verification** | Configuration or code exists, but successful behavior has not been tested in a running environment. |

Do not mark a feature as implemented merely because a page, form, button, entity, or repository exists.

---

## 2. Current implementation summary

| Capability | Status | Evidence / explanation |
|---|---|---|
| Spring Boot application startup | Implemented in source | `StudentDataApplication` invokes `SpringApplication.run`. |
| Display login page | Implemented in source | `GET /login` returns the `login` Thymeleaf view. |
| Submit login form | Partial | `POST /login` performs a repository lookup and returns an error view on failure. Successful login redirects, but no authenticated session or security context is established in the inspected code. |
| Display registration page | Implemented in source | `GET /register` returns the `register` view. |
| Register a student | Implemented in source | `POST /register` checks whether the username exists and saves a `Student`. Validation and secure password handling are not implemented. |
| Display dashboard | Implemented in source | `GET /dashboard` returns the `dashboard` view. |
| Authenticated dashboard access | Not implemented | The inspected controller does not check whether a student is logged in. |
| Logout | Not implemented | The dashboard's Logout link navigates to `/login`; it does not invalidate a session. |
| View/update student profile | Not implemented | Dashboard markup is present, but no corresponding controller/service workflow was found. |
| Add/remove/update/delete courses | Not implemented as workflows | Dashboard forms and a `Courses` entity/repository exist, but no controller/service handlers connect them. |
| MySQL persistence | Configured, needs runtime verification | MySQL URL and JPA configuration exist in `application.properties`. |
| Automated tests | Very limited | One Spring context-load smoke test is present. |

---

## 3. Technology stack

The following is based on `StudentData/pom.xml`, Java imports, and `StudentData/src/main/resources/application.properties`.

| Technology | Role | Why it is used in this project |
|---|---|---|
| Java 26 (configured) | Main programming language | Implements application startup, MVC controller, persistence entities, and repositories. |
| Spring Boot `4.1.1-SNAPSHOT` (configured) | Application framework | Provides application bootstrap and auto-configuration. The configured version is a snapshot build, not a stable release declaration. |
| Spring MVC (`spring-boot-starter-webmvc`) | Web/request layer | Maps HTTP requests to controller methods and supports server-rendered web flows. |
| Thymeleaf (`spring-boot-starter-thymeleaf`) | Server-side template engine | Renders login, registration, and dashboard HTML templates. |
| Spring Data JPA | Persistence repository abstraction | Supplies common CRUD operations through repository interfaces. |
| Jakarta Persistence (JPA) | Object-relational mapping contract | Entity annotations describe how Java objects map to relational tables. |
| Hibernate (JPA provider) | ORM implementation | The Spring Data JPA starter normally brings Hibernate as its provider; confirm the resolved dependency tree for the exact version. |
| MySQL Connector/J | JDBC driver | Allows the application to communicate with a MySQL database. |
| MySQL | Relational database | Configured as the persistence store using the `student_data` schema. |
| Maven | Build and dependency management | Declares dependencies, Java configuration, and the Spring Boot Maven plugin. |
| Maven Wrapper | Build-tool consistency | `mvnw` and `mvnw.cmd` allow developers to use the project's configured Maven distribution. |
| JUnit 5 / Spring Boot Test | Test foundation | Supports the existing context-load test and future unit/integration tests. |
| HTML and CSS | User interface | Thymeleaf templates provide page markup; static CSS files style the pages. |

### 3.1 Why this stack is appropriate for the current scope

A Spring Boot MVC application with Thymeleaf and a relational database is a reasonable starting point for a small server-rendered student-management application. The browser submits forms to the server, the server performs application work, and Thymeleaf renders HTML responses. A separate JavaScript frontend and REST API are not prerequisites for this architecture.

Spring Data JPA is useful for conventional entity persistence and basic CRUD operations. It does not remove the need to understand SQL, schema design, indexes, transaction boundaries, generated queries, or ORM behavior.

### 3.2 Technologies not currently evidenced

The inspected project does not currently establish the use of:

- Spring Security.
- A dedicated REST API architecture.
- A separate frontend framework such as React or Angular.
- Docker or Kubernetes.
- Redis, Kafka, or other messaging infrastructure.
- A service layer.
- A migration tool such as Flyway or Liquibase.
- Production monitoring or centralized logging.

These may be future options, but should not be documented as current dependencies or capabilities.

---

## 4. Repository layout

The inspected Git tree contains an IDE metadata directory at repository root and the Maven application nested under `StudentData/`.

```text
repository-root/
├── .idea/                                      # IDE project metadata
└── StudentData/
    ├── .gitattributes
    ├── .gitignore
    ├── .mvn/wrapper/
    │   └── maven-wrapper.properties
    ├── mvnw                                    # Maven Wrapper (Unix-like)
    ├── mvnw.cmd                                # Maven Wrapper (Windows)
    ├── pom.xml                                 # Dependencies and build configuration
    └── src/
        ├── main/
        │   ├── java/com/system/StudentData/
        │   │   ├── StudentDataApplication.java # Spring Boot entry point
        │   │   ├── Controller/
        │   │   │   └── WebsiteController.java  # Login, registration, dashboard routes
        │   │   ├── Model/
        │   │   │   ├── Student.java            # Main student entity
        │   │   │   ├── Courses.java             # Course entity
        │   │   │   ├── Student_Login_Details.java
        │   │   │   └── Student_Profile.java
        │   │   └── Repository/
        │   │       ├── student_repo.java
        │   │       ├── course_repo.java
        │   │       ├── student_login_details_repo.java
        │   │       └── student_profile_repo.java
        │   └── resources/
        │       ├── application.properties       # Server and database settings
        │       ├── static/
        │       │   ├── dashboard_style.css
        │       │   ├── login_style.css
        │       │   └── register_style.css
        │       └── templates/
        │           ├── dashboard.html
        │           ├── login.html
        │           └── register.html
        └── test/java/com/system/StudentData/
            └── StudentDataApplicationTests.java
```

**Important:** The actual Java package is `com.system.StudentData`. The directory names use capitalized segments (`Controller`, `Model`, `Repository`). Java package and class naming conventions generally favor lowercase package names and PascalCase class names; a consistent naming cleanup can be considered separately from functional changes.

---

## 5. Architecture and request flow

### 5.1 Current architectural shape

The inspected application is a small Spring MVC application with the following pieces:

- **Controller:** `WebsiteController` handles incoming page and form requests.
- **Model/entity:** JPA entity classes represent records to be persisted.
- **Repository:** Spring Data JPA interfaces expose persistence operations.
- **View:** Thymeleaf HTML templates render pages.
- **Database:** MySQL is configured as the relational persistence store.

A dedicated service layer is not present in the inspected source. Consequently, the controller currently coordinates request handling and persistence directly.

### 5.2 Registration request flow

```text
Browser
  |
  | POST /register
  | name, student_id, age, username, password
  v
WebsiteController.registerStudent(...)
  |
  | student_repo.existsById(username)
  |
  +---- username exists ----> Return "register" with error
  |
  +---- username available --> student_repo.save(student)
                                  |
                                  v
                              Spring Data JPA
                                  |
                                  v
                               Hibernate
                                  |
                                  v
                                MySQL
                                  |
                                  v
                           Redirect to /login
```

The registration handler constructs a `Student` object, checks whether the username (the entity ID) already exists, and saves it. The database's unique constraints may reject conflicting values even if an application-level check passed; the current handler does not show explicit handling for such a race or database exception.

### 5.3 Login request flow

```text
Browser
  |
  | POST /login
  | username, password
  v
WebsiteController.loginUser(...)
  |
  | student_repo.findByUsernameAndPassword(...)
  v
Spring Data JPA derived query
  |
  v
MySQL lookup
  |
  +---- no matching Student ----> Return "login" with error
  |
  +---- matching Student -------> Redirect to /dashboard
```

This is a database credential comparison, not a complete authentication system. The inspected code does not establish an authenticated principal, session, authorization rule, or protected dashboard.

### 5.4 Why a service layer should be considered

A service layer is not currently present. As registration, authentication, profile management, and course workflows grow, moving business rules into services would keep HTTP concerns in controllers and application rules outside the web layer.

A future structure could look like:

```text
Controller
   |
   v
Application Service
   |
   +------> Repository
   |
   +------> Domain / Entity rules
   |
   v
Database
```

Do not create empty service classes solely to make the package structure look enterprise-like. Introduce services when they own meaningful use cases, business rules, transaction boundaries, or orchestration.

---

## 6. Implemented routes and page behavior

Routes below are derived from `WebsiteController`.

| HTTP method | Path | Controller method | Current behavior |
|---|---|---|---|
| GET | `/login` | `login(Model)` | Returns the `login` view. |
| POST | `/login` | `loginUser(...)` | Looks up a student by username and password. Returns the login page with an error if no match; otherwise redirects to `/dashboard`. |
| GET | `/register` | `register(Model)` | Returns the `register` view. |
| POST | `/register` | `registerStudent(...)` | Creates and saves a student if the username does not already exist; otherwise returns the registration page with an error. |
| GET | `/dashboard` | `dashboard(Model)` | Returns the `dashboard` view. No student data is loaded by this method. |

No course-management or profile-update HTTP handlers were found in the inspected controller.

### 6.1 Login page

File: `src/main/resources/templates/login.html`

The page contains username and password inputs, submits a POST request to `/login`, displays a server-provided `error` model attribute, and links to `/register`.

The form uses `th:action` and Thymeleaf expression syntax. Its `th:object="${login}"` refers to a model attribute that the inspected GET handler does not add; because the form uses explicitly named request parameters rather than `th:field`, verify whether this unused binding is needed and remove or implement it consistently.

### 6.2 Registration page

File: `src/main/resources/templates/register.html`

The page collects:

- Name.
- Student ID.
- Age.
- Username.
- Password.

It submits to `/register` and displays an `error` model attribute when provided. HTML `required` attributes provide basic browser-side checks only; server-side validation is still required.

### 6.3 Dashboard page

File: `src/main/resources/templates/dashboard.html`

The dashboard currently contains:

- A profile section with placeholder student information.
- Add-course form and queued/current-course display placeholders.
- Remove-course form and placeholders.
- Update-course lookup and form.
- Delete-course form.
- A link labeled Logout.

The inspected HTML does not contain working backend form actions for these course operations. The Logout link navigates to `/login` but does not end an authenticated session because session-based authentication is not implemented in the inspected controller.

---

## 7. Data model

### 7.1 `Student`

Source: `src/main/java/com/system/StudentData/Model/Student.java`

`Student` is the entity currently used by the registration and login controller paths.

| Field | Mapping | Meaning in current code |
|---|---|---|
| `name` | `@Column(nullable = false)` | Student's name. |
| `student_id` | `@Column(nullable = false, unique = true)` | Unique student identifier. |
| `age` | `@Column(nullable = false)` | Student age. |
| `username` | `@Id` | Primary key for the entity. |
| `password` | `@Column(nullable = false, unique = true)` | Password value; uniqueness is configured at database level. |

The class provides a no-argument constructor, a parameterized constructor, and getters/setters.

**Important design concerns:**

1. Passwords must not be stored as plaintext. Store a strong adaptive password hash (for example, BCrypt through Spring Security's password encoder).
2. Passwords should not be unique. Two different users may legitimately choose the same password; a uniqueness constraint also leaks undesirable information and complicates account creation.
3. A username is the current primary key. This can work for a small project, but an immutable generated ID is often a more flexible long-term primary key if usernames can change.
4. Add server-side validation for required values, age bounds, field lengths, and accepted formats.
5. Consider whether `student_id` is truly globally unique within the product's domain and enforce the rule consistently.

### 7.2 `Courses`

Source: `src/main/java/com/system/StudentData/Model/Courses.java`

The `Courses` entity describes a course using:

| Field | Mapping | Meaning |
|---|---|---|
| `course_code` | `@Id`, non-null | Course code and primary key. |
| `course_name` | Non-null | Course name. |
| `course_term` | `@Enumerated(EnumType.STRING)`, non-null | Academic term. |
| `course_department` | Non-null | Department. |
| `course_campus` | `@Enumerated(EnumType.STRING)`, non-null, unique | Campus enum value. |

The `term` enum contains `FALL`, `WINTER`, `YEAR_LONG`, and `SUMMER`. The `campus` enum contains `ST_GEORGE`, `MISSISSAUGA`, and `SCARBOROUGH`.

**Important design concern:** `course_campus` is marked `unique = true`. This means only one row in the entire `Courses` table can have a given campus value. If the intention is to store many courses offered at each campus, this constraint is almost certainly incorrect and should be revisited before course data is added.

The `term` and `campus` enums are package-private top-level types in the same source file. Consider moving them into their own appropriately named files or making them nested/public types if they need to be referenced outside the package.

No student-to-course relationship or enrollment entity is present in the inspected model. A course catalogue and a student's course enrolments are different concepts; a future design should model that distinction explicitly.

### 7.3 `Student_Login_Details`

Source: `src/main/java/com/system/StudentData/Model/Student_Login_Details.java`

This entity contains `user_name` as its ID and a non-null, unique `password` field. Its repository exists, but the inspected controller's login flow uses the `Student` entity and `student_repo` instead.

This appears to overlap with authentication data in `Student`. The project should decide on one coherent account model rather than maintaining duplicate credential storage. Any future account/profile split should use explicit relationships and secure password hashing.

### 7.4 `Student_Profile`

Source: `src/main/java/com/system/StudentData/Model/Student_Profile.java`

This entity contains username, name, student ID, and age. Its fields overlap with the `Student` entity. A repository exists, but no use of this profile repository was found in the inspected controller.

The project should clarify whether profile information belongs directly on the account/student record or in a separate profile entity. Avoid keeping two sources of truth for the same attributes without a clear domain reason.

### 7.5 Repository interfaces

| Repository | Entity | ID type | Current role |
|---|---|---|---|
| `student_repo` | `Student` | `String` | Used for registration, existence check, and login lookup. |
| `course_repo` | `Courses` | `String` | Exposes inherited JPA CRUD operations; no controller workflow found. |
| `student_login_details_repo` | `Student_Login_Details` | `String` | Exposes inherited CRUD operations; no use found in inspected controller. |
| `student_profile_repo` | `Student_Profile` | `String` | Exposes inherited CRUD operations; no use found in inspected controller. |

Spring Data JPA generates implementations for these repository interfaces at runtime. The custom method `findByUsernameAndPassword` in `student_repo` follows Spring Data's derived-query naming convention.

---

## 8. Local development setup

### 8.1 Prerequisites

Install and verify:

- A JDK compatible with the Java version and Spring Boot version selected by the project.
- Git.
- MySQL Server.
- An IDE such as IntelliJ IDEA or another Java IDE.
- A terminal/command prompt.

The project config currently declares Java 26 and Spring Boot `4.1.1-SNAPSHOT`. Confirm that the chosen JDK and Maven dependency versions are actually available and compatible before troubleshooting application code.

### 8.2 Create the database

The configured JDBC URL points to a local MySQL schema named `student_data`.

Create the schema before starting the application:

```sql
CREATE DATABASE student_data;
```

Use a dedicated local database account rather than a privileged root account for normal development where practical.

### 8.3 Configure the database connection

The current `application.properties` contains a local MySQL URL and database credentials. Do not commit real credentials.

For local development, provide connection values through environment variables or an ignored local configuration file. For example, the properties can be expressed as:

```properties
server.port=9090

spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/student_data}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Set `DB_USERNAME` and `DB_PASSWORD` in the environment before launching the application. The example intentionally does not contain credentials.

The inspected file spells the SQL logging property as `spring.jpa.shoq-sql`; the Spring Boot property is `spring.jpa.show-sql`. Correct the spelling if SQL logging is desired.

### 8.4 Run the application

From the nested `StudentData/` directory:

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Alternatively, package and run:

```bash
./mvnw clean package
java -jar target/Student_Data_Management_System-0.0.1-SNAPSHOT.jar
```

The Maven artifact filename should be checked against the actual build output if the artifact coordinates change.

### 8.5 Open the application

With the configured port, open:

- `http://localhost:9090/login`
- `http://localhost:9090/register`

The dashboard route is `http://localhost:9090/dashboard`. In the current inspected implementation it is not protected by an authentication mechanism.

**Runtime status:** These are setup instructions inferred from the repository configuration. A successful build, database connection, and browser test were not performed as part of this source inspection.

---

## 9. Configuration and secret management

### 9.1 Current configuration

File: `src/main/resources/application.properties`

The inspected configuration sets:

- Server port: `9090`.
- MySQL JDBC URL: local MySQL instance, schema `student_data`.
- JPA schema behavior: `ddl-auto=update`.
- A misspelled SQL logging property.

### 9.2 Credentials

A database password appears directly in the inspected repository configuration. Treat any credential committed to Git as exposed:

1. Rotate the database password immediately if it is real or has ever been used.
2. Remove credentials from tracked application configuration.
3. Read credentials from environment variables or a secret manager.
4. Review Git history; deleting a secret from the latest commit does not remove it from earlier commits.
5. Use a least-privilege database user for the application.

Do not copy real passwords, tokens, or connection secrets into this README, issue reports, screenshots, or commit messages.

### 9.3 Schema management

`spring.jpa.hibernate.ddl-auto=update` asks Hibernate to update the schema based on entity mappings. This can be convenient during early local development, but it is not a robust production schema migration strategy.

For a production-oriented workflow, evaluate Flyway or Liquibase and review explicit, versioned SQL migrations. Avoid automatically applying destructive schema changes to important data.

---

## 10. Testing

### 10.1 Existing test

File: `src/test/java/com/system/StudentData/StudentDataApplicationTests.java`

The repository currently contains one test:

- `contextLoads()` annotated with `@SpringBootTest`.

This is a basic application-context smoke test. It does not verify registration, login, database persistence, validation, security, course management, or browser behavior.

### 10.2 Recommended test coverage

As features are implemented, add tests at the appropriate level:

| Test type | What it should verify | Candidate examples |
|---|---|---|
| Unit tests | Business rules without starting the full application | Registration validation, course-term rules, service behavior. |
| MVC/controller tests | HTTP mapping, request validation, response/view selection | GET login, invalid registration submission, login failure response. |
| Repository tests | JPA mappings and query behavior | Username lookup, uniqueness constraints, entity persistence. |
| Integration tests | Multiple components working together | Registration request persists a student; database constraint failures are handled. |
| Security tests | Authentication and authorization behavior | Password hashing, unauthenticated dashboard access denied, logout invalidates session. |
| End-to-end tests | Complete user journeys through the UI | Register, log in, view dashboard, log out. |

Prefer deterministic tests with isolated test data. Test against a disposable database or a containerized test database when integration behavior matters.

---

## 11. Known gaps and engineering risks

This section records issues visible in the inspected source. It is not a claim that every issue has been reproduced at runtime.

### 11.1 Critical: plaintext password handling

The `Student` entity stores a `password` string and the login query compares the submitted password directly. No password encoder or hashing flow is visible.

**Why this matters:** If the database is exposed, plaintext passwords are immediately usable. Password reuse can also expose users' accounts on other services.

**Recommended direction:** Introduce Spring Security's `PasswordEncoder` (for example BCrypt), store only password hashes, and use a username-based lookup followed by `passwordEncoder.matches(rawPassword, storedHash)`. Plan a safe migration for any existing records; do not simply reinterpret existing plaintext values as hashes.

### 11.2 Critical: no real authentication or authorization

A successful login redirects to `/dashboard`, but the inspected controller does not establish a session or authenticated principal. The dashboard GET route does not verify identity.

**Why this matters:** A redirect is navigation, not authentication. Anyone who can reach the route may be able to view the dashboard page.

**Recommended direction:** Add Spring Security, define an authentication flow, protect dashboard and future student-specific routes, and implement real logout/session invalidation. Use authorization checks on every operation that reads or changes a student's data.

### 11.3 High: database secret in source configuration

The inspected properties file includes a database password directly.

**Recommended direction:** Rotate the credential if real, remove it from source, use environment-based configuration or a secret manager, and review Git history.

### 11.4 High: controller mixes web and application responsibilities

`WebsiteController` directly calls repositories and constructs the `Student` entity. A service layer is absent.

**Why this matters:** As business rules grow, controller methods become harder to test and reuse, and transaction boundaries and domain rules become less explicit.

**Recommended direction:** Introduce focused services for meaningful use cases such as registration and authentication. Keep controllers responsible for HTTP input/output and view selection.

### 11.5 High: duplicated student/account data models

`Student`, `Student_Profile`, and `Student_Login_Details` overlap in their fields. Only `Student` is used by the inspected controller flow.

**Why this matters:** Duplicate sources of truth can drift out of sync and make updates ambiguous.

**Recommended direction:** Decide on a canonical student/account model. Split account credentials from profile data only if the domain requires it, and then define explicit entity relationships and ownership.

### 11.6 High: course-management UI is not connected to backend workflows

The dashboard contains course forms and displays, and the repository has a `Courses` entity/repository. No course controller or service operations were found.

**Recommended direction:** Define the course catalogue and student enrolment use cases first. Model the relationship between students and courses (often an enrollment entity or join table), then implement validated service methods and HTTP handlers.

### 11.7 High: questionable unique constraint on campus

`Courses.course_campus` is marked unique. This prevents multiple course rows from sharing the same campus.

**Recommended direction:** Confirm the intended domain rule. If many courses can be offered at one campus, remove the unique constraint through a reviewed schema migration.

### 11.8 Medium: registration validation is mostly browser-side

The registration handler accepts request parameters and constructs an entity without visible Bean Validation annotations or explicit server-side validation.

**Recommended direction:** Use a request DTO with validation constraints, validate on the server, normalize inputs where appropriate, and return clear field-level errors. Browser `required` attributes are useful UX, not a security or integrity boundary.

### 11.9 Medium: registration duplicate check can race

The code checks `existsById(username)` before saving. Two concurrent requests could both pass the check before either insert completes.

**Recommended direction:** Keep a database uniqueness constraint as the final integrity guarantee and handle the resulting persistence exception cleanly. The pre-check may remain as a user-friendly early check, but it cannot guarantee uniqueness by itself.

### 11.10 Medium: unused injected repositories and helper method

The controller injects profile, login-details, and course repositories that are not used in the shown request handlers. It also contains a `findByUsernameAndPassword` helper that is not used by the POST login method.

**Recommended direction:** Remove unused dependencies/helpers or implement their intended use through a service. Avoid keeping multiple competing authentication paths.

### 11.11 Medium: JPA schema auto-update and no migration history

`ddl-auto=update` is configured and no migration tool or migration scripts were present in the inspected tree.

**Recommended direction:** Use migrations for controlled schema evolution before the application contains important or shared data.

### 11.12 Medium: test coverage is insufficient for feature confidence

Only the application context-load test was found.

**Recommended direction:** Add tests alongside each use case, especially registration, credential handling, authorization, persistence constraints, and course enrollment.

### 11.13 Build reproducibility and version stability

The Maven parent is configured as `4.1.1-SNAPSHOT`, and Java is configured as version `26`.

**Recommended direction:** Select a stable Spring Boot release compatible with the project's JDK and dependencies. Keep the Maven Wrapper committed and use the same supported JDK in local development and CI.

### 11.14 Naming and package conventions

Class names such as `student_repo`, `course_repo`, `Student_Login_Details`, and package segments such as `Controller` and `Repository` do not follow common Java naming conventions.

**Recommended direction:** Consider a deliberate refactor toward names such as `StudentRepository`, `CourseRepository`, `StudentLoginDetails`, and lowercase package names. Perform this separately with compilation and test verification to avoid mixing broad renames with functional changes.

---

## 12. How to keep this documentation current

This README is documentation-as-code: it is stored in Git with the application and should evolve in the same pull requests as the implementation.

### 12.1 Required update rule

Whenever a change affects product behavior, architecture, dependencies, configuration, data model, API routes, security, setup, or testing, update the relevant README section in the same pull request.

Examples:

| Code change | Documentation to update |
|---|---|
| Add or rename a controller route | Routes and page behavior |
| Add a service or change application flow | Architecture and request flow |
| Add/change an entity field or relationship | Data model |
| Add/remove a Maven dependency | Technology stack |
| Change database configuration | Local setup and configuration |
| Add login/session/security behavior | Implemented functionality and security risks |
| Implement course operations | Current implementation summary, routes, data model, and testing |
| Add automated tests | Testing |
| Change how developers run the app | Local development setup |

### 12.2 Pull request documentation checklist

Copy this checklist into pull requests when useful:

- [ ] Does this change alter a user-visible feature or workflow?
- [ ] Does the current implementation summary remain accurate?
- [ ] Have routes, request parameters, and responses been updated?
- [ ] Have architecture and data-model descriptions been updated?
- [ ] Have new dependencies and configuration requirements been documented?
- [ ] Are setup instructions still correct?
- [ ] Are security implications and limitations documented?
- [ ] Are tests and verification steps documented?
- [ ] Have obsolete statements and examples been removed?

### 12.3 Keep claims verifiable

Prefer concrete statements tied to source paths, route names, entity fields, or test names. Avoid unsupported statements such as "fully secure", "production ready", "scalable", or "complete".

When a behavior has not been executed and tested, say that it is inferred from source or needs runtime verification.

### 12.4 Review cadence

- Update documentation in the same pull request as a relevant code change.
- Review the README when changing the architecture or technology stack.
- Perform a broader documentation accuracy review before a release.
- Update the `Last reviewed` date when a meaningful review is completed; do not change it merely because unrelated code changed.

---

## 13. Further documentation

As the application grows, keep the root README as the entry point and split detailed material into focused documents rather than allowing one file to become an unmaintainable manual.

A sensible future documentation structure is:

```text
StudentData/
├── README.md
└── docs/
    ├── architecture/
    │   ├── system-overview.md
    │   ├── data-model.md
    │   └── authentication-and-authorization.md
    ├── api/
    │   └── endpoints.md
    ├── development/
    │   ├── local-setup.md
    │   └── testing.md
    └── decisions/
        ├── 0001-server-rendered-mvc.md
        └── 0002-relational-database.md
```

Do not create empty documents just to populate folders. Add each document when there is enough stable information to justify it.

### 13.1 Architecture Decision Records (ADRs)

For significant choices, use short Architecture Decision Records. An ADR should capture:

1. **Context:** What problem or constraint led to the decision?
2. **Decision:** What did the team choose?
3. **Alternatives considered:** What other options were evaluated?
4. **Consequences:** What trade-offs, limitations, and future costs follow?
5. **Status:** Proposed, accepted, superseded, or deprecated.

ADRs are useful for decisions such as choosing server-rendered Thymeleaf over a separate SPA, choosing JPA over JDBC for a particular use case, or introducing Spring Security.

Do not write an ADR for every small code change.

---

## 14. Source files reviewed

The current-state descriptions in this README were based on inspection of the following repository files:

- `StudentData/pom.xml`
- `StudentData/src/main/java/com/system/StudentData/StudentDataApplication.java`
- `StudentData/src/main/java/com/system/StudentData/Controller/WebsiteController.java`
- `StudentData/src/main/java/com/system/StudentData/Model/Student.java`
- `StudentData/src/main/java/com/system/StudentData/Model/Courses.java`
- `StudentData/src/main/java/com/system/StudentData/Model/Student_Login_Details.java`
- `StudentData/src/main/java/com/system/StudentData/Model/Student_Profile.java`
- `StudentData/src/main/java/com/system/StudentData/Repository/student_repo.java`
- `StudentData/src/main/java/com/system/StudentData/Repository/course_repo.java`
- `StudentData/src/main/java/com/system/StudentData/Repository/student_login_details_repo.java`
- `StudentData/src/main/java/com/system/StudentData/Repository/student_profile_repo.java`
- `StudentData/src/main/resources/application.properties`
- `StudentData/src/main/resources/templates/login.html`
- `StudentData/src/main/resources/templates/register.html`
- `StudentData/src/main/resources/templates/dashboard.html`
- `StudentData/src/test/java/com/system/StudentData/StudentDataApplicationTests.java`

The static CSS files and IDE metadata were identified in the repository tree but were not deeply reviewed for behavioral or architectural claims.

---

## 15. Documentation ownership principle

The README is a maintained description of the **current repository**, not a wish list or a promise about future functionality.

When implementation changes, update the documentation. When documentation and code disagree, verify the code and correct the documentation (or fix the code if the documentation captures the intended requirement). Keep security-sensitive values out of documentation and source control.

**The goal is that a new developer can clone the repository, understand what exists, know what does not exist, configure the project safely, run it, test it, and make the next change without relying on undocumented assumptions.**
