# Build multi-etapa: compila el JAR con el Maven Wrapper y lo ejecuta con un JRE 21.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN sh ./mvnw -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/loyaltyaccess-0.0.1-SNAPSHOT.jar app.jar
# Render asigna el puerto en la variable PORT; application.properties ya la usa.
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
