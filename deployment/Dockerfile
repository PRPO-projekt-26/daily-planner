
# STAGE 0
# build with maven
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build

# layers of the build
# first we copy the files that we are gonna change the least
# COPY from to
COPY pom.xml .
COPY daily-planner-rest/pom.xml daily-planner-rest/
COPY daily-planner-cdi/pom.xml daily-planner-cdi/
COPY daily-planner-persistence/pom.xml daily-planner-persistence/

COPY daily-planner-rest/src daily-planner-rest/src
COPY daily-planner-cdi/src daily-planner-cdi/src
COPY daily-planner-persistence/src daily-planner-persistence/src

# -B flag runs maven without pausing for human input and formats the console logs for automated systems
RUN mvn -B package -DskipTests

# STAGE 1
# JRE and build application
FROM eclipse-temurin:25-jre
WORKDIR /app

# we copy only from daily-planner-rest because that is the actual Quarkus application
# daily-planner-cdi and daily-planner-persistence are libraries that API depends on

# when maven builds the project, it packages daily-planner-cdi and daily-planner-persistence (libraries)
# into JAR files. It then builds daily-planner-rest and pulls all its dependencies into quarkus-app/
# That means that everything that the application needs to run is stored there

COPY --from=build /build/daily-planner-rest/target/quarkus-app/lib/ lib/
COPY --from=build /build/daily-planner-rest/target/quarkus-app/*.jar ./
COPY --from=build /build/daily-planner-rest/target/quarkus-app/app/ app/
COPY --from=build /build/daily-planner-rest/target/quarkus-app/quarkus/ quarkus/

# by default the process in the container is run as root but as a safety measure
# we want to run it as an ordinary user
USER 1000

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]
