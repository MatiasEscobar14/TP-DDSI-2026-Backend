# ==========================
# Etapa 1: Build de Maven
# ==========================
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /app

ARG NEW_RELIC_AGENT_VERSION=9.5.0
RUN mvn org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy \
    -Dartifact=com.newrelic.agent.java:newrelic-agent:${NEW_RELIC_AGENT_VERSION} \
    -DoutputDirectory=/opt/newrelic \
    -Dmdep.stripVersion=true

ARG SERVICE_NAME=incentivos-service

# Copiar todo el proyecto Maven
COPY . .

# Compilar solo Incentivos + sus dependencias
RUN mvn clean package -pl ${SERVICE_NAME} -am -Dmaven.test.skip=true


# ==========================
# Etapa 2: Imagen final
# ==========================
FROM eclipse-temurin:21-jre

WORKDIR /app

ARG SERVICE_NAME=incentivos-service

COPY --from=builder /app/${SERVICE_NAME}/target/*.jar app.jar
COPY --from=builder /opt/newrelic/newrelic-agent.jar /app/newrelic/newrelic.jar

EXPOSE 8082

ENTRYPOINT ["java", "-javaagent:/app/newrelic/newrelic.jar", "-jar", "app.jar"]
