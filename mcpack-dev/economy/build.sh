#!/usr/bin/env bash
# 构建 mcpack_economy mod（无 Gradle）。与 dungeon-manager 同一套编译链。
set -euo pipefail
cd "$(dirname "$0")"

JDK_BIN="${JDK_BIN:-/e/HermesWorkspace/rea-toolchain/jdk-21.0.12.1+1/bin}"
NF="E:/Program Files/PCL2/.minecraft/libraries/net/neoforged/neoforge/21.1.268"
LIB="E:/Program Files/PCL2/.minecraft/libraries"
MC_JAR="E:/Hermes_Program_WorkSpace/mcpack-dev/dungeon-manager/libs/mc-1.21.1-official-client.jar"
CP="${NF}/neoforge-21.1.268-client.jar;${NF}/neoforge-21.1.268-universal.jar;${MC_JAR};E:/Hermes_Program_WorkSpace/mcpack-dev/dungeon-manager/libs/fancymodloader-loader-4.0.45.jar;E:/Hermes_Program_WorkSpace/mcpack-dev/dungeon-manager/libs/mixin-0.8.5.jar;E:/Hermes_Program_WorkSpace/mcpack-dev/dungeon-manager/libs/slf4j-api-2.0.9.jar;E:/Hermes_Program_WorkSpace/mcpack-dev/dungeon-manager/libs/brigadier-1.3.10.jar;${LIB}/com/mojang/datafixerupper/8.0.16/datafixerupper-8.0.16.jar;${LIB}/net/neoforged/bus/8.0.5/bus-8.0.5.jar;${LIB}/net/neoforged/mergetool/2.0.0/mergetool-2.0.0-api.jar;${LIB}/org/joml/joml/1.10.5/joml-1.10.5.jar;${LIB}/io/netty/netty-buffer/4.1.97.Final/netty-buffer-4.1.97.Final.jar;${LIB}/io/netty/netty-common/4.1.97.Final/netty-common-4.1.97.Final.jar;${LIB}/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"

rm -rf build
mkdir -p build/classes

"$JDK_BIN/javac" --release 21 -encoding UTF-8 -proc:none -Xlint:all -Xlint:-options -cp "$CP" \
    -d build/classes $(find src/main/java -name '*.java')

cp -r src/main/resources/. build/classes/

"$JDK_BIN/jar" --create --file build/mcpack_economy-1.0.0.jar -C build/classes .

echo "OK -> build/mcpack_economy-1.0.0.jar"
