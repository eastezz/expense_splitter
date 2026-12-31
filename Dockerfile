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

# ---- Stage 3: run the app ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Unpack the jar: Java starts faster from separate files than from one big jar
COPY --from=backend /app/target/*.jar /tmp/build.jar
RUN java -Djarmode=tools -jar /tmp/build.jar extract --destination /app --application-filename app.jar

# Settings for a small server with 512 MB of memory: use at most half of it for the app's objects
# (Java itself needs the rest), and choose the garbage collector and compiler that need the least.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=50 -XX:+UseSerialGC -XX:TieredStopAtLevel=1"

# Start the app once while building (with the empty H2 database) and stop it right away. Java saves the
# classes it loaded in app.jsa, so every later start needs much less work. That matters because
# the free server is slow and starts the app again after every sleep.
RUN java -XX:ArchiveClassesAtExit=app.jsa -Dspring.context.exit=onRefresh -Dspring.profiles.active=online -jar app.jar

# Run as a normal user instead of root, so a bug in the app can't take over the whole container
RUN addgroup -S app && adduser -S app -G app
USER app

# PostgreSQL and the settings from application-online.properties
ENV SPRING_PROFILES_ACTIVE=postgres,online
EXPOSE 8080
ENTRYPOINT ["java", "-XX:SharedArchiveFile=app.jsa", "-jar", "app.jar"]
