# Programming 5

**Name:** Daan Hellemans\
**Class:** ACS 202\
**Email:** daan.hellemans@student.kdg.be\
**Student ID:** 0177189-67

------------------------------------------------------------------------

# Project Overview

This project is an Olympic Athlete Management System built with Spring
Boot and Docker.

The application manages:

-   Athletes
-   Junior Athletes
-   Countries
-   Olympic Sports
-   Medal results

------------------------------------------------------------------------

# Domain Model

## Athlete

-   int id
-   String name
-   boolean active
-   LocalDate birthDate
-   String picture
-   double height
-   Country country
-   List`<Medalist>` medals

## JuniorAthlete (Subclass of Athlete)

-   String school
-   String guardian
-   CompetitionLevel maxCompetitionLevel

## Medalist

-   int id
-   Medal medal
-   double score
-   Athlete athlete
-   OlympicSport sport

## Country

-   int id
-   String name
-   int populationInMillion
-   Continent continent
-   List`<Athlete>`athletes

## OlympicSport

-   String name
-   LocalDate eventDate
-   Category category
-   List`<Medalist>` medalists

------------------------------------------------------------------------

# How to Run

## 1. Start Database

Run:

docker-compose up

## 2. Run Application

Run:

Programming5Application.java

## 3. Open Browser

Go to:

http://localhost:8080/

# Spring Profiles

The application uses Spring Profiles to separate configuration environments:

-   **`dev` (Default)**: Used for development. Connects to `pro5_db` and automatically seeds the database with `data.sql`.
-   **`test`**: Used for running tests. Connects to `pro5_test_db`, disables automatic seeding, and uses `create-drop` to ensure a clean state for each test run.

To run the application with a specific profile from the command line:
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

# Running Tests

Tests are automated and run against the `test` profile to ensure consistency and isolation from development data.

To execute all tests from the command line, run:
```bash
./gradlew test
```

## Test Coverage
This project uses **JaCoCo** for test coverage reporting. To generate a coverage report, run:
```bash
./gradlew test jacocoTestReport
```
The report will be generated in HTML format and can be found at:
`build/reports/jacoco/test/html/index.html`

## Unit Testing & Mocking
The following classes contain unit tests with mocking:
- **`AthletesControllerUnitTest`**: Uses `@WebMvcTest` and `@MockitoBean` to test API endpoints in isolation.
- **`AthleteServiceUnitTest`**: Uses plain Mockito (`@ExtendWith(MockitoExtension.class)`) to test business logic.
- **`OlympicSportServiceUnitTest`**: Tests complex sport-saving logic with repository mocks.

**Mockito `verify` usage**:
- `AthleteServiceUnitTest.deleteByIdShouldCallDeleteWhenAthleteExists()`: Verifies that both `medalistRepository.deleteAll()` and `athleteRepository.delete()` are called.
- `OlympicSportServiceUnitTest.saveShouldSucceedWhenAthleteExists()`: Verifies interaction with `medalistRepository`.

## Continuous Integration (CI)
A GitLab CI pipeline is configured in `.gitlab-ci.yml` with the following stages:
1.  **Build**: Compiles the application and generates artifacts.
2.  **Test**: Runs all unit and integration tests using a dedicated **PostgreSQL service**.

**Pipeline Link**: [View Recent Pipelines & Test Reports](https://gitlab.com/kdg-ti/programming-5/projects-25-26/acs202/daan.hellemans/spring-backend/-/pipelines)

------------------------------------------------------------------------

# Week 2 HTTP Requests and Responses

## Athletes API

### Fetch all athletes - OK
```
GET http://localhost:8080/api/athletes
Accept: application/json
```
```
[
  {
    "id": 1,
    "name": "Usain Bolt",
    "active": false,
    "birthDate": "1986-08-21",
    "picture": "bolt.png",
    "height": 1.95,
    "countryName": "Jamaica",
    "medals": [
      {
        "sportName": "100m Sprint",
        "medalType": "GOLD",
        "score": 9.58
      }
    ]
  }
]
```

### Fetch one athlete - OK
```
GET http://localhost:8080/api/athletes/1
Accept: application/json
```
```
{
  "id": 1,
  "name": "Usain Bolt",
  "active": false,
  "birthDate": "1986-08-21",
  "picture": "bolt.png",
  "height": 1.95,
  "countryName": "Jamaica",
  "medals": [
    {
      "sportName": "100m Sprint",
      "medalType": "GOLD",
      "score": 9.58
    }
  ]
}
```

### Fetch one athlete - Not Found
```
GET http://localhost:8080/api/athletes/9999
Accept: application/json
```
```
HTTP/1.1 404 Not Found
```

### Delete athlete - No Content
```
DELETE http://localhost:8080/api/athletes/1
```
```
HTTP/1.1 204 No Content
```

### Delete athlete - Not Found
```
DELETE http://localhost:8080/api/athletes/9999
```
```
HTTP/1.1 404 Not Found
```

## Countries API

### Fetch all countries - OK
```
GET http://localhost:8080/api/countries
Accept: application/json
```
```
[
  {
    "id": 1,
    "name": "Belgium",
    "populationInMillion": 11,
    "image": "belgium.png",
    "continent": "EUROPE",
    "athletes": [
      {
        "id": 1,
        "name": "Athlete 1",
        "active": true,
        "birthDate": "1990-01-01",
        "picture": "athlete1.png",
        "height": 1.80,
        "countryName": "Belgium",
        "medals": []
      }
    ]
  }
]
```

### Fetch one country - OK
```
GET http://localhost:8080/api/countries/1
Accept: application/json
```
```
{
  "id": 1,
  "name": "Belgium",
  "populationInMillion": 11,
  "image": "belgium.png",
  "continent": "EUROPE",
  "athletes": [
    {
      "id": 1,
      "name": "Athlete 1",
      "active": true,
      "birthDate": "1990-01-01",
      "picture": "athlete1.png",
      "height": 1.80,
      "countryName": "Belgium",
      "medals": []
    }
  ]
}
```

### Fetch one country - Not Found
```
GET http://localhost:8080/api/countries/9999
Accept: application/json
```
```
HTTP/1.1 404 Not Found
```

### Delete country - No Content
```
DELETE http://localhost:8080/api/countries/1
```
```
HTTP/1.1 204 No Content
```

### Delete country - Not Found
```
DELETE http://localhost:8080/api/countries/9999
```
```
HTTP/1.1 404 Not Found
```

## Olympic Sports API

### Fetch all sports - OK
```
GET http://localhost:8080/api/olympicevents
Accept: application/json
```
```
[
  {
    "id": 1,
    "name": "100m Sprint",
    "eventDate": "2024-07-26",
    "category": "TRACK",
    "medalists": [
      {
        "sportName": "100m Sprint",
        "medalType": "GOLD",
        "score": 9.58
      }
    ]
  }
]
```

### Fetch one sport - OK
```
GET http://localhost:8080/api/olympicevents/1
Accept: application/json
```
```
{
  "id": 1,
  "name": "100m Sprint",
  "eventDate": "2024-07-26",
  "category": "TRACK",
  "medalists": [
    {
      "sportName": "100m Sprint",
      "medalType": "GOLD",
      "score": 9.58
    }
  ]
}
```

### Fetch one sport - Not Found
```
GET http://localhost:8080/api/olympicevents/9999
Accept: application/json
```
```
HTTP/1.1 404 Not Found
```

### Delete sport - No Content
```
DELETE http://localhost:8080/api/olympicevents/1
```
```
HTTP/1.1 204 No Content
```

### Delete sport - Not Found
```
DELETE http://localhost:8080/api/olympicevents/9999
```
```
HTTP/1.1 404 Not Found
```


------------------------------------------------------------------------

# Week 3

## Adding an athlete - Created
```http
POST http://localhost:8080/api/athletes
Content-Type: application/json
Accept: application/json

{
  "name": "New Test Athlete",
  "active": true,
  "birthDate": "2000-01-01",
  "height": 1.85,
  "countryName": "Belgium"
}
```

```http
HTTP/1.1 201 Created
```

## Adding an athlete - Bad Request
```http
POST http://localhost:8080/api/athletes
Content-Type: application/json
Accept: application/json

{
  "name": "",
  "active": true,
  "birthDate": "2050-01-01",
  "height": -1.5
}
```

```http
HTTP/1.1 400 Bad Request
```

## Updating an athlete - OK
```http
PATCH http://localhost:8080/api/athletes/1
Content-Type: application/json
Accept: application/json

{
  "name": "Updated Athlete Name",
  "active": false,
  "height": 1.90,
  "countryName": "Norway" // Note: can be full domain reference updates.
}
```

```http
HTTP/1.1 200 OK
```

## Updating an athlete - Bad Request
```http
PATCH http://localhost:8080/api/athletes/1
Content-Type: application/json
Accept: application/json

{
  "height": -0.5
}
```

```http
HTTP/1.1 400 Bad Request
```

## Updating an athlete - Not Found
```http
PATCH http://localhost:8080/api/athletes/9999
Content-Type: application/json
Accept: application/json

{
  "height": 1.80
}
```

```http
HTTP/1.1 404 Not Found
```

------------------------------------------------------------------------

# Spring Security & User Management

## Seeded Users
The following users are pre-loaded into the system for testing:

| Username | Password      | Role |
| :--- |:--------------| :--- |
| **admin** | password      | ADMIN |
| **user** | password      | USER |
| **guest** | password      | USER |
| **Daan** | DaanHellemans | ADMIN |

> [!NOTE]
> All passwords are "password" (hashed using BCrypt in the database).

## Navigation & Access Control

- **Public Access (Unauthenticated)**: Any visitor can view the [Home Page](http://localhost:8080/home), [Athletes List](http://localhost:8080/athletes), [Countries List](http://localhost:8080/countries), and individual details. However, "Add Athlete", "Edit", and "Delete" buttons are hidden from the UI.
- **Authenticated Access (USER Role)**: Logged in users gain the ability to add new Athletes and receive ownership of that Athlete. A `USER` can only **Edit** or **Delete** an Athlete that they specifically created (own). Attempting to edit another user's athlete via API will result in a `403 Forbidden`.
- **Authenticated Access (ADMIN Role)**: `ADMIN` users have full access. They bypass ownership limitations and can edit or delete *any* athlete.
- **Conditional Content**: On the [Country Details](http://localhost:8080/countries/1) page, authenticated users can see "Admin Insight" (Registry Codes and Private Notes), while anonymous users see only the standard profile.

## Entity Ownership
- **Mapping**: The `Athlete` entity holds a `@ManyToOne` association with the `application_user` (User entity), acting as the creator and owner. 
- **Seeding**: The `data.sql` script pre-populates existing athletes by assigning them to existing users so that the backend correctly models pre-existing relationships.

## Features
- **Registration**: New users can sign up via the [Registration Page](http://localhost:8080/register).
- **Custom Login**: A dedicated [Login Page](http://localhost:8080/login) with a quick-reference table for test accounts.
- **CSRF Active**: **Cross-Site Request Forgery (CSRF)** protection is strictly enabled. Standard Thymeleaf templates automatically mount CSRF tokens into forms. For the dynamic Javascript Fetch API features (like the Modals), `athletes_async.js` seamlessly plucks the CSRF data from `<meta>` header tags and bundles them into the request payload.
- **Password Hashing**: All passwords are encrypted using `BCryptPasswordEncoder`.

------------------------------------------------------------------------


## Pipeline
- **Working Pipeline**: https://gitlab.com/kdg-ti/programming-5/projects-25-26/acs202/daan.hellemans/spring-backend/-/pipelines/2500371575/test_report


# Author

Daan Hellemans\
KdG Hogeschool -- Programming 5
