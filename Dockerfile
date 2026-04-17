# Step 1: Build the application
FROM maven:3.8.5-openjdk-17 AS build
COPY . .
RUN mvn clean package -DskipTests

# Step 2: Run the application (Updated for 2026)
FROM eclipse-temurin:17-jdk-jammy
COPY --from=build /target/inventory-management-1.0.0.jar app.jar

EXPOSE 8080

# Keep your memory optimizations
ENTRYPOINT ["java", "-Xmx300m", "-Xss512k", "-jar", "/app.jar"]