FROM maven:3.9.9-eclipse-temurin-17-alpine

WORKDIR /app

ADD . .

RUN mvn clean install -DskipTests

EXPOSE 8080

CMD ["java", "-jar", "/app/target/demo-0.0.1-SNAPSHOT.jar"]