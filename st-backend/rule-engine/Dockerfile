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

COPY --from=build /app/target/rule-engine-1.0.0.jar rule-engine.jar

EXPOSE 8081

ENTRYPOINT ["java","-jar","rule-engine.jar"]
