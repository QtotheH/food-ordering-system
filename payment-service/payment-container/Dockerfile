# ---------- Build stage ----------
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /build

# Sao chép POM cha và các POM con (cache dependency)
COPY payment-service/pom.xml                                   payment-service/pom.xml
COPY payment-service/payment-domain/pom.xml                    payment-service/payment-domain/pom.xml
COPY payment-service/payment-domain/payment-application-service/pom.xml  payment-service/payment-domain/payment-application-service/pom.xml
COPY payment-service/payment-domain/payment-domain-core/pom.xml          payment-service/payment-domain/payment-domain-core/pom.xml
COPY payment-service/payment-dataaccess/pom.xml                payment-service/payment-dataaccess/pom.xml
COPY payment-service/payment-messaging/pom.xml                 payment-service/payment-messaging/pom.xml
COPY payment-service/payment-container/pom.xml                 payment-service/payment-container/pom.xml

# Tải dependency trước (tận dụng cache)
RUN mvn -q -DskipTests dependency:go-offline

# Copy toàn bộ source code (toàn repo, vì context là '.')
COPY . .

# Build module container và các module phụ thuộc
RUN mvn -q -DskipTests -pl payment-service/payment-container -am package

# ---------- Runtime stage ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy fat-jar vừa build
COPY --from=builder /build/payment-service/payment-container/target/payment-container-1.0-SNAPSHOT.jar /app/app.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
