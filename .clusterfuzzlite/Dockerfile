# Build image of the ClusterFuzzLite fuzzers (.github/workflows/cflite-pr.yml). Pinned by digest;
# Dependabot (docker, /.clusterfuzzlite) proposes newer ones. Why a second fuzzing setup next to
# Jazzer's @FuzzTest tests: docs/openssf.md
FROM gcr.io/oss-fuzz-base/base-builder-jvm@sha256:5f2260fb9d7f64b3bbe7f376b234efb78c602455d4430359c66b771849313fb1

COPY . $SRC/VectolynCloud
COPY .clusterfuzzlite/build.sh $SRC/
WORKDIR $SRC/VectolynCloud
