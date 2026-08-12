# ===== Stage 1 构建 =====
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
# 先拷 pom，利用镜像分层缓存依赖
COPY pom.xml .
RUN mvn dependency:go-offline -q
# 再拷源码打包（JDK 23 的 Lombok 参数已在 pom 里，构建镜像内就是 Java 17 环境，无此问题）
COPY src ./src
RUN mvn clean package -DskipTests

# ===== Stage 2 运行 =====
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
ENV TZ=Asia/Shanghai
# alpine 需要装 tzdata 才能识别时区；同时创建非 root 运行用户
RUN apk add --no-cache tzdata && addgroup -S app && adduser -S app -G app
# 只拷 jar，不拷整个 target
COPY --from=builder /app/target/interview-mistake-bank.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx256m", "-jar", "app.jar"]