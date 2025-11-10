FROM eclipse-temurin:21-jre
WORKDIR /app

# copia el jar ya construido
COPY orders-api/target/orders-api-*.jar app.jar

# puerto interno del orders-service (el de application.properties)
EXPOSE 8082

ENTRYPOINT ["java","-jar","/app/app.jar"]
