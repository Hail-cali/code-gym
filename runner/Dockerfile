FROM eclipse-temurin:21-jdk-jammy
ARG KOTLIN_VERSION=2.1.21
RUN apt-get update && apt-get install -y --no-install-recommends curl unzip \
    && curl -fsSL "https://github.com/JetBrains/kotlin/releases/download/v${KOTLIN_VERSION}/kotlin-compiler-${KOTLIN_VERSION}.zip" -o /tmp/kotlin.zip \
    && unzip -q /tmp/kotlin.zip -d /opt && rm /tmp/kotlin.zip && rm -rf /var/lib/apt/lists/*
ENV PATH="/opt/kotlinc/bin:${PATH}"
COPY run.sh /usr/local/bin/gym-run
RUN chmod 755 /usr/local/bin/gym-run
USER 65532:65532
ENTRYPOINT ["/usr/local/bin/gym-run"]
