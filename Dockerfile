# Etapa 1: Compilación interna del proyecto
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copiar el archivo de configuración de dependencias
COPY pom.xml .

# Descargar dependencias para aprovechar la caché de capas de Docker
RUN mvn dependency:go-offline -B

# Copiar el código fuente y compilar el archivo .jar ejecutable (saltando los tests por ahora)
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: Entorno de ejecución ligero
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copiar únicamente el archivo .jar generado en la etapa anterior
COPY --from=build /app/target/*.jar app.jar

# Exponer el puerto por el que escucha Spring Boot
EXPOSE 8080

# Comando para arrancar la aplicación dentro del contenedor
ENTRYPOINT ["java", "-jar", "app.jar"]