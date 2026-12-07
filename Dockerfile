FROM ubuntu:22.04

ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update && apt-get install -y \
    openjdk-17-jdk \
    python3 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY src/ ./src/
COPY tests/ ./tests/

RUN mkdir -p bin && javac -d bin $(find src -name "*.java")

EXPOSE 8080

CMD ["java", "-cp", "bin", "ec.comp.App"]
