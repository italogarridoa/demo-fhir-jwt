# State 1: Build the application
FROM eclipse-temurin:21-jdk AS builder

# Set the working directory
WORKDIR /app

# Copy the application code
COPY . .
# Build the application (Requeries Maven or Gradle)
RUN ./mvnw clean package -DskipTests

# State 2: Run the application
FROM eclipse-temurin:21-jre

# Set the working directory
WORKDIR /app

# Copy the JAR file from builder stage
COPY --from=builder /app/target/*.jar app.jar

# Expose the port the app will run on
EXPOSE 8080

# Command run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

