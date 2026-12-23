# Stage 1: Build Java 21 Spring Boot application
FROM maven:3.9-eclipse-temurin-21-alpine AS builder

WORKDIR /app

# Copy POM and download dependencies for cache efficiency
COPY pom.xml ./
RUN mvn dependency:go-offline -B || true

# Copy source code and resources
COPY src ./src

# Build production jar
RUN mvn clean package -DskipTests -B

# Stage 2: Lightweight production JRE runner
FROM eclipse-temurin:21-jre-alpine AS runner

WORKDIR /app

# Create non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup \
    && mkdir -p /app/uploads && chown appuser:appgroup /app/uploads
ENV MEDIA_DIR=/app/uploads

# Copy compiled jar from builder stage
COPY --from=builder /app/target/rentnow-backend-*.jar app.jar

USER appuser

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=20s --retries=3 \
  CMD wget -q -O - http://127.0.0.1:8080/api/health || exit 1

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
