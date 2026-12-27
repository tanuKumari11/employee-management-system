# Step 1: build the jar
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q package -DskipTests

# Step 2: a smaller image with only Java and the jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/roleflow-1.0.0.jar app.jar
# Practice run during the build: Java saves the classes it loaded, so the real start is much faster.
# It uses the in-memory database and stops by itself.
RUN java -Djarmode=tools -jar app.jar extract --destination run \
 && cd run \
 && java -XX:ArchiveClassesAtExit=app.jsa -XX:+UseSerialGC -Dspring.context.exit=onRefresh -jar app.jar
WORKDIR /app/run
USER nobody
EXPOSE 8080
# Render's free server has 512 MB, so keep the heap well below that.
# TieredStopAtLevel=1 starts faster and is enough for a small demo.
CMD ["java", "-XX:SharedArchiveFile=app.jsa", "-XX:TieredStopAtLevel=1", "-XX:+UseSerialGC", "-Xmx280m", "-jar", "app.jar"]
