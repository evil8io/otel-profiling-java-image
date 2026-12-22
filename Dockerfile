FROM busybox:1.38.0@sha256:850f8d5ddea5167d5818f023fbbf809d9dcffc9d3c844e597e26b27b401ab7d5

ARG EXTENSION_VERSION=v2.2.0
ARG EXTENSION_SHA256=b2b4775811bcbabfbf4d5f65f896514d3e178825589998c6f9b574600c9eb612

LABEL org.opencontainers.image.vendor="Evil8 B.V."
LABEL org.opencontainers.image.source="https://github.com/evil8io/otel-profiling-java-image"
LABEL org.opencontainers.image.version="${EXTENSION_VERSION}"

# ADD also applies --chmod to a directory that it creates, so create the directory first.
WORKDIR /extensions

ADD --chmod=0644 --checksum=sha256:${EXTENSION_SHA256} \
  https://github.com/grafana/otel-profiling-java/releases/download/${EXTENSION_VERSION}/pyroscope-otel-javaagent-extension.jar \
  ./

COPY LICENSE /licenses/LICENSE
