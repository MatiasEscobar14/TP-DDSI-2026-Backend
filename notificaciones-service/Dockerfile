# ==========================
# Etapa 1: Build de Maven
# ==========================
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

# Agente APM: misma version que Donaciones e Incentivos, sin secretos en la imagen.
ARG NEW_RELIC_AGENT_VERSION=9.5.0
RUN mvn org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy \
    -Dartifact=com.newrelic.agent.java:newrelic-agent:${NEW_RELIC_AGENT_VERSION} \
    -DoutputDirectory=/opt/newrelic \
    -Dmdep.stripVersion=true

# nombre del directorio físico del servicio,
ARG SERVICE_NAME=notificaciones-service

# Copiar los archivos de configuración de Maven
COPY . .

# Compilar el proyecto (sin tests)
# -pl: Solo tu servicio
# -am: También sus dependencias (common-lib)
RUN mvn clean package -pl ${SERVICE_NAME} -am -Dmaven.test.skip=true


# ==========================
# Etapa 2: Imagen final (solo el JAR)
# ==========================
FROM eclipse-temurin:21-jre
WORKDIR /app

# nombre del directorio físico del servicio,
ARG SERVICE_NAME=notificaciones-service

# Copiar el JAR compilado desde la etapa anterior
COPY --from=builder /app/${SERVICE_NAME}/target/*.jar app.jar
COPY --from=builder /opt/newrelic/newrelic-agent.jar /app/newrelic/newrelic.jar

EXPOSE 8081
ENTRYPOINT ["java", "-javaagent:/app/newrelic/newrelic.jar", "-jar", "app.jar"]
