FROM amazoncorretto:17
LABEL version="1.0"
EXPOSE 8083
WORKDIR /app
COPY target/dashboard-graphql-service.jar /app/app.jar
ENTRYPOINT ["java","-jar","app.jar"]
