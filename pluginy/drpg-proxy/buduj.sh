#!/bin/sh
# Build bez repo Velocity: kompilacja na atrapach API (atrapy-api/), Java 21.
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out/jar build
javac --release 21 -Xlint:-options -proc:none -cp atrapy-api -sourcepath atrapy-api -d out/all $(find src -name '*.java')
cp -r out/all/pl out/jar/ && cp res/* out/jar/
(cd out/jar && jar cf ../../build/DRPG-Proxy-0.1.0.jar .)
rm -rf out
echo build/DRPG-Proxy-0.1.0.jar
