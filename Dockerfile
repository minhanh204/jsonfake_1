# Giai đoạn build: Sử dụng Maven 3.8.5 với JDK 17
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Build ra file jar và bỏ qua chạy test
RUN mvn clean package -DskipTests

# Giai đoạn chạy: Thay thế openjdk bằng eclipse-temurin (ổn định hơn)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# Copy file jar từ giai đoạn build sang
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]