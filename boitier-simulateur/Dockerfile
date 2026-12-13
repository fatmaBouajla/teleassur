FROM amazoncorretto:17
LABEL version="1.0"
WORKDIR /app
COPY target/boitier-simulateur.jar /app/app.jar
ENTRYPOINT ["java","-jar","app.jar"]
