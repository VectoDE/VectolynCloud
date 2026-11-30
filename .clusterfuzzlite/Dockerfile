# Build image of the ClusterFuzzLite fuzzers (.github/workflows/cflite-pr.yml). Pinned by digest;
# Dependabot (docker, /.clusterfuzzlite) proposes newer ones. Why a second fuzzing setup next to
# Jazzer's @FuzzTest tests: docs/openssf.md
FROM gcr.io/oss-fuzz-base/base-builder-jvm@sha256:24121c4fece3bf950c98b214dcf89969fadcd2695f8eccdedcef66caf977785a

COPY . $SRC/VectolynCloud
COPY .clusterfuzzlite/build.sh $SRC/
WORKDIR $SRC/VectolynCloud
