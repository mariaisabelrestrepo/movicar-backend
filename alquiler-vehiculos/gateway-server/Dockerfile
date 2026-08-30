FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven && mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/gateway-server-1.0.0.jar gateway-server.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "gateway-server.jar"]
