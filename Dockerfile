FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY calculator/pom.xml calculator/pom.xml
COPY lucky-draw/pom.xml lucky-draw/pom.xml
COPY calculator/src calculator/src
COPY lucky-draw/src lucky-draw/src
RUN mvn -B -pl lucky-draw -am package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /build/lucky-draw/target/*.jar app.jar
EXPOSE 9099
ENTRYPOINT ["java", "-jar", "app.jar"]
