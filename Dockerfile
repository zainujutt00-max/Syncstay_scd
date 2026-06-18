# SCD Web App — Spring Boot JAR in OpenJDK 17 (no database container)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Build on host: mvn clean package -DskipTests
COPY target/pbl-1.0-SNAPSHOT.jar app.jar
COPY data ./data

EXPOSE 8080
ENV JAVA_OPTS="-Xmx512m"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
