#!/usr/bin/env python3
"""把 Mojang 混淆的 client.jar 重映射成官方映射名（net/minecraft/...）。

用法：
    python deobf-mc.py <vanilla-client.jar> <client_mappings.txt> <tiny-remapper-fat.jar> <out.jar>

为什么需要它：NeoForge 1.21.1 生产运行时用的就是官方映射名，所以 mod 只要对着
官方名 jar 编译，字节码名字直接对得上、不需要 refmap。这台机器上
maven.neoforged.net 被 DNS 污染，用不了 NeoGradle，只能自己造这个 jar。
"""
import os
import re
import subprocess
import sys

PRIM = {'void': 'V', 'boolean': 'Z', 'byte': 'B', 'char': 'C', 'short': 'S',
        'int': 'I', 'long': 'J', 'float': 'F', 'double': 'D'}


def main(jar_in, mappings_txt, remapper_jar, jar_out):
    class_map = {}
    entries = []
    cur = None
    with open(mappings_txt, encoding='utf-8') as f:
        for line in f:
            line = line.rstrip('\n')
            if not line.strip() or line.startswith('#'):
                continue
            if not line.startswith(' '):
                m = re.match(r'^(\S+) -> (\S+):$', line)
                if not m:
                    continue
                off, obf = m.group(1), m.group(2)
                class_map[off] = obf
                cur = [off, obf, []]
                entries.append(cur)
            else:
                s = line.strip()
                m = re.match(r'^(?:\d+:\d+:)?([\w\.\$\[\]]+) ([\w\$<>]+)\((.*)\) -> (\S+)$', s)
                if m:
                    cur[2].append(('m', m.group(1), m.group(3), m.group(2), m.group(4)))
                    continue
                m = re.match(r'^([\w\.\$\[\]]+) ([\w\$<>]+) -> (\S+)$', s)
                if m:
                    cur[2].append(('f', m.group(1), None, m.group(2), m.group(3)))

    def to_desc(t):
        t = t.strip()
        if t.endswith('[]'):
            return '[' + to_desc(t[:-2])
        if t in PRIM:
            return PRIM[t]
        return 'L' + (class_map.get(t) or t.replace('.', '/')) + ';'

    def params(a):
        a = a.strip()
        return '' if not a else ''.join(to_desc(x) for x in a.split(','))

    tiny = jar_out + '.tiny'
    with open(tiny, 'w', encoding='utf-8') as f:
        f.write("tiny\t2\t0\tofficial\tnamed\n")
        for off, obf, members in entries:
            f.write("c\t%s\t%s\n" % (obf, off.replace('.', '/')))
            for kind, typ, args, name, obfname in members:
                if kind == 'm':
                    f.write("\tm\t(%s)%s\t%s\t%s\n" % (params(args), to_desc(typ), obfname, name))
                else:
                    f.write("\tf\t%s\t%s\t%s\n" % (to_desc(typ), obfname, name))

    print("classes:", len(entries), "-> tiny:", tiny)
    subprocess.check_call(['java', '-Xmx2g', '-jar', remapper_jar, jar_in, jar_out, tiny, 'official', 'named'])
    os.remove(tiny)
    print("OK ->", jar_out, os.path.getsize(jar_out), "bytes")


if __name__ == '__main__':
    if len(sys.argv) != 5:
        print(__doc__)
        sys.exit(1)
    main(*sys.argv[1:])
