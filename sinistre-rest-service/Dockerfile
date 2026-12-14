FROM amazoncorretto:17
LABEL version="1.0"
EXPOSE 8082
WORKDIR /app
COPY target/sinistre-rest-service.jar /app/app.jar
ENTRYPOINT ["java","-jar","app.jar"]
