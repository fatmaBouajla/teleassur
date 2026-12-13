FROM amazoncorretto:17
LABEL version="1.0"
EXPOSE 8081
WORKDIR /app
COPY target/contrat-soap-service.jar /app/app.jar
ENTRYPOINT ["java","-jar","app.jar"]
