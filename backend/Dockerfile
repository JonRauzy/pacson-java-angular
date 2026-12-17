FROM ghcr.io/graalvm/native-image-community:25 AS build
WORKDIR /app

RUN microdnf install -y maven && microdnf clean all

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B -Pnative native:compile -DskipTests

FROM ubuntu:24.04 AS runtime
RUN apt-get update && apt-get install -y --no-install-recommends zlib1g \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /app/target/pacson-backend /app/pacson-backend
EXPOSE 8080
ENTRYPOINT ["/app/pacson-backend"]


