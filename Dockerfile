# SyncStay — multi-stage build (Render / Docker Compose / CI)
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline -q
COPY src ./src
RUN mvn -B -DskipTests package -q

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /app/target/pbl-1.0-SNAPSHOT.jar app.jar
COPY data ./data
RUN mkdir -p data && chown -R app:app /app
USER app
EXPOSE 8080
ENV JAVA_OPTS="-Xmx384m"
ENV PORT=8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dserver.port=${PORT} -jar app.jar"]
