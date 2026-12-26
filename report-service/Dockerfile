
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app


COPY pom.xml .
COPY parallel-sort/pom.xml parallel-sort/
COPY report-service/pom.xml report-service/


COPY report-service/src report-service/src


RUN mvn -pl report-service clean package -DskipTests


FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/report-service/target/report-service-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
