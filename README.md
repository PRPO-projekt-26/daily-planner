# daily-planner

Daily planner for students: schedule, weather, events and reminders.

## About the project

Daily Planner is an app that helps students organize their day. It keeps calendar events, personal reminders and the weather forecast in one place.

It gives the user a quick overview of the day so they can prepare for it more easily.

## Features

### Daily overview
- Morning summary of the schedule, calendar events, reminders and weather
- Shows the 3 earliest upcoming reminders

### Weather
- Weather forecast for the current day

### Calendar and schedule
- Import and delete external calendars
- Import the schedule

### Reminders
- Create personal reminders
- Set the date and time of a reminder
- Display reminders together with the daily schedule
- Display reminders at set time 

## Members and service ownership

| Member | GitHub | Ownership |
|---|---|---|
| Medeja Geršak | [@MedejaGersak](https://github.com/MedejaGersak) | Not yet assigned |
| Tisa Biček | [@vamp3k](https://github.com/vamp3k) | Not yet assigned |

## Requirements

- Java 25 or newer
- Maven 3.9 or newer
- Docker with Docker Compose

## Project structure

| Module | Description |
|---|---|
| `daily-planner-rest` | REST API based on the OpenAPI specification |
| `daily-planner-cdi` | Business logic (CDI beans) |
| `daily-planner-persistence` | Database|


## Build and run
Build and run the app with docker compose which also starts the database container:
```bash
docker compose -f deployment/docker-compose.yaml up -d --build
```
To stop the app:
```bash
docker compose -f deployment/docker-compose.yaml down
```

## Dev mode
If you would like to run the app in dev mode you have to start the database container:
```bash
docker compose -f deployment/docker-compose.yaml up -d postgres
```
and then build and run the REST service:
```bash
mvn clean package
```
```bash
mvn -pl daily-planner-rest -am compile io.quarkus:quarkus-maven-plugin:3.40.1.1:dev
```

Swagger UI is available at `http://localhost:8080/api/v1/q/swagger-ui/`.

## Project status

The project is in development. Features and technical decisions may change.