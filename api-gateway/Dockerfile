FROM amazoncorretto:17
LABEL version="1.0"
EXPOSE 8888
WORKDIR /app
COPY target/api-gateway.jar /app/app.jar
ENTRYPOINT ["java","-jar","app.jar"]
