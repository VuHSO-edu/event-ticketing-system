FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/eureka_service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE ${EUREKA_SERVER_PORT:-8761}

ENTRYPOINT ["java", "-jar", "app.jar"]
