FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/recommendation_service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8084

HEALTHCHECK --interval=15s --timeout=5s --retries=5 --start-period=30s \
  CMD wget -qO- http://localhost:8084/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
