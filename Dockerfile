# Multi-stage Dockerfile for Orphanage Connect
# Stage 1: Build JAR using Maven and OpenJDK 21/adoptium
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /build

# Copy Maven wrapper and POM
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw
# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code and build
COPY src/ ./src/
RUN ./mvnw clean package -DskipTests

# Stage 2: Production Runtime Image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create upload directories
RUN mkdir -p uploads/public uploads/private

# Copy packaged jar from builder stage
COPY --from=builder /build/target/orphanage-connect-*.jar app.jar

# Environment variable defaults
ENV SERVER_PORT=8080
ENV DB_URL=jdbc:mysql://localhost:3306/orphanage_connect?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
ENV DB_USERNAME=root
ENV DB_PASSWORD=root123
ENV UPLOAD_DIR=/app/uploads

EXPOSE 8080

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
