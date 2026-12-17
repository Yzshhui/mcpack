#!/usr/bin/env bash
# 构建 default-skyblock 客户端 mod。
# 不依赖 Gradle：maven.neoforged.net 在这台机器上被 DNS 污染，NeoGradle/ModDevGradle 拉不到
# userdev，所以直接用 libs/ 里的官方名 jar 编译（NeoForge 1.21.1 运行时就是官方映射，
# 编出来的字节码名字能直接对上，不需要 refmap）。
set -euo pipefail
cd "$(dirname "$0")"

JDK_BIN="${JDK_BIN:-/e/HermesWorkspace/rea-toolchain/jdk-21.0.12.1+1/bin}"
NF="${NF:-E:/Program Files/PCL2/.minecraft/libraries/net/neoforged/neoforge/21.1.268}"
LIB="${LIB:-E:/Program Files/PCL2/.minecraft/libraries}"
# Windows 的 javac 用 ; 分隔 classpath（不是 :）
CP="${NF}/neoforge-21.1.268-client.jar;${NF}/neoforge-21.1.268-universal.jar;libs/mc-1.21.1-official-client.jar;libs/fancymodloader-loader-4.0.45.jar;libs/mixin-0.8.5.jar;libs/slf4j-api-2.0.9.jar;libs/brigadier-1.3.10.jar;${LIB}/net/neoforged/mergetool/2.0.0/mergetool-2.0.0-api.jar;${LIB}/net/neoforged/bus/8.0.5/bus-8.0.5.jar;${LIB}/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"

rm -rf build
mkdir -p build/classes

"$JDK_BIN/javac" --release 21 -encoding UTF-8 -proc:none -Xlint:all -Xlint:-options -cp "$CP" \
    -d build/classes $(find src/main/java -name '*.java')

cp -r src/main/resources/. build/classes/

"$JDK_BIN/jar" --create --file build/default-skyblock-1.0.0.jar -C build/classes .

echo "OK -> build/default-skyblock-1.0.0.jar"
