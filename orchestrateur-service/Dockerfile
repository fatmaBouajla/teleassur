FROM amazoncorretto:17
LABEL version="1.0"
EXPOSE 8084
WORKDIR /app
COPY target/orchestrateur-service.jar /app/app.jar
ENTRYPOINT ["java","-jar","app.jar"]
