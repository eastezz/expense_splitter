# Builds the whole app as ONE image for the hosting service: Spring Boot serves the API and the React pages,
# so everything has the same address and the login cookies keep working.
# On your own computer, compose.yaml still uses backend/Dockerfile and frontend/Dockerfile.

# ---- Stage 1: build the React app ----
FROM node:22-alpine AS frontend
WORKDIR /app
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ .
RUN npm run build

# ---- Stage 2: build the jar with the React files inside ----
FROM eclipse-temurin:21-jdk-alpine AS backend
WORKDIR /app
COPY backend/mvnw backend/pom.xml ./
COPY backend/.mvn .mvn
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY backend/src src
# Spring Boot serves every file in the folder "static" to the browser
COPY --from=frontend /app/dist src/main/resources/static
RUN ./mvnw -B -q package -DskipTests

# ---- Stage 3: run the jar ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Run as a normal user instead of root, so a bug in the app can't take over the whole container
RUN addgroup -S app && adduser -S app -G app
USER app

COPY --from=backend /app/target/*.jar app.jar

# PostgreSQL and the settings from application-online.properties
ENV SPRING_PROFILES_ACTIVE=postgres,online
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
