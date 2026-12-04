#!/bin/sh
# Build bez repo Papera: kompilacja na atrapach API (atrapy-api/), Java 21.
set -e
cd "$(dirname "$0")"
W=$(grep '^version:' res/plugin.yml | cut -d' ' -f2)
rm -rf out && mkdir -p out/jar build
javac --release 21 -Xlint:-options -cp atrapy-api -sourcepath atrapy-api -d out/all $(find src -name '*.java')
cp -r out/all/pl out/jar/ && cp res/* out/jar/
(cd out/jar && jar cf "../../build/DRPG-Core-$W.jar" .)
rm -rf out
echo "build/DRPG-Core-$W.jar"
