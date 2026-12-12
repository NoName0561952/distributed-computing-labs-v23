# Этап 1: Сборка
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Копируем только файлы текущего модуля
COPY pom.xml .
COPY src ./src

# Собираем проект (Maven сам подтянет родительский POM, если он доступен, но здесь его нет)
RUN mvn clean package -DskipTests

# Этап 2: Запуск
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/employee-service-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]