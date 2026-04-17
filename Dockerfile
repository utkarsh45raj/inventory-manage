# Step 1: Build the application using Maven
FROM maven:3.8.5-openjdk-17 AS build
COPY . .
RUN mvn clean package -DskipTests

# Step 2: Run the application
FROM openjdk:17-jdk-slim
# Copy the jar from the build stage to the production image
COPY --from=build /target/inventory-management-1.0.0.jar app.jar

# Expose the port (Render will override this with its own $PORT)
EXPOSE 8080

# Run the jar with memory optimizations for free tier
ENTRYPOINT ["java", "-Xmx300m", "-Xss512k", "-jar", "/app.jar"]