FROM eclipse-temurin:26-jdk AS build
WORKDIR /workspace
COPY gradlew build.gradle settings.gradle ./
COPY gradle ./gradle
COPY src ./src
RUN chmod +x gradlew && ./gradlew --no-daemon bootJar && cp build/libs/*.jar /workspace/app.jar

FROM eclipse-temurin:26-jdk
WORKDIR /app
RUN mkdir -p /app/data && chown 10001:10001 /app/data
COPY --from=build /workspace/app.jar /app/app.jar
USER 10001:10001
CMD ["sh", "-c", "exec java -jar /app/app.jar --server.port=${PORT:-${SERVER_PORT:-8082}}"]
