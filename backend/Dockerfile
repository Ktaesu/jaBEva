# Build context: REPO ROOT  ->  docker build -f backend/Dockerfile -t quiz-backend .
FROM eclipse-temurin:25-jdk AS build
WORKDIR /src/backend
COPY backend/gradlew backend/settings.gradle backend/build.gradle ./
COPY backend/gradle ./gradle
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew
# Warm the dependency/wrapper cache in its own layer
RUN ./gradlew --no-daemon dependencies > /dev/null 2>&1 || true
COPY backend/src ./src
RUN ./gradlew --no-daemon bootJar -x test

FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S app && adduser -S -G app app
WORKDIR /app
COPY --from=build /src/backend/build/libs/*.jar /app/app.jar
COPY content /app/content
ENV CONTENT_ROOT=/app/content \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -Xss512k"
USER app
EXPOSE 8080
# PORT (set by Render) is mapped to server.port in application.properties; default 8080.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
