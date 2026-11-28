# Hospital Management REST API

A RESTful backend for managing doctors, patients, and appointments, built with **Spring Boot**, **Spring Data JPA (Hibernate)**, and **MySQL**.

This is the Spring Boot evolution of my console-based [Hospital Management System](https://github.com/tipu1335/hospital-management-system) (Core Java + JDBC). The domain and business rules are the same, but the application is now exposed as a REST API with validation and centralized error handling.

## Features

- **Doctor management**: create, read, update, delete, and search doctors by specialization
- **Patient management**: full CRUD for patients
- **Appointment booking** with business rules:
  - A slot can be booked only if it is currently available for that doctor
  - Booking the same slot twice returns `409 Conflict`
  - Cancelling a scheduled appointment frees the slot again
  - Only `SCHEDULED` appointments can be cancelled
- **Appointment history** per patient
- **Bean Validation** on request bodies (`@Valid`, `@NotBlank`, `@Min`, `@Max`)
- **Global exception handling** (`@RestControllerAdvice`) that returns every error in one consistent JSON format
- **Transactional booking and cancellation**, so slot updates and appointment records stay consistent
- **Auto-generated schema**: Hibernate creates the tables, so no SQL scripts are needed

## Tech Stack

- Java 21
- Spring Boot 4.1.2 (Spring Web MVC, Spring Data JPA, Validation)
- Hibernate ORM
- MySQL 8
- Maven (wrapper included)

## Project Structure

```
src/main/java/com/tipu/hospital_api/
├── HospitalApiApplication.java
├── controller/
│   ├── DoctorController.java
│   ├── PatientController.java
│   └── AppointmentController.java
├── model/
│   ├── Doctor.java
│   ├── Patient.java
│   ├── Appointment.java
│   └── AppointmentStatus.java
├── repository/
│   ├── DoctorRepository.java
│   ├── PatientRepository.java
│   └── AppointmentRepository.java
├── dto/
│   └── BookingRequest.java
└── exception/
    ├── GlobalExceptionHandler.java
    ├── ResourceNotFoundException.java
    ├── DoctorNotAvailableException.java
    └── InvalidAppointmentStateException.java
```

## API Endpoints

### Doctors

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/doctors` | Add a doctor |
| GET | `/api/doctors` | List all doctors |
| GET | `/api/doctors/{id}` | Get a doctor by ID |
| GET | `/api/doctors/search?specialization=Cardiology` | Search by specialization (case-insensitive) |
| PUT | `/api/doctors/{id}` | Update a doctor |
| DELETE | `/api/doctors/{id}` | Delete a doctor |

### Patients

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/patients` | Add a patient |
| GET | `/api/patients` | List all patients |
| GET | `/api/patients/{id}` | Get a patient by ID |
| PUT | `/api/patients/{id}` | Update a patient |
| DELETE | `/api/patients/{id}` | Delete a patient |

### Appointments

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/appointments` | Book an appointment |
| GET | `/api/appointments` | List all appointments |
| GET | `/api/appointments/patient/{patientId}` | Appointment history for a patient |
| PUT | `/api/appointments/{id}/cancel` | Cancel a scheduled appointment |

## Example Requests

**Add a doctor**
```
POST /api/doctors
{
  "name": "Sharma",
  "age": 40,
  "gender": "Male",
  "specialization": "Cardiology"
}
```

**Book an appointment**
```
POST /api/appointments
{
  "patientId": 1,
  "doctorId": 1,
  "slot": "10:00 AM"
}
```

Each new doctor starts with the slots `10:00 AM`, `11:00 AM`, `12:00 PM`, `2:00 PM`, and `3:00 PM`.

## Error Response Format

All errors use the same structure:

```json
{
  "timestamp": "2026-11-29T01:42:29.749",
  "status": 409,
  "error": "Conflict",
  "message": "Dr. Sharma is not available at 11:00 AM"
}
```

| Status | When |
|---|---|
| 400 | Validation failed or request body is missing or malformed |
| 404 | Doctor, patient, or appointment not found |
| 409 | Slot unavailable, or appointment is not in a cancellable state |

## How to Run

1. **Prerequisites:** JDK 21 or newer, MySQL 8, and Git.

2. **Clone the repository**
   ```
   git clone https://github.com/tipu1335/hospital-management-api.git
   cd hospital-management-api
   ```

3. **Create the database** (the tables are created automatically)
   ```sql
   CREATE DATABASE hospital_api_db;
   ```

4. **Set your MySQL password as an environment variable.** The password is not stored in the code.

   PowerShell:
   ```
   $env:DB_PASSWORD='your_mysql_password'
   ```
   macOS / Linux:
   ```
   export DB_PASSWORD='your_mysql_password'
   ```
   The datasource uses the `root` user on `localhost:3306`. Change `spring.datasource.username` and `spring.datasource.url` in `src/main/resources/application.properties` if your setup is different.

5. **Start the application**
   ```
   ./mvnw spring-boot:run
   ```
   On Windows use `.\mvnw.cmd spring-boot:run`. The API is available at `http://localhost:8080`.

## Related Project

- [Hospital Management System (Core Java + JDBC)](https://github.com/tipu1335/hospital-management-system): the console version this API is based on

## Future Improvements

- Billing module (consultation fees and test charges)
- Authentication and role-based access with Spring Security and JWT
- Unit and integration tests
- Dockerfile for containerized deployment

## Author

**Tipu Sultan**: [GitHub](https://github.com/tipu1335) | [LinkedIn](https://linkedin.com/in/tipusultan76)
