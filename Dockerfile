# Build the verified executable JAR with Java 21 before building this image.
FROM eclipse-temurin:21-jre-jammy
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --gid 10001 sums \
    && useradd --uid 10001 --gid sums --no-create-home --shell /usr/sbin/nologin sums \
    && mkdir -p /app/uploads \
    && chown -R sums:sums /app
WORKDIR /app
COPY --chown=sums:sums target/smart-university-system-0.0.1-SNAPSHOT.jar /app/app.jar
ENV SPRING_PROFILES_ACTIVE=prod SERVER_PORT=8080 STORAGE_LOCATION=/app/uploads TZ=Asia/Phnom_Penh
USER sums:sums
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=90s --retries=3 \
    CMD curl --fail --silent --max-time 3 "http://127.0.0.1:${SERVER_PORT}/health/ready" || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-Duser.timezone=Asia/Phnom_Penh", "-jar", "/app/app.jar"]
