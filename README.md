# LabLocker: Lab Equipment Management

A Spring Boot beginner project for lab equipment inventory and checkouts.

## Features
- Browse and search equipment
- Add equipment to inventory
- Record a checkout with borrower name and due date
- Prevent checkout when no units are available
- Mark an item returned and restore available quantity
- Save records in a local H2 database

## Requirements
- Java 17 or newer
- Apache Maven

## Run
Open PowerShell in this project folder and run:

    mvn spring-boot:run

Keep the terminal open, then visit http://localhost:8080.

The first run adds sample inventory. H2 stores local data in the data folder. Git ignores that folder.

## API routes
- GET /api/equipment — list inventory
- POST /api/equipment — add an item
- GET /api/checkouts — list checkout history
- POST /api/checkouts — check out an item
- PUT /api/checkouts/{id}/return — record an item return

## Code map
- equipment/ — equipment entity, repository, service, and controller
- checkout/ — checkout entity, repository, service, and controller
- api/ApiDtos.java — API request and response shapes
- resources/static/ — HTML, CSS, and JavaScript interface
- resources/application.properties — H2 database setup

## Demo privacy
This demo has no sign-in or role security. Use sample names only; do not put real student or company information in it. Add authentication and authorization before using it for actual campus operations.

The webpage is served by Spring Boot. Opening index.html directly as a file will not start the backend.
