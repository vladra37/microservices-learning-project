FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app

COPY gradlew gradlew.bat settings.gradle ./
COPY gradle/ ./gradle/
COPY song-service/build.gradle song-service/
COPY resource-service/build.gradle resource-service/
COPY eureka-server/build.gradle eureka-server/
COPY api-gateway/build.gradle api-gateway/

RUN ./gradlew :song-service:dependencies --no-daemon

COPY song-service/src/ song-service/src/
RUN ./gradlew :song-service:assemble --no-daemon -x test

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/song-service/build/libs/*.jar app.jar
EXPOSE 8082
CMD ["java", "-jar", "app.jar"]
