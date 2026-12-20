FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -B -ntp -pl config-server -am package
FROM eclipse-temurin:21-jre
RUN apt-get update && apt-get install -y --no-install-recommends git curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /workspace/config-server/target/config-server.jar /app/app.jar
COPY config-repo /config-repo
RUN git -C /config-repo init -b main && git -C /config-repo add . && git -C /config-repo -c user.email=student@local -c user.name=student commit -m "Initial application configuration"
EXPOSE 8888
ENTRYPOINT ["java","-jar","/app/app.jar"]
