# Estágio 1: compila o projeto com Maven e JDK 25
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

# Estágio 2: imagem final enxuta, só com o JRE
FROM eclipse-temurin:25-jre-alpine
RUN apk add --no-cache tzdata && adduser -D medpro
# O Render roda em UTC; as regras de horário das consultas usam o horário de Brasília
ENV TZ=America/Sao_Paulo
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER medpro
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
