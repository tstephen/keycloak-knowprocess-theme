FROM busybox:1.38.0

ARG JAR_FILE=target/knowprocess-theme-2.0.0.jar

LABEL org.opencontainers.image.title="KnowProcess Keycloak themes" \
      org.opencontainers.image.description="Theme sidecar JAR for Keycloak 26.8" \
      dev.knowprocess.keycloak.version="26.8"

COPY ${JAR_FILE} /knowprocess-theme/
