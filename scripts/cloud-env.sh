tools=/workspace/kg-tools
export JAVA_HOME=$tools/jdk GRADLE_USER_HOME=$tools/cache
export PATH="$JAVA_HOME/bin:$tools/gradle-8.14.3/bin:$tools/kotlinc/bin:$PATH"
export GRADLE_OPTS="-Djavax.net.ssl.trustStore=/etc/ssl/certs/java/cacerts"
if [[ -n ${HTTPS_PROXY:-} ]]; then
  proxy=${HTTPS_PROXY#*://}
  proxy=${proxy%/}
  export GRADLE_OPTS="$GRADLE_OPTS -Dhttps.proxyHost=${proxy%:*} -Dhttps.proxyPort=${proxy##*:}"
fi
