#!/usr/bin/env python3
"""直接按 version json 拉起 PCL2 实例（离线测试号），不经过启动器 UI。

用法：
    MC_JAVA=<java.exe> python launch-instance.py [实例名]
默认实例 1.21.1-NeoForge_21.1.268。日志会写到实例的 logs/latest.log，
stdout 也存一份到本目录 game-stdout.log。

坑：
- 3 处 libraries 重复（gson 出现两次）会让 securejarhandler 抛 Duplicate key，必须去重
- 带 features 的 argument 条目（--demo / 自定义分辨率 / quickPlay）默认不能加，
  加了占位符会原样进游戏参数
- jvm/game 参数里的空值（--clientId）不能过滤，过滤会错位
"""
import json
import os
import subprocess
import sys
import uuid

ROOT = os.environ.get("MC_ROOT", r"E:\Program Files\PCL2\.minecraft")
VER = sys.argv[1] if len(sys.argv) > 1 else "1.21.1-NeoForge_21.1.268"
VERDIR = os.path.join(ROOT, "versions", VER)
JAVA = os.environ.get("MC_JAVA", r"E:\HermesWorkspace\rea-toolchain\jdk-21.0.12.1+1\bin\javaw.exe")

d = json.load(open(os.path.join(VERDIR, VER + ".json"), encoding="utf-8"))


def rules_allow(entry):
    rules = entry.get("rules")
    if not rules:
        return True
    allowed = False
    for r in rules:
        if r.get("features"):
            continue
        os_name = r.get("os", {}).get("name")
        arch = r.get("os", {}).get("arch")
        match = True
        if os_name and os_name != "windows":
            match = False
        if arch and arch != "x86_64":
            match = False
        if match:
            allowed = (r.get("action") == "allow")
    return allowed


libs = []
seen = set()
for lib in d["libraries"]:
    if not rules_allow(lib):
        continue
    art = lib.get("downloads", {}).get("artifact")
    if art and art.get("path"):
        p = os.path.join(ROOT, "libraries", art["path"].replace("/", os.sep))
        if p not in seen:
            seen.add(p)
            libs.append(p)

cp = os.pathsep.join(libs + [os.path.join(VERDIR, VER + ".jar")])

subs = {
    "natives_directory": os.path.join(VERDIR, VER + "-natives"),
    "launcher_name": "pcl2",
    "launcher_version": "2.99",
    "classpath": cp,
    "classpath_separator": os.pathsep,
    "library_directory": os.path.join(ROOT, "libraries"),
    "version_name": VER,
    "auth_player_name": "TestPlayer",
    "game_directory": VERDIR,
    "assets_root": os.path.join(ROOT, "assets"),
    "assets_index_name": d["assetIndex"]["id"],
    "auth_uuid": str(uuid.UUID(int=0)).replace("-", ""),
    "auth_access_token": "0",
    "clientid": "",
    "auth_xuid": "",
    "user_type": "legacy",
    "version_type": "release",
}


def sub(v):
    for k, val in subs.items():
        v = v.replace("${%s}" % k, val)
    return v


def collect(entries, out):
    for e in entries:
        if isinstance(e, str):
            out.append(sub(e))
        elif rules_allow(e):
            v = e["value"]
            out.extend(sub(x) for x in ([v] if isinstance(v, str) else v))


jvm, game = [], []
collect(d["arguments"]["jvm"], jvm)
collect(d["arguments"]["game"], game)

cmd = [JAVA, "-Xmx3G", "-Xms1G"]
extra = os.environ.get("MC_JVM_EXTRA", "").split()
game_extra = os.environ.get("MC_GAME_EXTRA", "").split()
cmd += extra + jvm + [d["mainClass"]] + game + game_extra
here = os.path.dirname(os.path.abspath(__file__))
out = open(os.path.join(here, "game-stdout.log"), "w", encoding="utf-8")
print("launching, %d classpath entries" % len(libs), flush=True)
p = subprocess.Popen(cmd, cwd=VERDIR, stdout=out, stderr=subprocess.STDOUT)
print("pid", p.pid, flush=True)
