FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app

COPY gradlew gradlew.bat settings.gradle ./
COPY gradle/ ./gradle/
COPY resource-service/build.gradle resource-service/
COPY song-service/build.gradle song-service/
COPY eureka-server/build.gradle eureka-server/
COPY api-gateway/build.gradle api-gateway/

RUN ./gradlew :resource-service:dependencies --no-daemon

COPY resource-service/src/ resource-service/src/
RUN ./gradlew :resource-service:assemble --no-daemon -x test

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/resource-service/build/libs/*.jar app.jar
EXPOSE 8081
CMD ["java", "-jar", "app.jar"]
