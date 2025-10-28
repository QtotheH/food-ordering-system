# ---------- Build stage ----------
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /build

# Sao chép POM cha và các POM con (để cache dependency)
COPY order-service/pom.xml                                   order-service/pom.xml
COPY order-service/order-domain/pom.xml                      order-service/order-domain/pom.xml
COPY order-service/order-domain/order-application-service/pom.xml  order-service/order-domain/order-application-service/pom.xml
COPY order-service/order-domain/order-domain-core/pom.xml          order-service/order-domain/order-domain-core/pom.xml
COPY order-service/order-dataaccess/pom.xml                  order-service/order-dataaccess/pom.xml
COPY order-service/order-messaging/pom.xml                   order-service/order-messaging/pom.xml
COPY order-service/order-container/pom.xml                   order-service/order-container/pom.xml

# Tải dependency trước (tận dụng cache)
RUN mvn -q -DskipTests dependency:go-offline

# Copy toàn bộ source (vì build context là '.')
COPY . .

# Build module container và các module phụ thuộc
RUN mvn -q -DskipTests -pl order-service/order-container -am package

# ---------- Runtime stage ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy fat-jar đã build
COPY --from=builder /build/order-service/order-container/target/order-container-1.0-SNAPSHOT.jar /app/app.jar

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
