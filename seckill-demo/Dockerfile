# =====================================================================
# 多阶段构建：先编译，再只把可运行 jar 装进精简镜像（镜像体积更小）
# =====================================================================

# ---------- 阶段1：构建 ----------
FROM maven:3.8-openjdk-11 AS build
WORKDIR /app
# 先只拷 pom.xml，利用 Docker 缓存：依赖没变就不会重新下载
COPY pom.xml .
RUN mvn -B dependency:go-offline
# 再拷源码并打包
COPY src ./src
RUN mvn -B -DskipTests package

# ---------- 阶段2：运行 ----------
FROM openjdk:11-jre-slim
WORKDIR /app
# 从构建阶段把 jar 拷过来
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
# 启动（数据库/Redis 等配置通过环境变量注入，见 docker-compose.yml）
ENTRYPOINT ["java", "-jar", "app.jar"]
