FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY redis-patterns-domain/pom.xml redis-patterns-domain/
COPY redis-patterns-application/pom.xml redis-patterns-application/
COPY redis-patterns-infrastructure/pom.xml redis-patterns-infrastructure/
COPY redis-patterns-demo/pom.xml redis-patterns-demo/
RUN mvn -B -pl redis-patterns-demo -am dependency:go-offline

COPY redis-patterns-domain/src redis-patterns-domain/src
COPY redis-patterns-application/src redis-patterns-application/src
COPY redis-patterns-infrastructure/src redis-patterns-infrastructure/src
COPY redis-patterns-demo/src redis-patterns-demo/src
RUN mvn -B -pl redis-patterns-demo -am package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/redis-patterns-demo/target/redis-patterns-demo-*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
