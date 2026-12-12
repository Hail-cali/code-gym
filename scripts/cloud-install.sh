#!/usr/bin/env bash
set -euo pipefail
cd /workspace/code-gym
source scripts/cloud-env.sh
mkdir -p "$tools"
if [[ ! -x $JAVA_HOME/bin/javac ]]; then
  cid=$(docker create gradle:8.14.3-jdk21)
  docker cp "$cid:/opt/java/openjdk" "$JAVA_HOME"
  docker rm -v "$cid"
fi
install_zip() {
  local archive="$tools/${1##*/}"
  if [[ ! -f $archive ]]; then
    curl -fsSL "$1" -o "$archive.part"
    mv "$archive.part" "$archive"
  fi
  echo "$2  $archive" | sha256sum -c -
  if [[ ! -x $tools/$3 ]]; then unzip -qo "$archive" -d "$tools"; fi
}
install_zip https://services.gradle.org/distributions/gradle-8.14.3-bin.zip bd71102213493060956ec229d946beee57158dbd89d0e62b91bca0fa2c5f3531 gradle-8.14.3/bin/gradle
install_zip https://github.com/JetBrains/kotlin/releases/download/v2.1.21/kotlin-compiler-2.1.21.zip 1ba08a8b45da99339a0601134cc037b54cf85e9bc0edbe76dcbd27c2d684a977 kotlinc/bin/kotlinc
docker build --secret id=ca,src=/etc/ssl/certs/ca-certificates.crt -t kotlin-gym-runner:0.1 runner
gradle -p backend --max-workers=3 test bootJar
npm --prefix frontend ci --cache /tmp/kg-npm --no-audit --no-fund
npm --prefix frontend run build
