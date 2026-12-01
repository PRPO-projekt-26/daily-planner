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

## Project structure

| Module | Description |
|---|---|
| `daily-planner-rest` | REST API based on the OpenAPI specification |
| `daily-planner-cdi` | Reminder business logic (CDI beans) |

## Build and run

Build the project:

```bash
mvn clean package
```

Run the REST service in development mode:

```bash
mvn -pl daily-planner-rest -am compile io.quarkus:quarkus-maven-plugin:3.40.1.1:dev
```

Swagger UI is available at `http://localhost:8080/api/v1/q/swagger-ui/`.

## Project status

The project is in early development. Reminders are currently stored in memory and are lost on restart. Features and technical decisions may change.