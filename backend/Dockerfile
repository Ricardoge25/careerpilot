# ---- Stage 1: build the jar with the JDK ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Dependencies first, so Docker caches them while pom.xml does not change
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

COPY src/ src/
RUN ./mvnw -B package -DskipTests
RUN cp target/*.jar app.jar && java -Djarmode=tools -jar app.jar extract --layers --destination extracted

# ---- Stage 2: run with the JRE only ----
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system --no-create-home spring
USER spring

# Ordered from least to most frequently changed
COPY --from=build /app/extracted/dependencies/ ./
COPY --from=build /app/extracted/spring-boot-loader/ ./
COPY --from=build /app/extracted/snapshot-dependencies/ ./
COPY --from=build /app/extracted/application/ ./

# JVM tuned for a 512 MB container (Render Free)
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -XX:+ExitOnOutOfMemoryError"

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

