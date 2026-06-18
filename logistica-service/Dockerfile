# ==========================
# Etapa 1: Build de Maven
# ==========================
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

# Nombre del directorio físico del servicio de logística
ARG SERVICE_NAME=logistica-service

# Copiar todo el contexto (incluyendo common-lib si la usas)
COPY . .

# Compilar el proyecto (sin tests)
# -pl: Solo tu servicio de logística
# -am: También sus dependencias
RUN mvn clean package -pl ${SERVICE_NAME} -am -DskipTests

# ==========================
# Etapa 2: Imagen final (solo el JAR)
# ==========================
FROM eclipse-temurin:21-jre
WORKDIR /app

# Nombre del directorio físico del servicio
ARG SERVICE_NAME=logistica-service

# Copiar el JAR compilado desde la etapa anterior
COPY --from=builder /app/${SERVICE_NAME}/target/*.jar app.jar

# Ajusta este puerto al que defina tu logistica-service en su application.properties
EXPOSE 8083 

ENTRYPOINT ["java", "-jar", "app.jar"]
