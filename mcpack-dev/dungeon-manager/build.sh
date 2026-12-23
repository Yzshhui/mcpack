#!/usr/bin/env bash
# 构建 dungeon-manager mod（无 Gradle）。
# maven.neoforged.net 在本机 DNS 被污染，拉不到 userdev；直接用官方名 jar + javac。
set -euo pipefail
cd "$(dirname "$0")"

JDK_BIN="${JDK_BIN:-/e/HermesWorkspace/rea-toolchain/jdk-21.0.12.1+1/bin}"
NF="${NF:-E:/Program Files/PCL2/.minecraft/libraries/net/neoforged/neoforge/21.1.268}"
LIB="${LIB:-E:/Program Files/PCL2/.minecraft/libraries}"
# Windows 的 javac 用 ; 分隔 classpath。NeoForge 的补丁类（MenuType 等）在 client/universal jar 里，
# 排在官方名 vanilla jar 前面，保证编译时用到补丁后的签名。
CP="${NF}/neoforge-21.1.268-client.jar;${NF}/neoforge-21.1.268-universal.jar;libs/mc-1.21.1-official-client.jar;libs/fancymodloader-loader-4.0.45.jar;libs/mixin-0.8.5.jar;libs/slf4j-api-2.0.9.jar;libs/brigadier-1.3.10.jar;libs/curios-neoforge-9.6.1+1.21.1.jar;libs/accessories-neoforge-1.1.0-beta.48+1.21.1.jar;${LIB}/it/unimi/dsi/fastutil/8.5.12/fastutil-8.5.12.jar;${LIB}/com/mojang/datafixerupper/8.0.16/datafixerupper-8.0.16.jar;${LIB}/net/neoforged/bus/8.0.5/bus-8.0.5.jar;${LIB}/net/neoforged/mergetool/2.0.0/mergetool-2.0.0-api.jar;${LIB}/org/joml/joml/1.10.5/joml-1.10.5.jar;${LIB}/io/netty/netty-buffer/4.1.97.Final/netty-buffer-4.1.97.Final.jar;${LIB}/io/netty/netty-common/4.1.97.Final/netty-common-4.1.97.Final.jar;${LIB}/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"

rm -rf build
mkdir -p build/classes

"$JDK_BIN/javac" --release 21 -encoding UTF-8 -proc:none -Xlint:all -Xlint:-options -cp "$CP" \
    -d build/classes $(find src/main/java -name '*.java')

cp -r src/main/resources/. build/classes/

"$JDK_BIN/jar" --create --file build/dungeon-manager-1.0.0.jar -C build/classes .

echo "OK -> build/dungeon-manager-1.0.0.jar"
