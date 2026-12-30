FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY amway-calculator/pom.xml amway-calculator/pom.xml
COPY amway-luckydraw/pom.xml amway-luckydraw/pom.xml
COPY amway-calculator/src amway-calculator/src
COPY amway-luckydraw/src amway-luckydraw/src
RUN mvn -B -pl amway-luckydraw -am package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /build/amway-luckydraw/target/*.jar app.jar
EXPOSE 9099
ENTRYPOINT ["java", "-jar", "app.jar"]
