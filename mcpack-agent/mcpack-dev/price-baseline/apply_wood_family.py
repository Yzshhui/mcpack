#!/usr/bin/env python3
"""2026-12-19 木族回填低价（D-157）：原木/木/菌柄/菌核 4，木板 1，木棍 1，木制品按配方推（1–37）。
读 wood-family-values.json 并进 prices.json；幂等。--write 才写（先备份 bak-before-wood）。
用法：python apply_wood_family.py [--write]
"""
import json, sys
from pathlib import Path
HERE=Path(__file__).resolve().parent
VALS=HERE/'wood-family-values.json'
PRICES=Path(r"E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy\prices.json")

def main():
    write='--write' in sys.argv
    vals=json.loads(VALS.read_text(encoding='utf-8'))
    p=json.loads(PRICES.read_text(encoding='utf-8'))
    before=len(p); ch=0
    for k,v in vals.items():
        if p.get(k)!=v: ch+=1; p[k]=v
    print('wood items', len(vals), 'changed/added', ch, 'entries', before, '->', len(p))
    if write:
        bak=PRICES.with_suffix('.json.bak-before-wood')
        if not bak.exists():
            bak.write_text(PRICES.read_text(encoding='utf-8'), encoding='utf-8')
        PRICES.write_text(json.dumps(p,ensure_ascii=False,indent=1),encoding='utf-8')
        print('written')
    else: print('dry run')
if __name__=='__main__': main()
