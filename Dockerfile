FROM maven:3.10.2-eclipse-temurin-25-noble@sha256:683ef25a79a554853a86074418a2c9873edf9feebfca6d305baaddce3f22d42a AS build
WORKDIR /workspace
COPY backend/pom.xml .
COPY backend/src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp verify

FROM eclipse-temurin:25.0.5.1_2-jre-noble@sha256:22979b66470fe2b26bfe2716793388ddcc131cc6965772f1d0383c8154138fdd
WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
COPY --from=build /workspace/target/*.jar app.jar
EXPOSE 8095
HEALTHCHECK --interval=10s --timeout=3s --start-period=25s --retries=8 CMD curl --fail --silent http://127.0.0.1:8095/actuator/health >/dev/null || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]

LABEL org.opencontainers.image.source="https://github.com/human-centered-computing/nextlog" \
      org.nextlife.source.kind="independent-product"

