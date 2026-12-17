FROM gradle:9.8.1-jdk17 AS build
WORKDIR /workspace
COPY . .
ARG APP_MODULE
RUN gradle --no-daemon :${APP_MODULE}:bootJar -x test

FROM eclipse-temurin:17-jre
WORKDIR /app
ARG APP_MODULE
COPY --from=build /workspace/${APP_MODULE}/build/libs/${APP_MODULE}-*.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
