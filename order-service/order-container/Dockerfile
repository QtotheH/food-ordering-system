# syntax=docker/dockerfile:1.6
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /build

# 0) CÀI PARENT vào ~/.m2 để các module con resolve parent OK
COPY pom.xml pom.xml
RUN mvn -q -N -f pom.xml install

# 1) CÀI common (vì các service phụ thuộc)
COPY common/ common/
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f common/pom.xml install

# 2) Cài order service
COPY order-service/pom.xml order-service/pom.xml
COPY order-service/order-container/pom.xml order-service/order-container/pom.xml
COPY order-service/order-dataaccess/pom.xml order-service/order-dataaccess/pom.xml
COPY order-service/order-domain/pom.xml order-service/order-domain/pom.xml
COPY order-service/order-domain/order-application-service/pom.xml order-service/order-domain/order-application-service/pom.xml
COPY order-service/order-domain/order-domain-core/pom.xml order-service/order-domain/order-domain-core/pom.xml
COPY order-service/order-messaging/pom.xml order-service/order-messaging/pom.xml

# 3) Copy toàn bộ và build module container
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests \
    -Dmaven.wagon.http.retryHandler.count=5 \
    -Dmaven.wagon.httpconnectionManager.ttlSeconds=60 \
    -f order-service/pom.xml -pl order-container -am package

# ---------- Runtime ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=builder /build/order-service/order-container/target/order-container-1.0-SNAPSHOT.jar /app/app.jar

EXPOSE 8081

# 👇 Thêm dòng này để kích hoạt profile docker
ENV SPRING_PROFILES_ACTIVE=docker

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
