FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY backend/pom.xml backend/pom.xml
COPY client/pom.xml client/pom.xml
COPY client/src client/src
RUN mvn -B -pl client package
FROM eclipse-temurin:21-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends xvfb x11vnc x11-utils fonts-dejavu-core libxext6 libxi6 libxtst6 libxrender1 \
    && rm -rf /var/lib/apt/lists/* && groupadd -r gym && useradd -m -r -g gym gym
WORKDIR /app
COPY --from=build /src/client/target/gym-client.jar /app/gym-client.jar
COPY client/docker-entrypoint.sh /app/start
RUN sed -i 's/\r$//' /app/start && chmod +x /app/start
USER gym
ENTRYPOINT ["/app/start"]
