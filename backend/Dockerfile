FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY backend/pom.xml backend/pom.xml
COPY client/pom.xml client/pom.xml
COPY backend/src backend/src
RUN mvn -B -pl backend package
FROM eclipse-temurin:21-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* \
    && groupadd -r gym && useradd -r -g gym gym && install -d -o gym -g gym /data
WORKDIR /app
COPY --from=build /src/backend/target/gym-backend.jar /app/gym-backend.jar
USER gym
ENTRYPOINT ["java", "-jar", "/app/gym-backend.jar"]
