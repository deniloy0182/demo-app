FROM eclipse-temurin:21-jre
COPY target/demo-app-1.0.jar /app.jar
EXPOSE 8080
CMD ["java", "-jar", "/app.jar"]