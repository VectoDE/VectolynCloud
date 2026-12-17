# VectolynCloud container image.
#
# Build from the repository root (the build context must contain the whole Gradle project):
#   docker build -f cloud/dist/docker/Dockerfile -t vectolyn-cloud .
#
# The release workflow does not build the jar a second time: it passes the signed VectolynCloud.jar
# of the release as the named build context "jar" (docker buildx build --build-context jar=dist),
# which replaces the stage of the same name below. The jar in the image then has exactly the
# SHA-256 listed in the release's SHA256SUMS.
#
# Needs BuildKit (the default builder since Docker 23) for COPY --chmod and named contexts.
# There is deliberately no "# syntax=" line: it would pull an unpinned frontend image.
#
# Base images are pinned by digest (OpenSSF Scorecard, Pinned-Dependencies); Dependabot updates
# them. Both are Eclipse Temurin on Ubuntu 24.04 (glibc), so the managed MariaDB mode works on
# x86_64. On arm64 the cloud falls back to H2 for managed mode (see docs/cloud/database.md).
#
# The pinned digests below contain JAVA_VERSION=jdk-25.0.5.1+2 on linux/amd64 and linux/arm64
# (verified against the Docker Hub image config on 2026-12-17). That is the out-of-band Temurin
# release fixing CVE-2026-114938 in 25.0.5+8; do not downgrade below it (see issue #376).
# These digests are the 2026-12-16 rebuild of the same Temurin release; they carry the Ubuntu
# glibc fix for CVE-2026-136270 (libc6 2.39-0ubuntu8.13) that the previous digests lacked.

# ---------------------------------------------------------------------------------------------
# Stage 1: build VectolynCloud.jar from source.
FROM eclipse-temurin:25-jdk-noble@sha256:0538ad255ad3893e3598b0b46f0314ae258481d483428c28f0ec3743602ac210 AS build
WORKDIR /src
COPY . .
# --no-daemon: one build, no background process left in the layer.
RUN bash ./gradlew --no-daemon --no-build-cache :cloud:launcher:cloudJar \
    && cp cloud/launcher/build/cloud/VectolynCloud.jar /VectolynCloud.jar

# ---------------------------------------------------------------------------------------------
# Stage 2: only the jar. Replaced by --build-context jar=<folder with VectolynCloud.jar>.
FROM scratch AS jar
COPY --from=build /VectolynCloud.jar /VectolynCloud.jar

# ---------------------------------------------------------------------------------------------
# Stage 3: runtime.
FROM eclipse-temurin:25-jre-noble@sha256:4d4dcd22a86e89648ddee73ca484ae307df38d26c33a7475fe0b0458d2da2c0e AS runtime

ARG VERSION=dev
LABEL org.opencontainers.image.title="VectolynCloud" \
      org.opencontainers.image.description="Run your own Minecraft network: VectolynCloud starts, watches and scales Java and Bedrock servers." \
      org.opencontainers.image.vendor="Vectolyn" \
      org.opencontainers.image.url="https://github.com/VectoDE/VectolynCloud" \
      org.opencontainers.image.source="https://github.com/VectoDE/VectolynCloud" \
      org.opencontainers.image.documentation="https://github.com/VectoDE/VectolynCloud/blob/main/docs/cloud/operations.md" \
      org.opencontainers.image.licenses="GPL-3.0-only" \
      org.opencontainers.image.version="${VERSION}"

# UID and GID 1000. The Ubuntu base image already has a user "ubuntu" with that UID; it is
# replaced by "vectolyn" so that names in logs and "ps" are clear. The home is the volume /data.
RUN if id -u ubuntu >/dev/null 2>&1; then userdel ubuntu; fi \
    && if getent group ubuntu >/dev/null; then groupdel ubuntu; fi \
    && groupadd --gid 1000 vectolyn \
    && useradd --uid 1000 --gid 1000 --home-dir /data --no-create-home --shell /usr/sbin/nologin vectolyn \
    && mkdir -p /opt/vectolyn /data \
    && chown 1000:1000 /data \
    && chmod 0750 /data

COPY --from=jar --chown=root:root --chmod=0644 /VectolynCloud.jar /opt/vectolyn/VectolynCloud.jar
COPY --chown=root:root --chmod=0755 cloud/dist/start.sh /opt/vectolyn/start.sh

# The jar and the start script belong to root and are read-only for the cloud; everything the
# cloud writes (configuration, secrets, servers, JREs, caches, logs) lives in /data.
ENV VECTOLYN_HOME=/data \
    VECTOLYN_JAR=/opt/vectolyn/VectolynCloud.jar \
    VECTOLYN_XMX=512M \
    VECTOLYN_HEALTHCHECK_PORT=7010
WORKDIR /data
VOLUME ["/data"]
USER 1000:1000

# Default ports (all configurable in config/cloud.yml): Java proxy, Bedrock (Geyser: RakNet on UDP and
# NetherNet signaling on TCP 19132, NetherNet WebRTC on UDP 19133),
# legacy proxy for 1.8.8. Publish only the ones you use; the cloud channel (7010) stays inside.
EXPOSE 25565/tcp 19132/udp 19132/tcp 19133/udp 25564/tcp

# docker stop sends SIGTERM; the cloud stops every server with its stop command, then itself.
# Give it time: docker stop -t 300, or stop_grace_period in compose.yml.
STOPSIGNAL SIGTERM

# Healthy once the cloud channel accepts connections on loopback. Uses bash's /dev/tcp, so the
# image needs no curl or netcat. The connection is closed right away, before the channel's
# handshake timeout, so the check leaves no log line behind.
HEALTHCHECK --interval=30s --timeout=5s --start-period=2m --retries=3 \
    CMD ["bash", "-c", "exec 3<>\"/dev/tcp/127.0.0.1/${VECTOLYN_HEALTHCHECK_PORT}\""]

# Arguments after the image name go to VectolynCloud, e.g.
#   docker run ... ghcr.io/vectode/vectolyn-cloud --non-interactive --setup-file /data/setup.yml
ENTRYPOINT ["/opt/vectolyn/start.sh"]
