#!/usr/bin/env bash
# 构建 Glyphcast Mana（无 Gradle，javac + jar）。
# maven.neoforged.net 在本机 DNS 被污染，拉不到 userdev；直接用官方名 jar + javac 编译。
#
# 依赖 jar（不进版本库，见仓库 .gitignore）：放在 libs/
#   mc-1.21.1-official-client.jar        原版 1.21.1 官方名 jar
#   fancymodloader-loader-4.0.45.jar      NeoForge 21.1.x 的 FML loader
#   mixin-0.8.5.jar, slf4j-api-2.0.9.jar, brigadier-1.3.10.jar
#   glyphcast-1.1.0.jar                  被适配方：Drawn Magic / Glyphcast（CurseForge drawn-magic）
#   unifiedmana-0.18.2.jar               被适配方：Unified Mana 0.18.2（1.21.1 NeoForge）
#   curios-neoforge-9.6.1+1.21.1.jar     能力核心槽（ability_core）读取用（已挪进 dungeon-manager，这里不再需要）
#   dungeonmanager-1.0.0.jar             能力核心 / 世界规则之钥 API（AbilityCore.isActive / ClientAbilityCore）
# 本机可从 mcpack-dev/dungeon-manager/libs 拷前面几件；两个被适配 jar 从 CurseForge 下载。
set -euo pipefail
cd "$(dirname "$0")"

JDK_BIN="${JDK_BIN:-/e/HermesWorkspace/rea-toolchain/jdk-21.0.12.1+1/bin}"
MC_ROOT="${MC_ROOT:-E:/Program Files/PCL2/.minecraft}"
NF="${MC_ROOT}/libraries/net/neoforged/neoforge/21.1.268"
LIB="${MC_ROOT}/libraries"

CP="${NF}/neoforge-21.1.268-client.jar;${NF}/neoforge-21.1.268-universal.jar;libs/mc-1.21.1-official-client.jar;libs/fancymodloader-loader-4.0.45.jar;libs/mixin-0.8.5.jar;libs/slf4j-api-2.0.9.jar;libs/brigadier-1.3.10.jar;libs/glyphcast-1.1.0.jar;libs/unifiedmana-0.18.2.jar;libs/dungeonmanager-1.0.0.jar;${LIB}/com/mojang/datafixerupper/8.0.16/datafixerupper-8.0.16.jar;${LIB}/net/neoforged/bus/8.0.5/bus-8.0.5.jar;${LIB}/net/neoforged/mergetool/2.0.0/mergetool-2.0.0-api.jar;${LIB}/org/joml/joml/1.10.5/joml-1.10.5.jar;${LIB}/io/netty/netty-buffer/4.1.97.Final/netty-buffer-4.1.97.Final.jar;${LIB}/io/netty/netty-common/4.1.97.Final/netty-common-4.1.97.Final.jar;${LIB}/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"

rm -rf build
mkdir -p build/classes

"$JDK_BIN/javac" --release 21 -encoding UTF-8 -proc:none -Xlint:all -Xlint:-options -cp "$CP" \
    -d build/classes $(find src/main/java -name '*.java')

cp -r src/main/resources/. build/classes/

"$JDK_BIN/jar" --create --file build/glyphcastmana-1.0.0.jar -C build/classes .

echo "OK -> build/glyphcastmana-1.0.0.jar"
