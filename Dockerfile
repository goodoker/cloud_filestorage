FROM openjdk:17-jdk-slim

EXPOSE 8080

RUN mkdir -p /app/logs

COPY target/cloud_filestorage-0.0.1-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar","app.jar"]

CMD ["--logging.file.name=/app/logs/application.log", "--logging.level.root=INFO"]