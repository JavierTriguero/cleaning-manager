# Etapa de build: usa la imagen oficial de Maven, asi que no hace falta tener Maven
# instalado en la maquina para producir el jar.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Copiar solo el pom primero hace que la capa de dependencias se reutilice mientras
# el pom no cambie, aunque cambie el codigo.
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# Etapa final: solo el JRE y el jar.
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /build/target/*.jar app.jar

EXPOSE 8080
ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
