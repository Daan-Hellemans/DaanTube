# Programming 5

**Name:** Daan Hellemans\
**Class:** ACS 202\
**Email:** daan.hellemans@student.kdg.be\
**Student ID:** 0177189-67

------------------------------------------------------------------------

# Week 1: Project Overview & JPA Setup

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

Start the standalone PostgreSQL database container:
```bash
docker-compose up -d
```

## 2. Run Application

Run the Spring Boot application using the Gradle wrapper from the command line:
```bash
./gradlew bootRun
```

## 3. Run Tests

To execute all automated unit and integration tests from the command line, run:
```bash
./gradlew test
```

## 4. Open Browser

Go to:
http://localhost:8080/

# Spring Profiles

The application uses Spring Profiles to separate configuration environments:

-   **`dev`**: Used for development. Connects to `pro5_db` and automatically seeds the database with `data.sql`.
-   **`test`**: Used for running tests. Connects to `pro5_test_db`, disables automatic seeding, and uses `create-drop` to ensure a clean state for each test run.

To run the application with a specific profile from the command line:
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

---

# Week 2: HTTP API Request Specifications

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
GET http://localhost:8080/api/olympicsports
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
GET http://localhost:8080/api/olympicsports/1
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
GET http://localhost:8080/api/olympicsports/9999
Accept: application/json
```
```
HTTP/1.1 404 Not Found
```

### Delete sport - No Content
```
DELETE http://localhost:8080/api/olympicsports/1
```
```
HTTP/1.1 204 No Content
```

### Delete sport - Not Found
```
DELETE http://localhost:8080/api/olympicsports/9999
```
```
HTTP/1.1 404 Not Found
```


------------------------------------------------------------------------

# Week 3: REST POST/PATCH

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
  "countryName": "Norway"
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

# Week 4 & 5: Spring Security

## Seeded Users
The following users are pre-loaded into the system for testing:

| Username | Password      | Role |
| :--- |:--------------| :--- |
| **admin** | password      | ADMIN |
| **user** | password      | USER |
| **guest** | password      | USER |
| **Daan** | DaanHellemans | ADMIN |

## Navigation & Access Control

- **Public Access (Unauthenticated)**: Any visitor can view the [Home Page](http://localhost:8080/home), [Athletes List](http://localhost:8080/athletes), [Countries List](http://localhost:8080/countries), and individual details. However, "Add Athlete", "Edit", and "Delete" buttons are hidden from the UI.
- **Authenticated Access (USER Role)**: Logged in users gain the ability to access the [Add Athlete Page](http://localhost:8080/athletes/add) (which strictly requires authentication) to add new Athletes and receive ownership of that Athlete. A `USER` can only **Edit** or **Delete** an Athlete that they specifically created. Attempting to edit another user's athlete via API will result in a `403 Forbidden`.
- **Authenticated Access (ADMIN Role)**: `ADMIN` users have full access. They bypass ownership limitations and can edit or delete *any* athlete.
- **Conditional Content**: On the [Country Details](http://localhost:8080/countries/1) page, authenticated users can see Admin Insight, these are registry codes and private notes, while anonymous users see only the standard profile.

## Entity Ownership
- **Mapping**: The `Athlete` entity holds a `@ManyToOne` association with the `application_user` (User entity), acting as the creator and owner. 
- **Seeding**: The `data.sql` script pre-populates existing athletes by assigning them to existing users so that the backend correctly models pre-existing relationships.

## Features
- **Registration**: New users can sign up via the [Registration Page](http://localhost:8080/register).
- **Custom Login**: A dedicated [Login Page](http://localhost:8080/login) with a quick-reference table for test accounts.
- **CSRF Active**: **Cross-Site Request Forgery** protection is strictly enabled. Standard Thymeleaf templates automatically mount CSRF tokens into forms. For the dynamic Javascript Fetch API features, `athletes_async.js` seamlessly plucks the CSRF data from `<meta>` header tags and bundles them into the request payload.
- **Password Hashing**: All passwords are encrypted using `BCryptPasswordEncoder`.

------------------------------------------------------------------------


# Week 6: Repository/Service Tests

Tests are automated and run against the `test` profile to ensure consistency and isolation from development data. All tests connect to the `pro5_test_db` PostgreSQL database.

## Repository & Service Integration Tests
The repository and service layers are tested inside transactions with automatic rollback:
* **Repository tests** verify custom `@Query` and `JOIN FETCH` optimizations, Hibernate mapping validations, and lazy loading behaviors using `PersistenceUnitUtil`.
* **Service tests** are integration tests that verify database writes, updates, and custom cleanup boundaries.

------------------------------------------------------------------------

# Week 8: Presentation & Role Testing

## Integration Test Classes

The following classes contain automated tests for the presentation layer:
* **MVC Integration Tests**:
  * **`AthleteControllerTest`**: Verifies that standard athletes list view (`/athletes`) and individual detail view (`/athletes/{id}`) render correctly, contain specific dynamic data strings, and populate necessary model attributes under MockMvc.
* **API Integration Tests**:
  * **`AthletesControllerTest`**: Asserts successful retrieval of structured JSON payloads (`GET /api/athletes` and `GET /api/athletes/{id}`) and correct `404 Not Found` response mappings.
  * **`CountriesControllerTest`**: Asserts that `GET /api/countries` retrieves all country details in structured formats and `DELETE /api/countries/{id}` removes records dynamically.
* **Role Verification Tests**:
  * **`AthleteControllerTest`**: Verifies that only the individual standard user who created an athlete record or an administrator can successfully delete that specific record (`status().is3xxRedirection()` and redirecting to `/athletes`). Attempts by non-owners result in a strict `403 Forbidden` response status code.

## Automated Coverage Reporting

This project uses **JaCoCo** for test coverage reporting. To generate a coverage report, run:
```bash
./gradlew test jacocoTestReport
```
The report will be generated in HTML format and can be found at:
`build/reports/jacoco/test/html/index.html`

## IDE Code Coverage

Below is the code coverage report from the IntelliJ IDEA coverage tool window, confirming substantial coverage of packages: `be.kdg.programming5.domain`, `be.kdg.programming5.repository`, `be.kdg.programming5.service`, and `be.kdg.programming5.presentation`.

![IntelliJ Code Coverage Screenshot](src/main/resources/static/images/CodeCoverage.png)

------------------------------------------------------------------------

# Week 9: GitLab CI Pipeline

## Unit Testing & Mocking
The following classes contain unit tests with mocking:
- **`AthletesControllerUnitTest`**: Uses `@WebMvcTest` and `@MockitoBean` to test API endpoints in isolation.
- **`AthleteServiceUnitTest`**: Uses plain Mockito (`@ExtendWith(MockitoExtension.class)`) to test business logic.
- **`OlympicSportServiceUnitTest`**: Tests complex sport-saving logic with repository mocks.

**Mockito `verify` usage**:
- `AthleteServiceUnitTest.deleteByIdShouldCallDeleteWhenAthleteExists()`: Verifies that both `medalistRepository.deleteAll()` and `athleteRepository.delete()` are called.
- `OlympicSportServiceUnitTest.saveShouldSucceedWhenAthleteExists()`: Verifies interaction with `medalistRepository`.

## Continuous Integration
A GitLab CI pipeline is configured in `.gitlab-ci.yml` with the following stages:
1.  **Build**: Compiles the application and generates artifacts.
2.  **Test**: Runs all unit and integration tests using a dedicated **PostgreSQL service**.

**Pipeline Link**: [View Recent Pipelines & Test Reports](https://gitlab.com/kdg-ti/programming-5/projects-25-26/acs202/daan.hellemans/spring-backend/-/pipelines)

------------------------------------------------------------------------

# Week 10: Separate Webpack Client & CORS Integration

## Client Architecture 
* **Build System**: Packaged using `npm`, compiled with `Webpack`, styled with customizable Bootstrap `Sass` syntax variables, and validated using `ESLint` and `dprint`.
* **SPA**: Employs custom client-side JavaScript to implement seamless section switching without triggering full page reloads, satisfying AJAX core guidelines.
* **Asynchronous Fetch**: Uses clean, non-blocking `async/await` syntax to hit backend endpoints, updating the DOM dynamically.

## Backend Configurations for Client Support
* **CORS**: Fully configured inside `SecurityConfig.java` to explicitly authorize the Client origin `http://localhost:9000` to execute `GET`, `POST`, `PATCH`, `DELETE`, and `OPTIONS` calls, resolving browser Same-Origin Policy limitations.
* **Public Access for Tests**: Exposes `POST /api/olympicsports` with a custom comment clarifying that this `permitAll` access is temporarily granted for Client verification.
* **CSRF Bypassing**: Temporarily ignores CSRF tokens *exclusively* for this endpoint with the comment `this is for the separate Client project`, allowing external clients to populate records successfully.

------------------------------------------------------------------------

# Week 11: Embedded Frontend Integration


## Webpack & Gradle Automation
The frontend and backend builds are completely unified. Running standard Gradle tasks automatically takes care of installing npm dependencies and running the Webpack compiler:
- **`./gradlew npmInstall`**: Installs npm dependencies inside `src/main/frontend/`.
- **`./gradlew webpackBuild`**: Runs Webpack to compile SASS, bundle assets, and output them to `src/main/resources/static/dist/`.
- **`./gradlew clean`**: Custom clean task deletes the generated `/dist` directory.
- Hooked directly into standard **`processResources`**, ensuring that any `./gradlew bootRun` or `./gradlew build` automatically bundles the assets.

## ECMAScript Modules Architecture
Legacy monolithic scripts were refactored into modern, reusable ECMAScript Modules:
- **`csrf.js`**: Centralized security utility to dynamically fetch Spring Security CSRF metadata.
- **`athletes.js`**: Core module managing AJAX gallery rendering, client-side validation, flatpickr picker, and deletion handler.
- **`countries.js`**: Module for AJAX country additions with dynamic card prepend, deletion, and validation.
- **`sports.js`**: Deletion orchestration module for Olympic Sports.
- **`main.js`**: Global entry point importing Bootstrap JS bundle and our custom stylesheets.

## SASS Customization of Bootstrap
Instead of importing pre-compiled CDNs, Bootstrap SASS imports source and customized it with variables:
- Overrode `$primary` with `#4f46e5`.
- Overrode `$success` with `#0d9488`.
- Overrode `$body-bg` with `#f8fafc`.
- Enabled micro-animations: Hover transitions on `.card` elements for premium aesthetics.

## Formatting & Code Quality
- **ESLint**: Standardized JS rules.
- **dprint**: High-performance code formatter enforcing clean single quotes, ASI semicolons, and 4-spaced formatting.

## Bootstrap Icons Usage
Installed the official `bootstrap-icons` npm package and imported it in SASS. 
- All web icons are compiled locally. No external web font requests are made.

## Custom Client-Side Validation
Integrated the **`Joi`** npm validation package on the athlete modal submission form:
- Enforces Name length boundaries (2 to 50 chars).
- Enforces Height boundaries (0.50m to 3.00m).
- Enforces birthDate is in the past.
- Upon validation failure, fields are immediately decorated with Bootstrap's native `.is-invalid` validation styling and descriptive feedback.

## Extra JS Dependencies
1. **`flatpickr`**: Incorporated as a clean, lightweight datepicker on the Birth Date form control to replace browser-default dates with a premium picker interface.
2. **`canvas-confetti`**: Triggers high-performance GPU-accelerated confetti celebrations on successful dynamic addition of athletes and countries.

------------------------------------------------------------------------

### 1. Bootstrap Icons
*   **Icons Added**: `bi-trophy` (Trophy icon), `bi-people` (People icon), `bi-person-plus` (Person add icon), and `bi-plus-circle` (Plus circle icon).
*   **Where to find them**:
    *   **URL**: Navigate to the Athletes page at http://localhost:8080/athletes or Countries page at http://localhost:8080/countries.
    *   **Source File**: [fragments.html](file:///c:/Users/helle/IdeaProjects/Programming5/src/main/resources/templates/fragments.html)

### 2. Custom Client-Side Form Validation
*   **Form**: The **Add Athlete** modal form.
*   **Where to find it**:
    *   **URL**: Navigate to http://localhost:8080/athletes and click the green **"Add Athlete"** button.
    *   **Source Files**:
        *   HTML structure: [athletes.html](file:///c:/Users/helle/IdeaProjects/Programming5/src/main/resources/templates/athletes.html).
        *   Validation logic: [athletes.js](file:///c:/Users/helle/IdeaProjects/Programming5/src/main/frontend/src/js/athletes.js).

### 3. Extra JavaScript Dependencies
*   **Dependency 1: `flatpickr`**
    *   **Where to find it**:
        *   **URL**: Navigate to http://localhost:8080/athletes, click **"Add Athlete"**.
        *   **Source File**: [athletes.js](file:///c:/Users/helle/IdeaProjects/Programming5/src/main/frontend/src/js/athletes.js).
    *   **User Action**: Click inside the **Birth Date** input box. An elegant interactive datepicker calendar will drop down, allowing you to select dates visually.
*   **Dependency 2: `canvas-confetti`**
    *   **Where to find it**:
        *   **URL**: Navigate to http://localhost:8080/athletes or http://localhost:8080/countries, open the respective creation forms, and submit.
    *   **Source Files**:
        *   [athletes.js](file:///c:/Users/helle/IdeaProjects/Programming5/src/main/frontend/src/js/athletes.js)
        *   [countries.js](file:///c:/Users/helle/IdeaProjects/Programming5/src/main/frontend/src/js/countries.js)
    *   **User Action**: Successfully submit the **Add Athlete** modal form or the **Add Country** form. When successful, confetti burst will spray onto the screen.

------------------------------------------------------------------------

# Week 12: Asynchronous Importer & Caching

## 1. Asynchronous CSV File Upload (Bulk Seeding)
* **Access Rules**: Fully secured under the `/admin/**` path, restricted strictly to **ADMIN** users.
* **Flow**:
  * The administrator visits the [CSV Upload Page](http://localhost:8080/admin/upload-csv) and submits a CSV file containing bulk records of Olympic sports and their medalists.
  * **Non-Blocking Processing**: The MVC controller `AdminController.handleCsvUpload(...)` reads the file bytes and immediately triggers the service helper `importSportsAsync(bytes)` before returning an instantaneous redirect response with a success flash message. The user is never left waiting, preventing browser "hangs."
  * **Multithreading**: The service method `OlympicSportServiceImpl.importSportsAsync()` is annotated with Spring's **`@Async`** annotation. It executes the parsing, mapping, validation, and database saving operations asynchronously on a separate background thread pool executor.
  * **Logging**: Background progress is logged to the server logs, confirming execution.
  * **Sample File**: A fully structured sample CSV file is located at [sample_sports.csv](file:///c:/Users/helle/IdeaProjects/Programming5/src/main/resources/static/sample_sports.csv) inside the static resources folder.

## 2. Spring Cache Management (Search Optimization)
* **`@Cacheable`**: In `OlympicSportServiceImpl.searchSportsByName(String name)`,utilize:
  ```java
  @Cacheable(value = "sportSearch", key = "#name.toLowerCase()")
  ```
  This caches the result of the search query in a local memory cache called `sportSearch`, indexed by the lowercased search term. Subsequent identical searches retrieve the list instantly from cache, triggering **zero** database queries.
* **`@CacheEvict`**: To guarantee that search results never serve stale data,cache eviction is directly hooked into all state-modifying endpoints:
  ```java
  @CacheEvict(value = "sportSearch", allEntries = true)
  ```
  This is executed inside the service `save()` and `deleteById()` operations. When an event is added, updated, or deleted, the `sportSearch` cache is immediately cleared (evicted), forcing the next search query to fetch fresh, up-to-date data from the database.

------------------------------------------------------------------------

# Author

Daan Hellemans\
KdG Hogeschool -- Programming 5
