# Imagen oficial mantenida (la de openjdk está obsoleta). Para ejecutar basta el JRE, no el JDK completo.
# Se descarga desde ECR Public para no depender de los límites de descarga de Docker Hub.
FROM public.ecr.aws/docker/library/eclipse-temurin:17-jre

WORKDIR /app

# El contenedor no corre como root.
RUN useradd --system --uid 1001 app

# El nombre del jar lo fija bootJar en build.gradle: no depende de la versión del proyecto.
COPY build/libs/person-api.jar app.jar

USER app

EXPOSE 8080

# La JVM ajusta el heap a la memoria del contenedor (la que define la task definition de ECS).
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
