# StudentData — Student Management Portal

StudentData is a web-based student management application built with **Java, Spring Boot, Thymeleaf, and MySQL**. It provides students with a centralized dashboard where they can manage their account information and organize their course enrollments.

The application supports student registration and login, profile management, and course enrollment operations, including adding, updating, and removing courses. Its course-management workflows distinguish between the course catalogue and a student's individual enrollments, allowing students to manage their schedules without modifying the underlying course records.

## Features

### 1. Student Registration and Login

- Register a student account with personal and academic information.
- Store student details in a MySQL database.
- Log in using a username and password.
- Maintain the logged-in student's identity using an HTTP session.
- Redirect unauthenticated users to the login page when they attempt to access the dashboard.
- Invalidate the session when the student logs out.

### 2. Student Dashboard

The dashboard acts as the central interface for the application.

It provides:

- A welcome section and dashboard navigation.
- A student profile displaying account information.
- Dedicated sections for adding, removing, and updating courses.
- An overview of currently enrolled courses.
- Course summaries organized by academic term.
- Success and error messages for user actions.

### 3. Profile Management

Students can view their registered information and edit selected profile details.

The profile section supports:

- Viewing student ID, name, username, email, and phone number.
- Switching between profile display and edit modes.
- Updating email and phone number.
- Saving changes to the database.
- Cancelling an edit without submitting the changes.

Profile editing uses a separate JavaScript file rather than embedding the interaction logic directly in the HTML template.

### 4. Add Courses

Students can search the available course catalogue and add course offerings to their pending enrollment list.

**Course search and autocomplete**

- Select an academic term and campus.
- Search using a course code or course name.
- Display matching suggestions as the student types.
- Require at least two characters before searching.
- Select a suggestion rather than submitting arbitrary course text.
- Retrieve suggestions asynchronously using the Fetch API.

**Pending additions**

- Add selected courses to a pending list.
- Prevent duplicate pending additions.
- Check whether the student is already enrolled in the selected course offering.
- Remove a course from the pending list before saving.
- Review pending additions on the dashboard.

**Saving additions**

Pending additions are not immediately written as enrollments. Students must explicitly select **Save additions** to confirm the operation.

Once confirmed, the application creates the corresponding enrollment records in the database.

### 5. Remove Courses

Students can remove existing course enrollments through a separate confirmation workflow.

- Select an academic term.
- Dynamically retrieve the student's saved courses for that term.
- Select a course to queue for removal.
- Review pending removals on the dashboard.
- Undo an individual pending removal.
- Review the courses that will remain after the pending removals.
- Confirm the removals to delete the selected enrollment records.

The application verifies that the selected enrollments belong to the logged-in student before deleting them.

**Important:** Removing a course deletes the student's enrollment record, not the underlying course catalogue entry. Other students' enrollments and the course offering itself remain unaffected.

### 6. Update Courses

Students can change the academic term or campus associated with an existing course enrollment.

The update workflow:

1. Select an academic term.
2. Retrieve the student's enrolled courses for that term.
3. Select the course to update.
4. Retrieve the available offerings of that same course code.
5. Display the available academic terms and campuses.
6. Select a valid term-and-campus combination.
7. Confirm the update.

The application checks that:

- The enrollment belongs to the logged-in student.
- The enrollment is not already pending removal.
- The selected offering exists in the course catalogue.
- The student is not already enrolled in the target offering.
- The requested change is different from the existing enrollment.

The update modifies the existing enrollment's course reference. It does not modify the underlying course catalogue record.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 26 | Primary programming language |
| Spring Boot 4.1.1-SNAPSHOT | Application framework |
| Spring MVC | HTTP request handling and controllers |
| Thymeleaf | Server-side HTML rendering |
| Spring Data JPA | Database persistence and repository operations |
| Hibernate | ORM and entity management |
| MySQL | Relational database |
| HTML5 | Page structure |
| CSS3 | Application styling |
| JavaScript | Dynamic interactions and asynchronous requests |
| Maven | Dependency management and build automation |
| JUnit 5 / Spring Boot Test | Automated testing |

## Application Architecture

StudentData follows a server-rendered Spring MVC architecture.

The browser requests pages and submits forms to Spring MVC controllers. Controllers retrieve or update information through Spring Data JPA repositories, which interact with the MySQL database. Thymeleaf renders the resulting data into HTML pages.

JavaScript supplements this architecture by handling interactive features such as autocomplete, dynamically populated course selections, and profile editing.

### Request and Data Flow

```text
             Student / Browser
                    |
                    v
             Spring MVC
                    |
          +---------+---------+
          |         |         |
          v         v         v
       Website  Enrollment  UpdateCourse
      Controller Controller Controller
          |         |         |
          +---------+---------+
                    |
                    v
             JPA Repositories
                    |
                    v
                Hibernate
                    |
                    v
                MySQL DB
```

### Backend Components

**Controllers**

| Controller | Responsibility |
|---|---|
| `WebsiteController` | Registration, login, dashboard, logout, and profile updates |
| `EnrollmentController` | Course searching, adding, saving, and removing enrollments |
| `UpdateCourseController` | Retrieving and updating existing course enrollments |

**Models / Entities**

| Entity | Responsibility |
|---|---|
| `Student` | Stores student account and profile information |
| `Courses` | Represents a course offering in the course catalogue |
| `Enrollment` | Connects a student to a course offering |

**Repositories**

| Repository | Responsibility |
|---|---|
| `student_repo` | Student persistence and username/password lookup |
| `course_repo` | Course catalogue queries and offering searches |
| `enrollment_repo` | Enrollment persistence and retrieval by student |

## Database Design

The application uses three principal entities.

### Student

Represents an individual student account.

Important fields:

- `username` — primary key.
- `student_id` — unique student identifier.
- `name` — student's name.
- `password` — account password.
- `email` — registered email address.
- `phone_number` — registered phone number.

### Courses

Represents an available course offering.

Important fields:

- `courseId` — primary key.
- `course_code` — course code.
- `course_name` — course name.
- `course_term` — academic term.
- `course_department` — department.
- `course_campus` — campus.

The course catalogue uses a composite uniqueness constraint on:

`course_code + course_term + course_campus`

This allows the same course code to have separate offerings across different terms and campuses while preventing duplicate entries for the same combination.

### Enrollment

Represents a student's enrollment in a particular course offering.

Important fields:

- `enrollmentId` — primary key.
- `student` — reference to the associated student.
- `course` — reference to the selected course offering.

The relationship is implemented using two `ManyToOne` associations:

- Multiple enrollment records can belong to one student.
- Multiple enrollment records can reference one course offering.

A uniqueness constraint on `student_username + course_id` prevents the same student from having duplicate enrollment records for the same offering.

This separation allows students to add, update, and remove their own enrollments without changing the shared course catalogue.

### Academic Terms and Campuses

The application represents academic terms and campuses using Java enums.

**Academic terms**

- Fall
- Winter
- Summer
- Year-long

**Campuses**

- St. George
- Mississauga
- Scarborough

These values are used throughout course searching, enrollment management, and course updates.

---

## Project Structure

The repository contains the Spring Boot application inside the `StudentData/` directory.

```text
StudentData/
│
├── README.md
│
└── StudentData/
    │
    ├── pom.xml
    ├── mvnw
    ├── mvnw.cmd
    │
    └── src/
        │
        ├── main/
        │   │
        │   ├── java/
        │   │   └── com/system/StudentData/
        │   │       │
        │   │       ├── StudentDataApplication.java
        │   │       │
        │   │       ├── controller/
        │   │       │   ├── WebsiteController.java
        │   │       │   ├── EnrollmentController.java
        │   │       │   └── UpdateCourseController.java
        │   │       │
        │   │       ├── model/
        │   │       │   ├── Student.java
        │   │       │   ├── Courses.java
        │   │       │   ├── Enrollment.java
        │   │       │   ├── campus.java
        │   │       │   └── course_term.java
        │   │       │
        │   │       └── repository/
        │   │           ├── student_repo.java
        │   │           ├── course_repo.java
        │   │           └── enrollment_repo.java
        │   │
        │   └── resources/
        │       │
        │       ├── application.properties
        │       │
        │       ├── templates/
        │       │   ├── login.html
        │       │   ├── register.html
        │       │   └── dashboard.html
        │       │
        │       └── static/
        │           │
        │           ├── css/
        │           │   ├── login_style.css
        │           │   ├── register_style.css
        │           │   └── dashboard_style.css
        │           │
        │           └── js/
        │               ├── add_course.js
        │               ├── remove_course.js
        │               ├── update_course.js
        │               └── profile_update.js
        │
        └── test/
            └── java/
                └── com/system/StudentData/
                    └── StudentDataApplicationTests.java
```

## Application Routes

The following table summarizes the main routes implemented by the application.

| HTTP Method | Route | Description |
|---|---|---|
| GET | `/login` | Display login page |
| POST | `/login` | Authenticate student credentials and establish a session |
| GET | `/register` | Display registration page |
| POST | `/register` | Register a new student |
| GET | `/dashboard` | Display the student dashboard |
| POST | `/logout` | Invalidate the current session |
| POST | `/update-profile` | Update email and phone number |
| GET | `/course-suggestions` | Retrieve matching course suggestions |
| POST | `/add-course` | Add a course to pending additions |
| POST | `/remove-course` | Remove a course from pending additions |
| POST | `/save-courses` | Confirm and save pending additions |
| GET | `/enrolled-course-options` | Retrieve enrolled courses for a selected term |
| POST | `/queue-course-removal` | Queue an enrollment for removal |
| POST | `/cancel-course-removal` | Undo a pending removal |
| POST | `/save-course-removals` | Confirm and delete pending enrollments |
| GET | `/update-course-options` | Retrieve courses available for updating |
| GET | `/find-course-for-update` | Retrieve details and available offerings |
| POST | `/update-course` | Update an existing enrollment |

Some routes return JSON for JavaScript-driven interactions, while others process form submissions and redirect back to the dashboard.

---

## Getting Started

### Prerequisites

Before running the application, install:

- Java Development Kit compatible with the configured Java version (26).
- MySQL Server.
- Git.
- An IDE such as IntelliJ IDEA (optional).

The project includes the Maven Wrapper, so a separate Maven installation is not required.

### 1. Clone the Repository

```bash
git clone https://github.com/poltanishq-hub/StudentData.git
```

Navigate into the application directory:

```bash
cd StudentData/StudentData
```

### 2. Create the MySQL Database

Open MySQL and execute:

```sql
CREATE DATABASE student_data;
```

The application is configured to connect to a local MySQL database named `student_data`.

**Course catalogue:** The application does not include an automatic course-catalogue import or seed-data script. Course offerings must exist in the `courses` table before students can search for and enroll in them.

### 3. Configure Database Credentials

The database connection is configured in:

```text
src/main/resources/application.properties
```

For local development, configure the connection using environment variables rather than committing database credentials to the repository.

For example, in Windows PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/student_data"
$env:SPRING_DATASOURCE_USERNAME="your_mysql_username"
$env:SPRING_DATASOURCE_PASSWORD="your_mysql_password"
```

Replace the example values with your local MySQL credentials.

### 4. Run the Application

From the `StudentData/` application directory, execute:

**Windows**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux**

```bash
./mvnw spring-boot:run
```

Maven will resolve the dependencies and start the Spring Boot application.

### 5. Open the Application

The configured server port is `9090`.

Open the following URLs in your browser:

| Page | URL |
|---|---|
| Login | http://localhost:9090/login |
| Registration | http://localhost:9090/register |
| Dashboard | http://localhost:9090/dashboard |

Register an account and log in to access the dashboard.

---

## Testing

The project includes a Spring Boot test class:

```text
src/test/java/com/system/StudentData/StudentDataApplicationTests.java
```

The current automated test checks whether the Spring application context loads successfully.

Run the tests using:

**Windows**

```powershell
.\mvnw.cmd test
```

**macOS / Linux**

```bash
./mvnw test
```

The existing test suite is limited to an application-context smoke test. The individual registration, login, profile, and course-management workflows do not yet have dedicated automated tests.

---

## Current Limitations and Future Improvements

StudentData implements its core student and course-management workflows, but there are areas that could be strengthened in future development.

- **Authentication security:** The current implementation uses manually managed HTTP sessions. Spring Security is not configured.
- **Password protection:** Passwords are currently stored and compared as plain text. A password-hashing mechanism such as BCrypt should be introduced before real-world deployment.
- **Database credentials:** Database credentials should be supplied through environment variables or a secret-management solution rather than committed application configuration. Any real credential already committed should be rotated.
- **Input validation:** Additional server-side validation and stronger error handling would improve data integrity.
- **Automated testing:** Dedicated unit, repository, controller, and integration tests should be added for the application's main workflows.
- **Application architecture:** Introducing a service layer would help separate business logic from HTTP request handling as the application grows.
- **Database migrations:** A migration tool such as Flyway or Liquibase could provide more controlled database schema management.

These are potential improvements rather than claims that the current application already implements them.

---

## Project Purpose

StudentData was developed as a practical student-management application to explore full-stack web development using the Java and Spring ecosystem.

The project brings together server-side application development, relational database design, ORM-based persistence, HTTP session management, and interactive frontend functionality.

Its main objective is to provide a structured way for students to manage their academic profile and course enrollments through a single web application.
