# Hospital Management System (HMS)

A server-rendered web application for managing the day-to-day workflow of a hospital: patient and doctor records, appointment booking, treatments and prescriptions, and billing and payments. It has three role-based portals (Admin, Doctor, Patient) built with Spring Boot, Thymeleaf and MySQL.

**Repository:** https://github.com/Fahad-Faisal/HospitalManagementSystem
**Live app:** http://56.10.111.1:8081 (hosted on AWS EC2, database on AWS RDS MySQL)
**Project root:** `HMS/` (Maven project)

---

## 1. Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.0.6 (`spring-boot-starter-webmvc`) |
| Persistence | Spring Data JPA / Hibernate (`ddl-auto=update`) |
| Database | MySQL (`mysql-connector-j`) |
| View layer | Thymeleaf templates (server-side rendering) |
| UI | Bootstrap 5.1.3 and Font Awesome 6.0 via CDN, plus custom CSS |
| Boilerplate reduction | Lombok (`@Getter`, `@Setter`) |
| Dev tooling | Spring Boot DevTools, Maven Wrapper (`mvnw`) |
| Testing | Spring Boot test starters (`HmsApplicationTests`) |

---

## 2. Architecture

A classic layered MVC design:

```
Browser (Thymeleaf HTML)
        │
        ▼
 Controllers   ── handle HTTP requests, check the session, prepare the Model
        │
        ▼
   Services    ── business rules (availability checks, reports, billing logic)
        │
        ▼
 Repositories  ── Spring Data JPA interfaces
        │
        ▼
 MySQL (hospital_db)
```

### Package layout

```
HMS/src/main/java/com/hms/
├── HmsApplication.java        # Spring Boot entry point
├── controller/                # Admin, Doctor, Patient, Appointment, Treatment controllers
├── service/                   # Admin, Doctor, Patient, Appointment, Treatment services
├── repository/                # One JPA repository per entity (10 total)
└── model/                     # JPA entities (10 total)

HMS/src/main/resources/
├── application.properties     # DB and JPA configuration
└── templates/
    ├── index.html, login.html
    ├── admin/                 # 13 pages
    ├── doctor/                # 14 pages
    ├── patient/               # 11 pages
    └── fragments/             # header, footer, and one sidebar per role
```

---

## 3. User Roles and Features

### Admin
- Dashboard with system-wide analytics.
- Full CRUD for **patients** and **doctors**.
- View, update and delete **appointments** and **treatments**.
- **Billing:** create bills (consultation, medicine, lab and other charges, tax, discount), edit them, and record payments.
- Add and delete prescriptions on a treatment.
- **Analytics and reports:** revenue, appointments, patients, and doctor performance. Monthly analytics and patient demographics, such as gender split, are also computed.

### Doctor
- Dashboard, profile editing, and password change.
- View appointments, filter them, see today's and upcoming ones, and edit, cancel or complete them.
- **Manage availability:** add or remove weekly time slots, with a weekly view.
- **Treatments:** create from scratch or directly from an appointment, then view, edit and filter them.
- **Prescriptions:** generate, save and edit prescriptions for a treatment.

### Patient
- Dashboard, profile editing, and password change.
- **Book appointments** by choosing a doctor, date and an available time slot (slots are loaded dynamically).
- Cancel or reschedule appointments, and see today's and upcoming ones.
- View **medical history** and treatment details, including prescriptions.
- View **bills**, pay them, and open a receipt.

---

## 4. Data Model

Ten JPA entities, all with auto-generated `Long` primary keys:

| Entity | Purpose | Key fields |
|---|---|---|
| `Admin` | Administrator account | `username` (unique), `password`, `name`, `email` |
| `Patient` | Patient record | `patientId` (unique login ID), `name`, `email`, `phone`, `address`, `dateOfBirth`, `gender`, `bloodGroup`, `password` |
| `Doctor` | Doctor record | `doctorId` (unique login ID), `name`, `email`, `phone`, `specialization`, `qualification`, `experience`, `password` |
| `DoctorAvailability` | Doctor's working slots | `startTime`, `endTime`, `dayOfWeek`, `duration`, `isAvailable` |
| `Appointment` | Patient–doctor booking | `appointmentDateTime`, `reason`, `status` (SCHEDULED, COMPLETED, CANCELLED, RESCHEDULED) |
| `Treatment` | Outcome of an appointment | `diagnosis`, `symptoms`, `treatmentPlan`, `treatmentDate`, `notes` |
| `Prescription` | Medicine prescribed in a treatment | `medicineName`, `dosage`, `frequency`, `duration` (days), `instructions`, `prescriptionNumber`, `status` (ACTIVE, EXPIRED, CANCELLED), `refillCount` |
| `PatientHistory` | Medical history entries | `diagnosis`, `treatment`, `notes`, `recordDate` |
| `Billing` | Invoice | `billNumber` (unique), `consultationFee`, `medicineFee`, `labFee`, `otherCharges`, `totalAmount`, `tax`, `discount`, `netAmount`, `status` (PENDING, PAID, PARTIALLY_PAID) |
| `Payment` | Payment against a bill | `amount`, `paymentMethod` (CASH, CARD, ONLINE), `transactionId`, `paymentDate`, `status` (SUCCESS, FAILED, PENDING) |

### Relationships

```
Patient 1──* Appointment *──1 Doctor
Appointment 1──1 Treatment
Treatment 1──* Prescription   (each Prescription also links to its Patient and Doctor)
Patient 1──* Billing 1──1 Payment
Patient 1──* PatientHistory
Doctor  1──* DoctorAvailability
```

---

## 5. Main Routes

Routes are grouped by controller. Most are server-rendered pages that return Thymeleaf views, and a few return JSON.

| Controller | Base path | Examples |
|---|---|---|
| `AdminController` | `/admin` | `/dashboard`, `/patients`, `/patients/add`, `/doctors/edit/{id}`, `/appointments`, `/bills/add`, `/bill/pay/{id}`, `/treatments`, `/analytics`, `/reports`, `/report/revenue` |
| `DoctorController` | `/doctor` | `/dashboard`, `/profile`, `/appointments`, `/appointment/complete/{id}`, `/add-treatment`, `/prescription/generate/{treatmentId}`, `/availability`, `/availability/weekly` |
| `PatientController` | `/patient` | `/dashboard`, `/book-appointment`, `/available-slots`, `/reschedule-appointment/{id}`, `/bills`, `/pay-bill/{id}`, `/medical-history` |
| `AppointmentController` | `/appointment` | `/book`, `/cancel/{id}`, `/reschedule/{id}`, `/available-slots/{doctorId}`, `/today`, `/upcoming` |
| `TreatmentController` | `/treatment` | `/add/{appointmentId}`, `/view/{id}`, `/edit/{id}`, `/prescription/add/{treatmentId}`, `/statistics` |

### Notable business logic (service layer)
- **Appointment booking** checks that the slot isn't already taken (cancelled appointments don't count) before saving.
- **Available time slots** are computed from the doctor's availability and existing bookings.
- **Doctor and patient login** look up the user by `doctorId` or `patientId` plus password.
- **Admin analytics** cover revenue by payment method, appointment completion and cancellation counts, doctor performance, patient demographics, and a system health check.

---

## 6. Authentication and Sessions

Authentication is session-based, using `HttpSession`. After login, the session stores a `userType` attribute (`admin`, `doctor` or `patient`) and the user's record. Controllers check this attribute and redirect to `/login` if it is missing.

The login form (`login.html`) posts `username`, `password` and a `type` field (patient, doctor or admin) to `/login`. Patients log in with their Patient ID (e.g. `PAT001`) and doctors with their Doctor ID.

> **Note:** In the cloned repository I could not find a controller method mapped to `/login`, `/logout` or `/`. The templates link to those routes, so a login and landing controller may be missing from the repo or not yet committed. Check this before running.

---

## 7. Getting Started

### Prerequisites
- JDK 25 (the `pom.xml` sets `java.version` to 25)
- MySQL 8+ running locally
- Maven, or use the included wrapper (`mvnw`)

### Setup

1. **Clone the repo**
   ```bash
   git clone https://github.com/Fahad-Faisal/HospitalManagementSystem.git
   cd HospitalManagementSystem/HMS
   ```

2. **Create the database**
   ```sql
   CREATE DATABASE hospital_db;
   ```

3. **Configure credentials** in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/hospital_db
   spring.datasource.username=<your-mysql-user>
   spring.datasource.password=<your-mysql-password>
   spring.jpa.hibernate.ddl-auto=update
   ```
   Hibernate creates and updates the tables automatically on startup.

4. **Run the application**
   ```bash
   ./mvnw spring-boot:run        # Linux/macOS
   mvnw.cmd spring-boot:run      # Windows
   ```

5. Open **http://localhost:8080** in your browser.

6. **Seed initial data.** There is no sign-up flow in the repo, so you need at least one admin row (and then doctors and patients, which the admin can add through the UI). The commit history mentions SQL files for the billing and treatment modules, but they are not present in the working tree.

---

## 8. Deployment

The application is deployed on AWS:

| Component | Service |
|---|---|
| Application server | **AWS EC2** |
| Database | **MySQL on AWS RDS** |

**Live app:** http://56.10.111.1:8081

### Access credentials

| Role | Username | Password |
|---|---|---|
| Super Admin | `admin` | `admin` |

Select the **Admin** option on the login page, then sign in with the credentials above. From the admin portal you can create doctors and patients, who then log in with their own Doctor ID or Patient ID.

> **Security warning:** These are default credentials on a publicly reachable server. If this document is published (for example in a public GitHub README), anyone can sign in as super admin. Change the password after first login, or remove the credentials from this file and share them privately.

### Deployment notes
- The EC2 instance runs the Spring Boot application on port **8081**. The default local port is 8080, so the deployed instance likely sets `server.port=8081`.
- The EC2 security group must allow inbound traffic on port 8081.
- `spring.datasource.url` points at the RDS endpoint instead of `localhost`, for example `jdbc:mysql://<rds-endpoint>:3306/hospital_db`.
- The RDS security group must allow inbound MySQL (port 3306) from the EC2 instance's security group, and ideally should not be publicly accessible.

---

## 9. Observations and Suggested Improvements

These are things I noticed while reading the code and may be worth addressing:

- **Plain-text passwords.** Passwords are stored and compared as plain strings. Use BCrypt, for example via Spring Security's `PasswordEncoder`.
- **Hard-coded database credentials** are committed in `application.properties`. Move them to environment variables or a profile-specific file that is git-ignored, especially now that the app uses a cloud RDS database.
- **Default admin credentials** (`admin` / `admin`) on a public EC2 address should be changed. Consider also serving the app over HTTPS, since it currently runs over plain HTTP.
- **Manual session checks.** Authorization is repeated in each controller method, and some admin methods only check that `userType` is non-null, not that it equals `admin`. Spring Security with role-based rules, or an interceptor, would be more robust and consistent.
- **State-changing GET requests.** Several delete and cancel operations use `GET` (e.g. `/patients/delete/{id}`), which is vulnerable to CSRF and accidental prefetching. Use `POST` or `DELETE` with CSRF tokens.
- **Large controllers.** `AdminController` is about 1,000 lines, and `DoctorController` about 900. Some contain large blocks of commented-out code that could be removed.
- **Status values as strings.** Statuses such as `SCHEDULED` and `PAID` are free-text strings. Java enums would prevent typos.
- **Repository hygiene.** The `.idea/` folder and the Maven `target/` build output are committed, and there is no `.gitignore` for them.
- **Tests.** Only the default context-load test exists. Service-level tests for booking and billing would be valuable.
- **README.** `HMS/README.md` is empty, so this document could replace it.

---

## 10. Project Status

The repository is built collaboratively, as the commit history shows merged pull requests from several contributors across modules (billing and payments, treatments and prescriptions, and others). The modules cover the core hospital workflow end to end: registration, scheduling, clinical records, and billing.
