FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY . .
RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN apk add --no-cache netcat-openbsd \
    && addgroup -S spring \
    && adduser -S spring -G spring
COPY --from=builder /app/build/libs/*.jar app.jar
COPY docker-entrypoint.sh /app/docker-entrypoint.sh
RUN chmod 755 /app/docker-entrypoint.sh \
    && chown -R spring:spring /app
USER spring:spring
EXPOSE 8080
ENTRYPOINT ["/app/docker-entrypoint.sh"]
