# Build image of the ClusterFuzzLite fuzzers (.github/workflows/cflite-pr.yml). Pinned by digest;
# Dependabot (docker, /.clusterfuzzlite) proposes newer ones. Why a second fuzzing setup next to
# Jazzer's @FuzzTest tests: docs/openssf.md
FROM gcr.io/oss-fuzz-base/base-builder-jvm@sha256:545d121c0e795e5e2b86871104efe87eed9c2edbf99d615e06292b7b692e19b9

COPY . $SRC/VectolynCloud
COPY .clusterfuzzlite/build.sh $SRC/
WORKDIR $SRC/VectolynCloud
