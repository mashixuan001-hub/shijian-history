# ---- 构建阶段：使用 Maven 编译打包（含已内置的前端静态资源）----
FROM maven:3.9-eclipse-temurin-11 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---- 运行阶段：精简 JRE ----
FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=build /app/target/history-evidence-backend-1.0.0.jar app.jar
ENV SERVER_PORT=10000
EXPOSE 10000
ENTRYPOINT ["java","-Xmx320m","-jar","app.jar"]
