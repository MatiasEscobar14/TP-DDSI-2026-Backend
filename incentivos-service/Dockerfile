# ==========================
# Etapa 1: Build de Maven
# ==========================
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /app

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

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]