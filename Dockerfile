FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY parallel-sort/pom.xml parallel-sort/
COPY parallel-sort/src parallel-sort/src
COPY employee-service/pom.xml employee-service/
COPY employee-service/src employee-service/src
COPY report-service/pom.xml report-service/
COPY report-service/src report-service/src
COPY gateway-service/pom.xml gateway-service/
COPY gateway-service/src gateway-service/src
COPY file-storage-service/pom.xml file-storage-service/
COPY file-storage-service/src file-storage-service/src
COPY eureka-server/pom.xml eureka-server/
COPY eureka-server/src eureka-server/src
RUN mvn -pl employee-service -am clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/employee-service/target/employee-service-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.config.location=classpath:/application.yml"]
