import sys, os
sys.path.insert(0, os.path.join("..", "model-preview"))
import render_model as rm
from PIL import Image

m = rm.collect(os.path.join("..", "..", "dungeon-manager", "src", "main", "resources",
                            "assets", "dungeonmanager", "models", "item", "music_box.json"))
a = rm.render(m, label="gui (30,225)", rx=30, ry=225, px_per_unit=22)
b = rm.render(m, label="side (18,145)", rx=18, ry=145, px_per_unit=22)
sheet = Image.new("RGB", (a.width + b.width, max(a.height, b.height)), (20, 20, 20))
sheet.paste(a, (0, 0)); sheet.paste(b, (a.width, 0))
sheet.save("music_box_preview.png")
print("saved music_box_preview.png")
