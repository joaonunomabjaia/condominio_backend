FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY build/libs/openc_backend-0.1-all.jar app.jar

EXPOSE 8097

CMD ["java", "-jar", "app.jar"]
