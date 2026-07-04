FROM eclipse-temurin:21-jre

WORKDIR /app
COPY build/libs/ems-server-0.0.1-SNAPSHOT.jar /app/ems-server.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/ems-server.jar"]
