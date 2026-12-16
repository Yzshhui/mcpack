#!/usr/bin/env python3
"""合成「走调八音盒」的循环小调（8-bit oom-pah，自创旋律，无版权问题）。

输出 44.1kHz 单声道 WAV；再用 ffmpeg 转 ogg vorbis：
  ffmpeg -y -i music_box_loop.wav -c:a libvorbis -q:a 5 music_box_loop.ogg
放到 assets/dungeonmanager/sounds/trinket_music.ogg。

旋律：C 大调，150 BPM，4 小节 = 16 拍 = 6.4 秒，首尾都带 4ms 淡入淡出（循环接缝听不出）。
"""
import math
import struct
import sys
import wave

import numpy as np

SR = 44100
BPM = 150.0
BEAT = 60.0 / BPM          # 0.4 s
BARS = 4
TOTAL = BARS * 4 * BEAT    # 6.4 s
N = int(round(TOTAL * SR))


def freq(midi):
    return 440.0 * 2.0 ** ((midi - 69) / 12.0)


def env(n, attack, release, gate_frac, note_len):
    """短音包络：note_len 采样长度里只用 gate_frac 发声，头尾各一个小斜坡。"""
    gate = int(n * gate_frac)
    gate = min(gate, n)
    e = np.zeros(n)
    a = max(1, int(attack * SR))
    r = max(1, int(release * SR))
    a = min(a, gate)
    r = min(r, gate)
    e[:a] = np.linspace(0.0, 1.0, a, endpoint=False)
    e[a:gate] = 1.0
    if r > 0:
        e[gate - r:gate] = np.minimum(e[gate - r:gate], np.linspace(1.0, 0.0, r, endpoint=False))
    return e


def square(f, n, duty=0.5, vib=True):
    t = np.arange(n) / SR
    if vib:
        # 5.5 Hz 轻微颤音，像廉价八音盒发条不稳
        t = t + 0.0022 * np.sin(2 * math.pi * 5.5 * t)
    ph = (f * t) % 1.0
    return np.where(ph < duty, 1.0, -1.0)


def triangle(f, n):
    t = np.arange(n) / SR
    ph = (f * t) % 1.0
    return 2.0 * np.abs(2.0 * ph - 1.0) - 1.0


def add(buf, start_s, attack, release, gate_frac, mono):
    i = int(round(start_s * SR))
    n = len(mono)
    if i >= len(buf):
        return
    n = min(n, len(buf) - i)
    buf[i:i + n] += mono[:n] * env(n, attack, release, gate_frac, n)


buf = np.zeros(N)

# ---------------- 主旋律（方波，断奏） ----------------
melody = [
    # bar 1 (C)
    (0.0, 76, 0.42), (0.5, 79, 0.42), (1.0, 81, 0.42), (1.5, 79, 0.42),
    (2.0, 76, 0.85), (3.0, 72, 0.42), (3.5, 74, 0.42),
    # bar 2 (F)
    (4.0, 77, 0.42), (4.5, 81, 0.42), (5.0, 84, 0.42), (5.5, 81, 0.42),
    (6.0, 77, 0.85), (7.0, 79, 0.42), (7.5, 77, 0.42),
    # bar 3 (G)
    (8.0, 79, 0.42), (8.5, 83, 0.42), (9.0, 86, 0.42), (9.5, 83, 0.42),
    (10.0, 79, 0.85), (11.0, 76, 0.42), (11.5, 74, 0.42),
    # bar 4 (C)
    (12.0, 72, 0.42), (12.5, 74, 0.42), (13.0, 76, 0.42), (13.5, 79, 0.42),
    (14.0, 72, 1.2),
]
for beat, midi, dur_beats in melody:
    n = int(dur_beats * BEAT * SR)
    add(buf, beat * BEAT, 0.004, 0.03, 0.88, square(freq(midi), n, 0.5) * 0.26)
    # 高八度的一点「滋」声，廉价玩具感
    add(buf, beat * BEAT, 0.002, 0.02, 0.30, square(freq(midi + 12), n, 0.25) * 0.06)

# ---------------- 低音 oom（三角波，1、3 拍） ----------------
bass_per_bar = [(36, 43), (41, 48), (43, 50), (36, 43)]
for bar, (root, fifth) in enumerate(bass_per_bar):
    for k, (beat_off, midi) in enumerate([(0.0, root), (2.0, fifth)]):
        beat = bar * 4 + beat_off
        if bar == 3 and k == 1:
            dur_beats = 1.0
        else:
            dur_beats = 0.85
        n = int(dur_beats * BEAT * SR)
        add(buf, beat * BEAT, 0.006, 0.05, 0.75, triangle(freq(midi), n) * 0.30)

# ---------------- 和弦 pah（2、4 拍短促三和弦） ----------------
chords_per_bar = [
    [60, 64, 67], [65, 69, 72], [67, 71, 74], [60, 64, 67],
]
for bar, chord in enumerate(chords_per_bar):
    for beat_off in (1.0, 3.0):
        beat = bar * 4 + beat_off
        if bar == 3 and beat_off == 3.0:
            continue  # 第 4 小节最后一拍留给收尾长音
        n = int(0.22 * BEAT * SR)
        tone = np.zeros(n)
        for midi in chord:
            tone += square(freq(midi), n, 0.5, vib=False) / len(chord)
        add(buf, beat * BEAT, 0.003, 0.03, 0.7, tone * 0.11)

# ---------------- 沙锤 noise hat（8 分音符） ----------------
rng = np.random.default_rng(7)
for e8 in range(BARS * 8):
    beat = e8 * 0.5
    n = int(0.07 * SR)
    noise = rng.normal(0.0, 1.0, n)
    # 高通一点的粗糙滤波：一阶差分
    noise = np.diff(noise, prepend=0.0)
    noise *= np.linspace(1.0, 0.0, n) ** 2
    acc = 0.055 if e8 % 2 == 0 else 0.035
    add(buf, beat * BEAT, 0.001, 0.01, 0.9, noise * acc)

# ---------------- 小丑收尾：最后半拍一个下滑音 ----------------
n = int(0.55 * BEAT * SR)
t = np.arange(n) / SR
f0, f1 = freq(79), freq(67)
slide = np.where(((np.cumsum(f0 + (f1 - f0) * np.linspace(0, 1, n)) / SR) % 1.0) < 0.5, 1.0, -1.0)
add(buf, 14.9 * BEAT, 0.003, 0.06, 0.95, slide * 0.05)

# ---------------- 归一化 + 首尾 4ms 淡入淡出（无缝循环） ----------------
peak = np.max(np.abs(buf))
if peak > 0:
    buf = buf / peak * 0.85
fade = int(0.004 * SR)
buf[:fade] *= np.linspace(0.0, 1.0, fade)
buf[-fade:] *= np.linspace(1.0, 0.0, fade)

out = sys.argv[1] if len(sys.argv) > 1 else "music_box_loop.wav"
pcm = (np.clip(buf, -1.0, 1.0) * 32767.0).astype("<i2")
with wave.open(out, "wb") as w:
    w.setnchannels(1)
    w.setsampwidth(2)
    w.setframerate(SR)
    w.writeframes(pcm.tobytes())
print(f"wrote {out}, {N / SR:.2f}s, peak {peak:.3f}")
