#!/usr/bin/env python3
"""合成「走调八音盒」的 4 首循环小调（全部原创 8-bit，无版权问题）。

输出 4 个 44.1kHz 单声道 WAV（写到 argv[1] 目录，默认当前目录）：
  trinket_music_1.wav  耍宝吹奏（oom-pah，150 BPM，8 小节 ≈12.8 s）
  trinket_music_2.wav  泄气长号（wah-wah 下行滑音，112 BPM，24 拍 ≈12.9 s）
  trinket_music_3.wav  走调八音盒（3/4 拍玩具盒音色，8 小节 ≈11 s）
  trinket_music_4.wav  马戏团快步（2/4 拍 160 BPM，16 小节 = 12 s）
再用 ffmpeg 转 ogg：
  ffmpeg -y -i trinket_music_N.wav -c:a libvorbis -q:a 5 trinket_music_N.ogg
放到 dungeon-manager/src/main/resources/assets/dungeonmanager/sounds/ 下。
每首首尾各带 4ms 淡入淡出，循环接缝听不出。
"""
import math
import sys
import wave

import numpy as np

SR = 44100
rng = np.random.default_rng(11)


def freq(midi):
    return 440.0 * 2.0 ** ((midi - 69) / 12.0)


def env(n, attack, release, gate_frac):
    gate = min(n, int(n * gate_frac))
    e = np.zeros(n)
    a = min(max(1, int(attack * SR)), gate)
    r = min(max(1, int(release * SR)), gate)
    e[:a] = np.linspace(0.0, 1.0, a, endpoint=False)
    e[a:gate] = 1.0
    e[gate - r:gate] = np.minimum(e[gate - r:gate], np.linspace(1.0, 0.0, r, endpoint=False))
    return e


def square(f, n, duty=0.5, vib=True):
    t = np.arange(n) / SR
    if vib:
        t = t + 0.0022 * np.sin(2 * math.pi * 5.5 * t)
    ph = (f * t) % 1.0
    return np.where(ph < duty, 1.0, -1.0)


def triangle(f, n):
    t = np.arange(n) / SR
    ph = (f * t) % 1.0
    return 2.0 * np.abs(2.0 * ph - 1.0) - 1.0


def saw_soft(f0, n, slide_to=None, vib_rate=6.2, vib_depth=0.004, mellow=24):
    """滑音锯齿（长号味）：从 30% 处开始按 slide_to 滑下去，再做滑动平均压掉刺耳。"""
    t = np.arange(n) / SR
    f = np.full(n, float(f0))
    if slide_to is not None:
        k = int(n * 0.30)
        f[k:] = f0 + (slide_to - f0) * np.linspace(0.0, 1.0, n - k) ** 1.4
    f = f * (1.0 + vib_depth * np.sin(2 * math.pi * vib_rate * t))
    ph = np.cumsum(f) / SR
    s = 2.0 * (ph % 1.0) - 1.0
    ker = np.ones(mellow) / mellow
    return np.convolve(s, ker, "same")


def bell(f0, n):
    """音乐盒 / 八音盒音色：正弦基音 + 一点不谐泛音，指数衰减。"""
    t = np.arange(n) / SR
    att = np.minimum(1.0, t / 0.004)
    body = np.sin(2 * math.pi * f0 * t) * np.exp(-t * 4.2)
    part = 0.32 * np.sin(2 * math.pi * f0 * 2.76 * t) * np.exp(-t * 10.0)
    part2 = 0.14 * np.sin(2 * math.pi * f0 * 5.4 * t) * np.exp(-t * 17.0)
    return (body + part + part2) * att


def add(buf, start_s, attack, release, gate_frac, mono):
    i = int(round(start_s * SR))
    if i >= len(buf):
        return
    n = min(len(mono), len(buf) - i)
    buf[i:i + n] += mono[:n] * env(n, attack, release, gate_frac)


def hat(n):
    noise = rng.normal(0.0, 1.0, n)
    noise = np.diff(noise, prepend=0.0)
    return noise * (np.linspace(1.0, 0.0, n) ** 2)


def finish(buf, fade_s=0.004):
    peak = float(np.max(np.abs(buf)))
    if peak > 0:
        buf = buf / peak * 0.85
    fade = int(fade_s * SR)
    buf[:fade] *= np.linspace(0.0, 1.0, fade)
    buf[-fade:] *= np.linspace(1.0, 0.0, fade)
    return buf


def write_wav(path, buf):
    pcm = (np.clip(buf, -1.0, 1.0) * 32767.0).astype("<i2")
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(pcm.tobytes())
    print(f"wrote {path}, {len(buf) / SR:.2f}s")


# ---------------- 1. 耍宝吹奏 oom-pah ----------------
def track_oom_pah():
    BEAT = 60.0 / 150.0
    bars = 8
    buf = np.zeros(int(round(bars * 4 * BEAT * SR)))

    melody = [
        # A 段（1–4 小节，C F G C）
        (0.0, 76, 0.42), (0.5, 79, 0.42), (1.0, 81, 0.42), (1.5, 79, 0.42),
        (2.0, 76, 0.85), (3.0, 72, 0.42), (3.5, 74, 0.42),
        (4.0, 77, 0.42), (4.5, 81, 0.42), (5.0, 84, 0.42), (5.5, 81, 0.42),
        (6.0, 77, 0.85), (7.0, 79, 0.42), (7.5, 77, 0.42),
        (8.0, 79, 0.42), (8.5, 83, 0.42), (9.0, 86, 0.42), (9.5, 83, 0.42),
        (10.0, 79, 0.85), (11.0, 76, 0.42), (11.5, 74, 0.42),
        (12.0, 72, 0.42), (12.5, 74, 0.42), (13.0, 76, 0.42), (13.5, 79, 0.42),
        (14.0, 72, 1.2),
        # B 段（5–8 小节，F C Dm G）
        (16.0, 81, 0.42), (16.5, 79, 0.42), (17.0, 77, 0.42), (17.5, 81, 0.42),
        (18.0, 84, 0.85), (19.0, 81, 0.42), (19.5, 79, 0.42),
        (20.0, 79, 0.42), (20.5, 76, 0.42), (21.0, 72, 0.42), (21.5, 76, 0.42),
        (22.0, 79, 0.85), (23.0, 76, 0.42), (23.5, 79, 0.42),
        (24.0, 77, 0.42), (24.5, 81, 0.42), (25.0, 74, 0.42), (25.5, 77, 0.42),
        (26.0, 81, 0.85), (27.0, 86, 0.42), (27.5, 81, 0.42),
        (28.0, 83, 0.42), (28.5, 79, 0.42), (29.0, 74, 0.42), (29.5, 79, 0.42),
        (30.0, 83, 0.42), (30.5, 86, 0.42), (31.0, 83, 0.9),
    ]
    for beat, m, dur in melody:
        n = int(dur * BEAT * SR)
        add(buf, beat * BEAT, 0.004, 0.03, 0.88, square(freq(m), n, 0.5) * 0.26)
        add(buf, beat * BEAT, 0.002, 0.02, 0.30, square(freq(m + 12), n, 0.25) * 0.06)

    bass_bars = [(36, 43), (41, 48), (43, 50), (36, 43),
                 (41, 48), (36, 43), (38, 45), (43, 50)]
    for bar, (root, fifth) in enumerate(bass_bars):
        for k, (off, m) in enumerate([(0.0, root), (2.0, fifth)]):
            beat = bar * 4 + off
            dur = 1.0 if (bar in (3, 7) and k == 1) else 0.85
            n = int(dur * BEAT * SR)
            add(buf, beat * BEAT, 0.006, 0.05, 0.75, triangle(freq(m), n) * 0.30)

    chords = [[60, 64, 67], [65, 69, 72], [67, 71, 74], [60, 64, 67],
              [65, 69, 72], [60, 64, 67], [62, 65, 69], [67, 71, 74]]
    for bar, ch in enumerate(chords):
        for off in (1.0, 3.0):
            if bar == 3 and off == 3.0:
                continue
            beat = bar * 4 + off
            n = int(0.22 * BEAT * SR)
            tone = np.zeros(n)
            for m in ch:
                tone += square(freq(m), n, 0.5, vib=False) / len(ch)
            add(buf, beat * BEAT, 0.003, 0.03, 0.7, tone * 0.11)

    for e8 in range(bars * 8):
        beat = e8 * 0.5
        n = int(0.07 * SR)
        acc = 0.055 if e8 % 2 == 0 else 0.035
        add(buf, beat * BEAT, 0.001, 0.01, 0.9, hat(n) * acc)

    # 结尾一个下滑音（溜走的小丑）
    n = int(0.55 * BEAT * SR)
    f0, f1 = freq(79), freq(67)
    gl = np.linspace(0, 1, n)
    ph = np.cumsum(f0 + (f1 - f0) * gl) / SR
    add(buf, 30.9 * BEAT, 0.003, 0.06, 0.95,
        np.where((ph % 1.0) < 0.5, 1.0, -1.0) * 0.05)
    return finish(buf)


# ---------------- 2. 泄气长号 ----------------
def track_sad_trombone():
    BEAT = 60.0 / 112.0
    beats = 24
    buf = np.zeros(int(round(beats * BEAT * SR)))

    def wow(m, dur, slide=None, amp=0.5):
        n = int(dur * BEAT * SR)
        return saw_soft(freq(m), n, None if slide is None else freq(slide)) * amp

    phrases = [
        (0.0, 76, 74, 73, 72, 67),    # D5 C#5 C5 B4 ↓ G4
        (6.0, 79, 78, 77, 76, 71),    # E5 D#5 D5 C#5 ↓ B4
        (12.0, 76, 75, 74, 73, 68),   # D5 C#5 C5 B4 ↓ G#4
        (18.0, 74, 73, 72, 71, 66),   # C#5 C5 B4 A4 ↓ F#4（最后一句更低）
    ]
    for start, n1, n2, n3, n4, slide in phrases:
        add(buf, (start + 0.00) * BEAT, 0.008, 0.05, 0.90, wow(n1, 0.50, amp=0.55))
        add(buf, (start + 0.55) * BEAT, 0.008, 0.05, 0.90, wow(n2, 0.50, amp=0.55))
        add(buf, (start + 1.10) * BEAT, 0.008, 0.05, 0.90, wow(n3, 0.50, amp=0.55))
        add(buf, (start + 1.65) * BEAT, 0.010, 0.18, 0.98, wow(n4, 2.5, slide=slide, amp=0.62))
        # 底下垫一个大号音，泄气感
        nn = int(2.2 * BEAT * SR)
        add(buf, (start + 1.65) * BEAT, 0.010, 0.20, 0.95, triangle(freq(slide - 12), nn) * 0.22)
    return finish(buf)


# ---------------- 3. 走调八音盒（3/4） ----------------
def track_music_box():
    BEAT = 0.46
    bars = 8
    buf = np.zeros(int(round(bars * 3 * BEAT * SR)))

    melody = [
        [72, 76, 79, 84, 79, 76],   # C
        [69, 72, 76, 81, 76, 72],   # Am
        [65, 69, 72, 77, 72, 69],   # F
        [67, 71, 74, 79, 74, 71],   # G
        [72, 76, 79, 84, 79, 76],   # C
        [69, 72, 76, 81, 76, 72],   # Am
        [62, 65, 69, 74, 69, 65],   # Dm
        [67, 71, 74, 79, 77, 74],   # G
    ]
    bass = [48, 45, 41, 43, 48, 45, 50, 43]
    chords = [[60, 64, 67], [57, 60, 64], [65, 69, 72], [67, 71, 74],
              [60, 64, 67], [57, 60, 64], [62, 65, 69], [67, 71, 74]]
    for bar in range(bars):
        base = bar * 3
        # 走音：每个音随机偏 ±14 音分，琴盒像发条松了
        for i, m in enumerate(melody[bar]):
            det = rng.uniform(-14.0, 14.0) / 100.0
            f = freq(m) * (2.0 ** (det / 12.0))
            n = int(1.1 * BEAT * SR)
            add(buf, (base + i * 0.5) * BEAT, 0.002, 0.04, 0.95, bell(f, n) * 0.26)
        # 左手：第一拍低音，二三拍轻和弦
        n = int(1.6 * BEAT * SR)
        add(buf, base * BEAT, 0.004, 0.10, 0.95, bell(freq(bass[bar]), n) * 0.20)
        for off in (1.0, 2.0):
            nn = int(0.8 * BEAT * SR)
            tone = np.zeros(nn)
            for m in chords[bar]:
                tone += bell(freq(m - 12), nn) / len(chords[bar])
            add(buf, (base + off) * BEAT, 0.003, 0.05, 0.85, tone * 0.12)
    return finish(buf)


# ---------------- 4. 马戏团快步 ----------------
def track_circus():
    BEAT = 60.0 / 160.0
    bars = 8
    passes = 2
    buf = np.zeros(int(round(bars * passes * 2 * BEAT * SR)))
    eighth = BEAT / 2.0

    melody = [
        [79, 79, 79, 81],       # G5 G5 G5 A5
        [79, 76, 72, None],     # G5 E5 C5
        [77, 77, 77, 79],       # F5 F5 F5 G5
        [77, 74, 71, None],     # F5 D5 B4
        [79, 79, 79, 81],       # G5 G5 G5 A5
        [79, 76, 84, None],     # G5 E5 C6
        [83, 81, 79, 77],       # B5 A5 G5 F5
        [76, 74, 72, None],     # E5 D5 C5
    ]
    chords = ([60, 64, 67], [60, 64, 67], [65, 69, 72], [67, 71, 74],
              [60, 64, 67], [60, 64, 67], [67, 71, 74], [60, 64, 67])
    roots = [36, 36, 41, 43, 36, 36, 43, 36]
    fifths = [43, 43, 48, 50, 43, 43, 50, 43]

    for p in range(passes):
        for bar in range(bars):
            gbar = p * bars + bar
            base = gbar * 2.0
            for i, m in enumerate(melody[bar]):
                if m is None:
                    continue
                n = int(0.85 * eighth * SR)
                amp = 0.24 if p == 0 else 0.20
                add(buf, (base + i * 0.5) * BEAT, 0.003, 0.02, 0.85,
                    square(freq(m), n, 0.5) * amp)
                if p == 1:
                    add(buf, (base + i * 0.5) * BEAT, 0.002, 0.02, 0.5,
                        square(freq(m + 12), n, 0.25) * 0.07)
            n = int(0.8 * BEAT * SR)
            add(buf, base * BEAT, 0.005, 0.04, 0.8, triangle(freq(roots[bar]), n) * 0.30)
            n2 = int(0.35 * BEAT * SR)
            tone = np.zeros(n2)
            for m in chords[bar]:
                tone += square(freq(m), n2, 0.5, vib=False) / len(chords[bar])
            add(buf, (base + 1.0) * BEAT, 0.003, 0.02, 0.6, tone * 0.12)
            n3 = int(0.8 * BEAT * SR)
            add(buf, (base + 1.0) * BEAT, 0.004, 0.04, 0.6, triangle(freq(fifths[bar]), n3) * 0.16)
            for q in range(4):
                add(buf, (base + q * 0.5) * BEAT, 0.001, 0.01, 0.9,
                    hat(int(0.06 * SR)) * (0.05 if q % 2 == 0 else 0.03))
        # 每遍结尾一小段军鼓滚奏
        end_beat = (p + 1) * bars * 2.0
        for k in range(8):
            add(buf, (end_beat - 1.0 + k * 0.125) * BEAT, 0.001, 0.01, 0.9,
                hat(int(0.05 * SR)) * (0.03 + 0.005 * k))
    return finish(buf)


if __name__ == "__main__":
    out_dir = sys.argv[1] if len(sys.argv) > 1 else "."
    tracks = {
        "trinket_music_1.wav": track_oom_pah,
        "trinket_music_2.wav": track_sad_trombone,
        "trinket_music_3.wav": track_music_box,
        "trinket_music_4.wav": track_circus,
    }
    for name, fn in tracks.items():
        write_wav(f"{out_dir}/{name}", fn())
