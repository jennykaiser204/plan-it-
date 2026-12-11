FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle build.gradle ./
COPY gradle/ gradle/
COPY src/main/ src/main/
RUN sh ./gradlew --no-daemon bootJar

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/build/libs/*.jar app.jar
COPY database/seed.sql /app/seed.sql
USER 10001:10001
ENTRYPOINT ["java", "-jar", "app.jar"]
