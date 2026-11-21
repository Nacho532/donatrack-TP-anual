# Imagen de authentication-service. Se construye desde la raíz del repositorio (necesita el pom padre y common-lib):
#   docker build -f authentication-service/Dockerfile -t donatrack/authentication-service .
# El docker-compose de deploy/ ya la construye con este contexto.

# ---------- Etapa 1: compilación con Maven ----------
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
# -pl: solo este servicio; -am: también sus dependencias (common-lib); maven.test.skip: no compila ni corre los tests
RUN mvn -q -B clean package -pl authentication-service -am -Dmaven.test.skip=true

# ---------- Etapa 2: imagen final, solo el JRE y el JAR ----------
FROM eclipse-temurin:21-jre
# curl para el HEALTHCHECK
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /app/authentication-service/target/*.jar app.jar
# Sin privilegios de root
RUN useradd --system --create-home donatrack && mkdir -p /app/data && chown -R donatrack /app
USER donatrack
EXPOSE 8096
# Si el servicio deja de responder, Docker lo marca "unhealthy" y autoheal lo reinicia (ver deploy/docker-compose.yml)
HEALTHCHECK --interval=15s --timeout=3s --start-period=90s --retries=4 \
  CMD curl -fs http://localhost:8096/actuator/health/liveness || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
