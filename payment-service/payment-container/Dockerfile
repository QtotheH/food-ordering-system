# syntax=docker/dockerfile:1.6
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /build

# ------------------------------
# 1️⃣ Copy toàn bộ source để Maven có parent + common + các module
# ------------------------------
COPY . .

# ------------------------------
# 2️⃣ Cài parent và module common (install toàn project vào local Maven repo)
# ------------------------------
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests install -f pom.xml

# ------------------------------
# 3️⃣ Build module container của payment-service
# ------------------------------
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests \
    -Dmaven.wagon.http.retryHandler.count=5 \
    -Dmaven.wagon.httpconnectionManager.ttlSeconds=60 \
    -f payment-service/pom.xml -pl payment-container -am package

# ------------------------------
# 4️⃣ Runtime image
# ------------------------------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /build/payment-service/payment-container/target/payment-container-1.0-SNAPSHOT.jar /app/app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
