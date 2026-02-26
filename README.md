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

# Author

Daan Hellemans\
KdG Hogeschool -- Programming 5
