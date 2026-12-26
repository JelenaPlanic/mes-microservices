# kutija u kojoj već postoji Java 21
FROM eclipse-temurin:21-jre
# radni folder unutar kutije
WORKDIR /app
# ubaci našu spakovanu aplikaciju
COPY build/libs/*-SNAPSHOT.jar app.jar
# šta se pokreće kad se kutija upali
ENTRYPOINT ["java", "-jar", "app.jar"]