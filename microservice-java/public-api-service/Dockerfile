# ─────────────────────────────────────────
# ETAPA 1 — Build
# ─────────────────────────────────────────
FROM eclipse-temurin:21-jdk-jammy AS builder

WORKDIR /app

# Copiamos primero solo los archivos de Gradle
# para aprovechar el cache de Docker en las dependencias
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Descargamos dependencias — esta capa se cachea
# si build.gradle no cambia
RUN ./gradlew dependencies --no-daemon

# Copiamos el código fuente y compilamos
COPY src src
RUN ./gradlew bootJar --no-daemon -x test

# ─────────────────────────────────────────
# ETAPA 2 — Runtime
# ─────────────────────────────────────────
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Usuario no root — OWASP: principio de menor privilegio
RUN groupadd --system appgroup && \
    useradd --system --gid appgroup appuser

# Copiamos solo el JAR generado en la etapa anterior
COPY --from=builder /app/build/libs/*.jar app.jar

# Propietario del JAR es appuser, no root
RUN chown appuser:appgroup app.jar

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
