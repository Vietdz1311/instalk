# ============================================================
# Stage 1: Build — dùng Maven + JDK 17 để compile & package
# ============================================================
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

# Copy Maven wrapper và pom.xml trước để cache dependencies
COPY mvnw mvnw.cmd ./
COPY .mvn .mvn
COPY pom.xml ./

# Download dependencies (layer được cache nếu pom.xml không đổi)
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copy source code và build
COPY src ./src
RUN ./mvnw package -DskipTests -B

# ============================================================
# Stage 2: Runtime — chỉ cần JRE 17 nhỏ gọn
# ============================================================
FROM eclipse-temurin:17-jre-alpine AS runtime

WORKDIR /app

# Tạo user không phải root để bảo mật
RUN addgroup -S spring && adduser -S spring -G spring

# Copy jar từ stage build
COPY --from=builder /app/target/*.jar app.jar

# Đổi ownership về spring user
RUN chown spring:spring app.jar

USER spring

# Expose port Spring Boot
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

# Chạy app với timezone Việt Nam
ENTRYPOINT ["java", \
  "-Duser.timezone=Asia/Ho_Chi_Minh", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
