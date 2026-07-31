# ---- Build stage ----
FROM eclipse-temurin:25-jdk-alpine AS builder

# Instalar Maven (mvnw tem CRLF do Windows e não funciona no Alpine)
RUN apk add --no-cache maven

WORKDIR /build

# Copiar apenas o pom primeiro para cachear dependências
COPY pom.xml ./

# Baixar dependências (camada cacheável)
RUN mvn dependency:go-offline -q || true

# Copiar código-fonte e compilar
COPY src src
RUN mvn package -DskipTests -q

# ---- Runtime stage ----
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

# Usuário não-root para segurança
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copiar apenas o JAR compilado
COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8080

USER appuser

ENTRYPOINT ["java", "-jar", "app.jar"]
