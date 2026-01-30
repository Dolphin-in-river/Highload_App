# Этап сборки (build stage)
FROM maven:3.9-amazoncorretto-17-alpine AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# -------------------------------------
# Этап исполнения (runtime stage)
FROM openjdk:17-jdk-alpine

WORKDIR /app

COPY --from=build /app/target/iot-controller-1.0.0.jar iot-controller.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "iot-controller.jar"]
