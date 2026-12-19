# Build image of the ClusterFuzzLite fuzzers (.github/workflows/cflite-pr.yml). Pinned by digest;
# Dependabot (docker, /.clusterfuzzlite) proposes newer ones. Why a second fuzzing setup next to
# Jazzer's @FuzzTest tests: docs/openssf.md
FROM gcr.io/oss-fuzz-base/base-builder-jvm@sha256:1ef9292bf219468e44da4cff81642a9dc91674d52ed9ff4401132ac1e577784d

COPY . $SRC/VectolynCloud
COPY .clusterfuzzlite/build.sh $SRC/
WORKDIR $SRC/VectolynCloud
