# ---------- Stage 1: Build ----------
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /build

# Copy root pom.xml (parent của mọi module)
COPY pom.xml .

# Cài parent POM để Maven nhận diện project
RUN mvn -q -N -f pom.xml install

# Copy các pom.xml của module để cache dependency trước
COPY common/pom.xml common/pom.xml
COPY order-service/pom.xml order-service/pom.xml
COPY order-service/order-domain/pom.xml order-service/order-domain/pom.xml
COPY order-service/order-domain/order-domain-core/pom.xml order-service/order-domain/order-domain-core/pom.xml
COPY order-service/order-domain/order-application-service/pom.xml order-service/order-domain/order-application-service/pom.xml
COPY order-service/order-dataaccess/pom.xml order-service/order-dataaccess/pom.xml
COPY order-service/order-messaging/pom.xml order-service/order-messaging/pom.xml
COPY order-service/order-container/pom.xml order-service/order-container/pom.xml

# Tải toàn bộ dependencies về cache (để build sau nhanh hơn)
#RUN --mount=type=cache,target=/root/.m2 \
#    mvn -q -f order-service/order-container/pom.xml dependency:go-offline -DskipTests

# Copy toàn bộ source code (lúc này Maven đã cache đủ)
COPY . .

# Build toàn bộ dự án và install module common trước
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -DskipTests -pl order-service/order-container -am -f pom.xml clean package

# ---------- Stage 2: Runtime ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# Tạo user không root để chạy an toàn
RUN useradd -r -u 1001 spring && chown -R spring:spring /app
USER spring

# Copy fat jar (Spring Boot)
COPY --from=builder /build/order-service/order-container/target/*.jar /app/app.jar

# Cho phép truyền JVM flags & profile
ENV JAVA_OPTS=""
ENV SPRING_PROFILES_ACTIVE=docker

EXPOSE 8080
ENTRYPOINT ["bash","-lc","exec java $JAVA_OPTS -jar /app/app.jar"]
