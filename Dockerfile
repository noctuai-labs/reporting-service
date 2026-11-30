FROM ubuntu:22.04
LABEL org.opencontainers.image.licenses="AGPL-3.0-only"
# using ubuntu image temporarily, as openjdk21 is still in testing state in debian repository

RUN apt update -y && apt upgrade -y && apt install -y openjdk-21-jre-headless

WORKDIR /app
COPY build/libs/nct-reporting-service.jar /app
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/nct-reporting-service.jar"]