FROM eclipse-temurin:21-jdk-jammy
ARG KOTLIN_VERSION=2.1.21
RUN --mount=type=secret,id=ca,target=/tmp/ca.pem apt-get update && apt-get install -y --no-install-recommends curl unzip \
    && curl --cacert "$(if test -f /tmp/ca.pem; then echo /tmp/ca.pem; else echo /etc/ssl/certs/ca-certificates.crt; fi)" -fsSL "https://github.com/JetBrains/kotlin/releases/download/v${KOTLIN_VERSION}/kotlin-compiler-${KOTLIN_VERSION}.zip" -o /tmp/kotlin.zip \
    && echo "1ba08a8b45da99339a0601134cc037b54cf85e9bc0edbe76dcbd27c2d684a977  /tmp/kotlin.zip" | sha256sum -c - && unzip -q /tmp/kotlin.zip -d /opt && rm /tmp/kotlin.zip && rm -rf /var/lib/apt/lists/*
ENV PATH="/opt/kotlinc/bin:${PATH}"
COPY run.sh /usr/local/bin/gym-run
RUN chmod 755 /usr/local/bin/gym-run
USER 65532:65532
ENTRYPOINT ["/usr/local/bin/gym-run"]
