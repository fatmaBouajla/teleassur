FROM amazoncorretto:17
LABEL version="1.0"
EXPOSE 9090
WORKDIR /app
COPY target/telematique-grpc-service.jar /app/app.jar
ENTRYPOINT ["java","-jar","app.jar"]
