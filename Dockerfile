# build stage using Maven + JDK
FROM maven:3.9.6-eclipse-temurin-21 AS builder

# keeping workdir simple
WORKDIR /app

# copy pom
COPY pom.xml .
RUN mvn -q dependency:go-offline

# copy the actual source files
COPY src ./src

# packaging the application
RUN mvn -q clean package


# runtime stage
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/target/authservice-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

# simple entrypoint
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
