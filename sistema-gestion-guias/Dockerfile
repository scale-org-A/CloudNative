# Multi-stage Dockerfile para proyecto Spring Boot con Java 21
FROM maven:3.9.8-eclipse-temurin-21-alpine AS builder
WORKDIR /workspace

# Copia dependencias y código fuente
COPY pom.xml .
COPY src ./src

# Compila el proyecto y genera el JAR ejecutable
RUN mvn -B clean package -DskipTests

# Runtime más ligero
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copia el JAR generado desde la etapa de build
COPY --from=builder /workspace/target/*.jar app.jar

# Puerto de la aplicación Spring Boot
EXPOSE 8080

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app.jar"]
