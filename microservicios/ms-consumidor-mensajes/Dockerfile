FROM eclipse-temurin:22-jdk AS buildstage 

RUN apt-get update && apt-get install -y maven

WORKDIR /app

COPY pom.xml .
COPY src /app/src
RUN mvn clean package

FROM eclipse-temurin:22-jdk

COPY --from=buildstage /app/target/ms-consumidor-mensajes-1.0.0.jar /app/app.jar

ENV SPRING_APPLICATION_NAME=ms-consumidor-mensajes
ENV SERVER_PORT=8081
ENV RABBITMQ_HOST=localhost
ENV RABBITMQ_PORT=5672
ENV RABBITMQ_USERNAME=guest
ENV RABBITMQ_PASSWORD=guest
ENV REDIS_HOST=localhost
ENV REDIS_PORT=6379
ENV REDIS_PASSWORD=

EXPOSE 8081

CMD ["java", "-jar", "/app/app.jar"]