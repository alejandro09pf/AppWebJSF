# Etapa 1: Build con Maven
FROM maven:3.9-eclipse-temurin-11 AS build
WORKDIR /app

# Copiar archivos del proyecto
COPY pom.xml .
COPY src ./src

# Compilar la aplicación
RUN mvn clean package -DskipTests

# Etapa 2: Runtime con Tomcat
FROM tomcat:9.0-jdk11-temurin
WORKDIR /usr/local/tomcat

# Eliminar aplicaciones por defecto de Tomcat
RUN rm -rf webapps/*

# Copiar el WAR generado
COPY --from=build /app/target/carrito-jsf.war webapps/ROOT.war

# Exponer puerto 8080
EXPOSE 8080

# Iniciar Tomcat
CMD ["catalina.sh", "run"]
