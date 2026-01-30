# Этап сборки (build stage)
FROM maven:3.9-amazoncorretto-17-alpine AS build
WORKDIR /app

# Копируем сначала POM (для зависимости), затем исходники
COPY pom.xml .
COPY src ./src

# Сборка jar
RUN mvn clean package -DskipTests

# -------------------------------------
# Этап исполнения (runtime stage)
FROM openjdk:17-jdk-alpine

WORKDIR /app

# Копируем готовый jar из build-stage
COPY --from=build /app/target/data-simulator-1.0.0.jar data-simulator.jar

# Открываем порт 8082 (не обязательно - если вам нужно)
EXPOSE 8082

# Запускаем приложение
ENTRYPOINT ["java", "-jar", "data-simulator.jar"]
