# -*- coding: utf-8 -*-
"""生成 3 张演示用的占位图，放到 Spring Boot 的静态资源目录，浏览器可直接访问 /files/xxx.jpg"""
import os
from PIL import Image, ImageDraw, ImageFont

OUT = r"E:\影点\server\src\main\resources\static\files"
os.makedirs(OUT, exist_ok=True)

FONT_PATH = r"C:\Windows\Fonts\msyh.ttc"

def make(path, text, sub, c1, c2, w=1200, h=800):
    img = Image.new("RGB", (w, h))
    d = ImageDraw.Draw(img)
    # 竖向渐变
    for y in range(h):
        t = y / (h - 1)
        r = int(c1[0] + (c2[0] - c1[0]) * t)
        g = int(c1[1] + (c2[1] - c1[1]) * t)
        b = int(c1[2] + (c2[2] - c1[2]) * t)
        d.line([(0, y), (w, y)], fill=(r, g, b))
    try:
        f1 = ImageFont.truetype(FONT_PATH, 96)
        f2 = ImageFont.truetype(FONT_PATH, 40)
    except Exception:
        f1 = f2 = ImageFont.load_default()
    d.text((w // 2, h // 2 - 40), text, font=f1, anchor="mm", fill=(255, 255, 255))
    d.text((w // 2, h // 2 + 70), sub, font=f2, anchor="mm", fill=(235, 235, 235))
    img.save(path, "JPEG", quality=85)
    print("生成:", path)

make(os.path.join(OUT, "demo1.jpg"), "外滩的第七次日落", "上海 · 滨江步道", (28, 52, 92), (226, 138, 84))
make(os.path.join(OUT, "demo2.jpg"), "武康路的春天", "上海 · 梧桐区", (86, 120, 96), (214, 205, 160))
make(os.path.join(OUT, "demo3.jpg"), "陆家嘴的蓝调", "上海 · 滨江大道", (18, 30, 58), (74, 106, 150))
