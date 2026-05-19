FROM eclipse-temurin:17-jre-alpine

RUN apk add --no-cache wget

WORKDIR /app

COPY target/eureka_service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE ${EUREKA_SERVER_PORT:-8761}

HEALTHCHECK --interval=15s --timeout=5s --retries=5 --start-period=30s \
  CMD wget -qO- http://localhost:${EUREKA_SERVER_PORT:-8761}/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
