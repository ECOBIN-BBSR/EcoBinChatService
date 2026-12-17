
# ==========================================
# Stage 1: Build
# ==========================================
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration
COPY pom.xml .

# Copy application source code
COPY src ./src

# Verify Java and Maven versions
RUN java -version && mvn -version

# Build the application
RUN mvn clean package -DskipTests

# ==========================================
# Stage 2: Runtime
# ==========================================
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy generated executable JAR
COPY --from=build /app/target/*.jar app.jar

EXPOSE 10000

ENV SERVER_PORT=10000

ENTRYPOINT ["java", "-jar", "app.jar"]
