# ---------- Stage 1: Build ----------
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /build

# Copy root pom.xml (parent của mọi module)
COPY pom.xml .

# Cài parent POM để Maven nhận diện project
RUN mvn -q -N -f pom.xml install

# Copy các pom.xml của module để cache dependency trước
COPY common/pom.xml common/pom.xml
COPY restaurant-service/pom.xml restaurant-service/pom.xml
COPY restaurant-service/restaurant-domain/pom.xml restaurant-service/restaurant-domain/pom.xml
COPY restaurant-service/restaurant-domain/restaurant-domain-core/pom.xml restaurant-service/restaurant-domain/restaurant-domain-core/pom.xml
COPY restaurant-service/restaurant-domain/restaurant-application-service/pom.xml restaurant-service/restaurant-domain/restaurant-application-service/pom.xml
COPY restaurant-service/restaurant-dataaccess/pom.xml restaurant-service/restaurant-dataaccess/pom.xml
COPY restaurant-service/restaurant-messaging/pom.xml restaurant-service/restaurant-messaging/pom.xml
COPY restaurant-service/restaurant-container/pom.xml restaurant-service/restaurant-container/pom.xml

# Tải toàn bộ dependencies về cache (để build sau nhanh hơn)
#RUN --mount=type=cache,target=/root/.m2 \
#    mvn -q -f restaurant-service/restaurant-container/pom.xml dependency:go-offline -DskipTests

# Copy toàn bộ source code (lúc này Maven đã cache đủ)
COPY . .

# Build toàn bộ dự án và install module common trước
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -DskipTests -pl restaurant-service/restaurant-container -am -f pom.xml clean package

# ---------- Stage 2: Runtime ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# Tạo user không root để chạy an toàn
RUN useradd -r -u 1001 spring && chown -R spring:spring /app
USER spring

# Copy fat jar (Spring Boot)
COPY --from=builder /build/restaurant-service/restaurant-container/target/*.jar /app/app.jar

# Cho phép truyền JVM flags & profile
ENV JAVA_OPTS=""
ENV SPRING_PROFILES_ACTIVE=docker

EXPOSE 8080
ENTRYPOINT ["bash","-lc","exec java $JAVA_OPTS -jar /app/app.jar"]
