FROM amazoncorretto:17
LABEL version="1.0"
EXPOSE 8085
WORKDIR /app
COPY target/auth-service.jar /app/app.jar
ENTRYPOINT ["java","-jar","app.jar"]
