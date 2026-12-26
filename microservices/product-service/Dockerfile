#kutija u kojoj vec postoji JAVA 21
FROM eclipse-temurin:21-jre
#radni folder unutar kutije
WORKDIR /app
#ubaci spakovanu aplikaciju
COPY build/libs/*-SNAPSHOT.jar app.jar
# sta se pokrece kada se kutija upali
ENTRYPOINT ["java", "-jar", "app.jar"]