FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /workspace

COPY grpc-contracts ./grpc-contracts
RUN mvn -q -f grpc-contracts/pom.xml -DskipTests install

COPY product-grpc-service ./product-grpc-service
RUN mvn -q -f product-grpc-service/pom.xml -DskipTests package

FROM eclipse-temurin:25-jdk
WORKDIR /app
COPY --from=build /workspace/product-grpc-service/target/product-grpc-service-1.0.0-exec.jar app.jar

EXPOSE 50053
ENTRYPOINT ["sh","-c","java -Ddynamodb.endpoint=${DYNAMODB_ENDPOINT:-http://localhost:8000} -jar /app/app.jar"]
