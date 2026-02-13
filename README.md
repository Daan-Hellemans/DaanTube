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
-   List`<Medalist>`{=html} medals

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
-   List`<Athlete>`{=html} athletes

## OlympicSport

-   String name
-   LocalDate eventDate
-   Category category
-   List`<Medalist>`{=html} medalists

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

# Author

Daan Hellemans\
KdG Hogeschool -- Programming 5
