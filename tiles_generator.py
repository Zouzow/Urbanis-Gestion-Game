from PIL import Image, ImageDraw
import os

OUTPUT_DIR = "assets/tiles"
os.makedirs(OUTPUT_DIR, exist_ok=True)

TILE_W = 64
TILE_H = 32
SLAB_H = 4


def draw_iso_diamond(draw, cx, top_y, half_w, half_h, fill, outline=None):
  pts = [
    (cx, top_y),
    (cx + half_w, top_y + half_h),
    (cx, top_y + half_h * 2),
    (cx - half_w, top_y + half_h),
  ]
  draw.polygon(pts, fill=fill, outline=outline)


def draw_iso_box(draw, cx, base_y, half_w, half_h, height, top_color, left_color, right_color, outline=None):
  top_y = base_y - height - half_h * 2
  mid_y = base_y - height - half_h
  bot_y = base_y - height

  draw.polygon(
    [(cx - half_w, mid_y), (cx, bot_y), (cx, base_y), (cx - half_w, base_y - half_h)],
    fill=left_color,
    outline=outline,
  )
  draw.polygon(
    [(cx, bot_y), (cx + half_w, mid_y), (cx + half_w, base_y - half_h), (cx, base_y)],
    fill=right_color,
    outline=outline,
  )
  draw.polygon(
    [(cx, top_y), (cx + half_w, mid_y), (cx, bot_y), (cx - half_w, mid_y)],
    fill=top_color,
    outline=outline,
  )


def tile_base_y(canvas_h, half_h, on_slab=True):
  # Le losange logique 64x32 a son centre en (32, canvas_h - 16).
  # Si l'objet repose sur une dalle (concrete_slab/bridge), on le remonte de SLAB_H (4 px).
  center_y = canvas_h - (TILE_H // 2) - (SLAB_H if on_slab else 0)
  return center_y + half_h


# --- COUCHES 1 (DALLES PLEIN LOSANGE) ---

def generate_concrete_slab():
  w, h = TILE_W, 36
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx, base_y = w // 2, h
  half_w, half_h = 31, 15
  draw_iso_box(
    draw, cx, base_y, half_w, half_h, height=SLAB_H,
    top_color=(182, 187, 192, 255),
    left_color=(132, 137, 142, 255),
    right_color=(106, 111, 116, 255),
    outline=(70, 75, 80, 255),
  )

  # Joints de dalle subtils
  top_y = base_y - SLAB_H - half_h * 2
  mid_y = base_y - SLAB_H - half_h
  draw.line([(cx - 15, top_y + 8), (cx + 16, mid_y + 7)], fill=(152, 157, 162, 255))
  draw.line([(cx + 15, top_y + 8), (cx - 16, mid_y + 7)], fill=(152, 157, 162, 255))

  img.save(os.path.join(OUTPUT_DIR, "concrete_slab.png"))


def generate_bridge():
  w, h = TILE_W, 36
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx, base_y = w // 2, h
  half_w, half_h = 31, 15
  draw_iso_box(
    draw, cx, base_y, half_w, half_h, height=SLAB_H,
    top_color=(175, 128, 78, 255),
    left_color=(122, 84, 48, 255),
    right_color=(98, 66, 38, 255),
    outline=(60, 40, 22, 255),
  )

  top_y = base_y - SLAB_H - half_h * 2
  for i in range(1, 7):
    t = i / 7.0
    x1 = int(cx - half_w * (1 - t))
    y1 = int(top_y + half_h * (1 - t))
    x2 = int(cx + half_w * t)
    y2 = int(top_y + half_h * t)
    draw.line([(x1, y1), (x2, y2)], fill=(138, 96, 56, 255))

  # Petits poteaux aux coins
  for px, py in [(cx - 26, base_y - 19), (cx + 26, base_y - 19), (cx, base_y - 4)]:
    draw.rectangle([px - 1, py - 4, px + 1, py], fill=(95, 62, 34, 255))

  img.save(os.path.join(OUTPUT_DIR, "bridge.png"))


# --- COUCHE 2 SUR TERRE (sans dalle, on_slab=False) ---

def generate_farm():
  w, h = TILE_W, 48
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx = w // 2
  half_w, half_h = 30, 15
  base_y = tile_base_y(h, half_h, on_slab=False)
  top_y = base_y - half_h * 2

  # Parcelle de terre labourée (légèrement en relief 2 px)
  draw_iso_box(
    draw, cx, base_y, half_w=half_w, half_h=half_h, height=2,
    top_color=(122, 82, 46, 255),
    left_color=(96, 62, 34, 255),
    right_color=(78, 50, 26, 255),
    outline=(58, 36, 18, 255),
  )

  # Sillons sombres + rangées de blé dense en isométrie
  for i in range(-2, 3):
    # Décalage perpendiculaire aux sillons
    ox = i * 5
    oy = i * 2
    sx = cx - 18 + ox
    sy = top_y + 16 + oy
    ex = cx + 6 + ox
    ey = top_y + 4 + oy

    # Sillon de terre foncée
    draw.line([(sx, sy), (ex, ey)], fill=(92, 58, 30, 255), width=2)

    # Épis de blé / jeunes pousses le long du sillon
    steps = 7
    for s in range(steps):
      t = s / (steps - 1)
      px = int(sx + (ex - sx) * t)
      py = int(sy + (ey - sy) * t)
      # Tige verte
      draw.line([(px, py), (px, py - 3)], fill=(96, 156, 48, 255), width=1)
      # Épi doré
      draw.rectangle([px - 1, py - 5, px, py - 3], fill=(232, 198, 68, 255))
      draw.point((px, py - 6), fill=(248, 224, 112, 255))

  # Petit cabanon en bois dans le coin arrière-droit
  shed_cx, shed_base_y = cx + 10, base_y - 12
  draw_iso_box(
    draw, shed_cx, shed_base_y, half_w=6, half_h=3, height=7,
    top_color=(168, 72, 56, 255),
    left_color=(172, 122, 74, 255),
    right_color=(138, 96, 56, 255),
    outline=(72, 46, 24, 255),
  )

  # Poteaux de clôture discrets à l'avant
  for fx, fy in [(cx - 24, base_y - 14), (cx - 12, base_y - 8), (cx, base_y - 2), (cx + 12, base_y - 8)]:
    draw.rectangle([fx, fy - 4, fx + 1, fy], fill=(142, 98, 56, 255))

  img.save(os.path.join(OUTPUT_DIR, "farm.png"))


def generate_tree():
  w, h = TILE_W, 64
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx = w // 2
  # Base du tronc exactement au centre du losange au sol (on_slab=False)
  trunk_base_y = tile_base_y(h, 0, on_slab=False)
  draw.rectangle([cx - 3, trunk_base_y - 18, cx + 2, trunk_base_y], fill=(118, 78, 44, 255), outline=(72, 46, 26, 255))
  draw.ellipse([cx - 18, trunk_base_y - 36, cx + 18, trunk_base_y - 10], fill=(48, 118, 42, 255), outline=(28, 72, 24, 255))
  draw.ellipse([cx - 14, trunk_base_y - 42, cx + 14, trunk_base_y - 18], fill=(72, 152, 54, 255))
  draw.ellipse([cx - 8, trunk_base_y - 44, cx + 10, trunk_base_y - 28], fill=(102, 182, 72, 255))

  img.save(os.path.join(OUTPUT_DIR, "tree.png"))


# --- COUCHE 2 SUR DALLE (concrete_slab / bridge, on_slab=True) ---

def generate_park():
  w, h = TILE_W, 40
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx = w // 2
  half_w, half_h = 29, 14
  base_y = tile_base_y(h, half_h, on_slab=True)

  draw_iso_diamond(
    draw, cx, base_y - half_h * 2, half_w=half_w, half_h=half_h,
    fill=(92, 168, 68, 255),
    outline=(56, 108, 42, 255),
  )
  draw_iso_diamond(
    draw, cx, base_y - half_h - 6, half_w=12, half_h=6,
    fill=(196, 192, 180, 255),
  )
  draw.rectangle([cx - 6, base_y - half_h - 4, cx + 6, base_y - half_h - 1], fill=(142, 92, 48, 255))
  for fx, fy, color in [
    (cx - 14, base_y - 14, (238, 102, 128, 255)),
    (cx + 12, base_y - 16, (245, 212, 72, 255)),
    (cx - 6, base_y - 6, (238, 102, 128, 255)),
    (cx + 8, base_y - 8, (132, 198, 245, 255)),
  ]:
    draw.rectangle([fx, fy, fx + 2, fy + 2], fill=color)

  img.save(os.path.join(OUTPUT_DIR, "park.png"))


def generate_house():
  w, h = TILE_W, 72
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx = w // 2
  half_w, half_h = 18, 9
  base_y = tile_base_y(h, half_h, on_slab=True)

  draw_iso_box(
    draw, cx, base_y, half_w=half_w, half_h=half_h, height=19,
    top_color=(230, 222, 205, 255),
    left_color=(215, 206, 188, 255),
    right_color=(180, 170, 152, 255),
    outline=(95, 88, 76, 255),
  )

  roof_base = base_y - 19
  roof_top = (cx, roof_base - 22)
  left_eave = (cx - 20, roof_base - 9)
  front_eave = (cx, roof_base + 1)
  right_eave = (cx + 20, roof_base - 9)

  draw.polygon([roof_top, left_eave, front_eave], fill=(185, 68, 52, 255), outline=(105, 36, 28, 255))
  draw.polygon([roof_top, front_eave, right_eave], fill=(150, 52, 40, 255), outline=(105, 36, 28, 255))

  draw.polygon(
    [(cx - 11, base_y - 5), (cx - 6, base_y - 2), (cx - 6, base_y - 11), (cx - 11, base_y - 14)],
    fill=(102, 64, 38, 255),
  )
  draw.polygon(
    [(cx + 6, base_y - 13), (cx + 12, base_y - 16), (cx + 12, base_y - 10), (cx + 6, base_y - 7)],
    fill=(130, 195, 230, 255),
    outline=(80, 110, 130, 255),
  )

  img.save(os.path.join(OUTPUT_DIR, "house.png"))


def generate_skyscraper():
  w, h = TILE_W, 112
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx = w // 2
  half_w, half_h = 18, 9
  base_y = tile_base_y(h, half_h, on_slab=True)

  draw_iso_box(
    draw, cx, base_y, half_w=half_w, half_h=half_h, height=62,
    top_color=(165, 195, 215, 255),
    left_color=(105, 145, 178, 255),
    right_color=(72, 108, 142, 255),
    outline=(42, 64, 86, 255),
  )

  for floor in range(1, 10):
    fy = base_y - floor * 6
    for col in range(0, 3):
      wx = cx - 14 + col * 5
      wy = fy - 7 + col * 2
      draw.rectangle([wx, wy - 2, wx + 2, wy], fill=(195, 230, 250, 255))
    for col in range(0, 3):
      wx = cx + 4 + col * 5
      wy = fy - 3 - col * 2
      draw.rectangle([wx, wy - 2, wx + 2, wy], fill=(155, 200, 230, 255))

  draw_iso_box(
    draw, cx, base_y - 64, half_w=7, half_h=4, height=6,
    top_color=(190, 200, 210, 255),
    left_color=(140, 150, 160, 255),
    right_color=(110, 120, 130, 255),
  )
  draw.line([(cx, base_y - 74), (cx, base_y - 88)], fill=(60, 68, 76, 255), width=2)
  draw.point((cx, base_y - 89), fill=(220, 50, 50, 255))

  img.save(os.path.join(OUTPUT_DIR, "skyscraper.png"))


def generate_pier_booth():
  w, h = TILE_W, 64
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx = w // 2
  half_w, half_h = 14, 7
  base_y = tile_base_y(h, half_h, on_slab=True)

  draw_iso_box(
    draw, cx, base_y, half_w=half_w, half_h=half_h, height=16,
    top_color=(210, 215, 220, 255),
    left_color=(52, 118, 168, 255),
    right_color=(36, 86, 128, 255),
    outline=(24, 56, 84, 255),
  )
  draw_iso_box(
    draw, cx, base_y - 16, half_w=17, half_h=8, height=3,
    top_color=(235, 92, 72, 255),
    left_color=(195, 68, 52, 255),
    right_color=(160, 52, 38, 255),
    outline=(95, 30, 22, 255),
  )
  draw.polygon(
    [(cx - 10, base_y - 9), (cx - 3, base_y - 5), (cx - 3, base_y - 11), (cx - 10, base_y - 15)],
    fill=(220, 240, 255, 255),
    outline=(24, 56, 84, 255),
  )
  draw_iso_box(
    draw, cx + 16, base_y - 4, half_w=5, half_h=3, height=6,
    top_color=(192, 146, 88, 255),
    left_color=(152, 110, 62, 255),
    right_color=(122, 86, 46, 255),
    outline=(70, 48, 26, 255),
  )

  img.save(os.path.join(OUTPUT_DIR, "pier_booth.png"))


def generate_dock_crane():
  w, h = TILE_W, 76
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx = w // 2
  half_w, half_h = 14, 7
  base_y = tile_base_y(h, half_h, on_slab=True)

  draw_iso_box(
    draw, cx, base_y, half_w=half_w, half_h=half_h, height=5,
    top_color=(130, 136, 142, 255),
    left_color=(96, 102, 108, 255),
    right_color=(76, 80, 86, 255),
    outline=(48, 52, 56, 255),
  )
  draw.rectangle([cx - 3, base_y - 44, cx + 2, base_y - 10], fill=(230, 180, 42, 255), outline=(110, 82, 18, 255))
  draw.line([(cx - 1, base_y - 42), (cx + 22, base_y - 54)], fill=(230, 180, 42, 255), width=3)
  draw.line([(cx - 1, base_y - 42), (cx - 12, base_y - 36)], fill=(195, 148, 30, 255), width=3)
  draw.line([(cx + 20, base_y - 52), (cx + 20, base_y - 30)], fill=(45, 48, 52, 255), width=1)
  draw_iso_box(
    draw, cx + 20, base_y - 22, half_w=5, half_h=3, height=6,
    top_color=(188, 92, 62, 255),
    left_color=(152, 68, 44, 255),
    right_color=(120, 52, 32, 255),
    outline=(68, 30, 18, 255),
  )

  img.save(os.path.join(OUTPUT_DIR, "dock_crane.png"))


def generate_lighthouse():
  w, h = TILE_W, 96
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx = w // 2
  half_w, half_h = 14, 7
  base_y = tile_base_y(h, half_h, on_slab=True)

  draw_iso_box(
    draw, cx, base_y, half_w=half_w, half_h=half_h, height=6,
    top_color=(170, 174, 178, 255),
    left_color=(130, 134, 138, 255),
    right_color=(102, 106, 110, 255),
    outline=(62, 66, 70, 255),
  )
  colors = [
    ((238, 238, 235, 255), (210, 210, 206, 255)),
    ((205, 58, 48, 255), (168, 42, 34, 255)),
    ((238, 238, 235, 255), (210, 210, 206, 255)),
    ((205, 58, 48, 255), (168, 42, 34, 255)),
  ]
  seg_y = base_y - 12
  for i, (left_c, right_c) in enumerate(colors):
    hw = 9 - i
    draw.rectangle([cx - hw, seg_y - 11, cx, seg_y], fill=left_c)
    draw.rectangle([cx, seg_y - 11, cx + hw, seg_y], fill=right_c)
    seg_y -= 11

  draw.rectangle([cx - 7, seg_y - 3, cx + 7, seg_y], fill=(55, 62, 70, 255))
  draw.rectangle([cx - 5, seg_y - 10, cx + 5, seg_y - 3], fill=(255, 238, 132, 255), outline=(80, 72, 42, 255))
  draw.polygon([(cx, seg_y - 18), (cx - 7, seg_y - 10), (cx + 7, seg_y - 10)], fill=(195, 48, 40, 255))

  img.save(os.path.join(OUTPUT_DIR, "lighthouse.png"))


def generate_fountain():
  w, h = TILE_W, 60
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx = w // 2
  half_w, half_h = 19, 9
  base_y = tile_base_y(h, half_h, on_slab=True)

  draw_iso_box(
    draw, cx, base_y, half_w=half_w, half_h=half_h, height=7,
    top_color=(196, 200, 205, 255),
    left_color=(152, 156, 162, 255),
    right_color=(122, 126, 132, 255),
    outline=(72, 76, 82, 255),
  )
  draw_iso_diamond(
    draw, cx, base_y - 23, half_w=14, half_h=7,
    fill=(86, 178, 228, 255),
  )
  draw.rectangle([cx - 3, base_y - 33, cx + 3, base_y - 17], fill=(182, 186, 192, 255), outline=(92, 96, 102, 255))
  draw.line([(cx, base_y - 35), (cx - 6, base_y - 25)], fill=(182, 232, 255, 255), width=2)
  draw.line([(cx, base_y - 35), (cx + 6, base_y - 25)], fill=(182, 232, 255, 255), width=2)
  draw.rectangle([cx - 1, base_y - 39, cx + 1, base_y - 34], fill=(215, 245, 255, 255))

  img.save(os.path.join(OUTPUT_DIR, "fountain.png"))


def generate_statue():
  w, h = TILE_W, 72
  img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
  draw = ImageDraw.Draw(img)

  cx = w // 2
  half_w, half_h = 12, 6
  base_y = tile_base_y(h, half_h, on_slab=True)

  draw_iso_box(
    draw, cx, base_y, half_w=half_w, half_h=half_h, height=16,
    top_color=(205, 208, 212, 255),
    left_color=(165, 168, 174, 255),
    right_color=(135, 138, 144, 255),
    outline=(78, 82, 88, 255),
  )
  body_y = base_y - 22
  draw.rectangle([cx - 5, body_y - 18, cx + 5, body_y - 2], fill=(208, 172, 82, 255), outline=(112, 88, 36, 255))
  draw.ellipse([cx - 4, body_y - 27, cx + 4, body_y - 18], fill=(228, 194, 102, 255), outline=(112, 88, 36, 255))
  draw.line([(cx + 5, body_y - 14), (cx + 11, body_y - 24)], fill=(208, 172, 82, 255), width=2)
  draw.rectangle([cx + 10, body_y - 27, cx + 12, body_y - 24], fill=(255, 232, 128, 255))

  img.save(os.path.join(OUTPUT_DIR, "statue.png"))


if __name__ == "__main__":
  generate_concrete_slab()
  generate_bridge()
  generate_farm()
  generate_tree()
  generate_park()
  generate_house()
  generate_skyscraper()
  generate_pier_booth()
  generate_dock_crane()
  generate_lighthouse()
  generate_fountain()
  generate_statue()
  print(f"Generated 12 centered tiles in {OUTPUT_DIR}/")
