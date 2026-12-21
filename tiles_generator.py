from PIL import Image, ImageDraw
import os

OUTPUT_DIR = "assets/tiles"
os.makedirs(OUTPUT_DIR, exist_ok=True)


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


# --- ÉLÉMENTS POUR PONTS (WATER + BRIDGE) ---

def generate_pier_booth():
    w, h = 64, 52
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    cx, base_y = 32, h - 2
    # Base wooden booth
    draw_iso_box(
        draw, cx, base_y, half_w=14, half_h=7, height=16,
        top_color=(210, 215, 220, 255),
        left_color=(52, 118, 168, 255),
        right_color=(36, 86, 128, 255),
        outline=(24, 56, 84, 255),
    )
    # Flat awning roof
    draw_iso_box(
        draw, cx, base_y - 16, half_w=17, half_h=8, height=3,
        top_color=(235, 92, 72, 255),
        left_color=(195, 68, 52, 255),
        right_color=(160, 52, 38, 255),
        outline=(95, 30, 22, 255),
                  )
    # Counter window
    draw.polygon(
        [(cx - 10, base_y - 9), (cx - 3, base_y - 5), (cx - 3, base_y - 11), (cx - 10, base_y - 15)],
        fill=(220, 240, 255, 255),
        outline=(24, 56, 84, 255),
    )
    # Small crate beside booth
    draw_iso_box(
        draw, cx + 16, base_y - 4, half_w=5, half_h=3, height=6,
        top_color=(192, 146, 88, 255),
        left_color=(152, 110, 62, 255),
        right_color=(122, 86, 46, 255),
        outline=(70, 48, 26, 255),
              )

    img.save(os.path.join(OUTPUT_DIR, "pier_booth.png"))


def generate_dock_crane():
    w, h = 64, 64
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    cx, base_y = 32, h - 2
    # Heavy base platform
    draw_iso_box(
        draw, cx, base_y, half_w=14, half_h=7, height=5,
        top_color=(130, 136, 142, 255),
        left_color=(96, 102, 108, 255),
        right_color=(76, 80, 86, 255),
        outline=(48, 52, 56, 255),
    )
    # Yellow crane tower
    draw.rectangle([cx - 3, base_y - 44, cx + 2, base_y - 10], fill=(230, 180, 42, 255), outline=(110, 82, 18, 255))
    # Diagonal jib arm
    draw.line([(cx - 1, base_y - 42), (cx + 22, base_y - 54)], fill=(230, 180, 42, 255), width=3)
    draw.line([(cx - 1, base_y - 42), (cx - 12, base_y - 36)], fill=(195, 148, 30, 255), width=3)
    # Cable & small cargo box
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
    w, h = 64, 80
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    cx, base_y = 32, h - 2
    # Stone base
    draw_iso_box(
        draw, cx, base_y, half_w=14, half_h=7, height=6,
        top_color=(170, 174, 178, 255),
        left_color=(130, 134, 138, 255),
        right_color=(102, 106, 110, 255),
        outline=(62, 66, 70, 255),
    )
    # Striped tower segments (white & red)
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

    # Lantern gallery
    draw.rectangle([cx - 7, seg_y - 3, cx + 7, seg_y], fill=(55, 62, 70, 255))
    draw.rectangle([cx - 5, seg_y - 10, cx + 5, seg_y - 3], fill=(255, 238, 132, 255), outline=(80, 72, 42, 255))
    # Red roof cap
    draw.polygon([(cx, seg_y - 18), (cx - 7, seg_y - 10), (cx + 7, seg_y - 10)], fill=(195, 48, 40, 255))

    img.save(os.path.join(OUTPUT_DIR, "lighthouse.png"))


# --- ÉLÉMENTS DE DÉCORATION ---

def generate_tree():
    w, h = 64, 52
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    cx, base_y = 32, h - 4
    # Trunk
    draw.rectangle([cx - 3, base_y - 20, cx + 2, base_y - 4], fill=(118, 78, 44, 255), outline=(72, 46, 26, 255))
    # Foliage layers (crisp pixel-art style ellipses)
    draw.ellipse([cx - 18, base_y - 38, cx + 18, base_y - 12], fill=(48, 118, 42, 255), outline=(28, 72, 24, 255))
    draw.ellipse([cx - 14, base_y - 44, cx + 14, base_y - 20], fill=(72, 152, 54, 255))
    draw.ellipse([cx - 8, base_y - 46, cx + 10, base_y - 30], fill=(102, 182, 72, 255))

    img.save(os.path.join(OUTPUT_DIR, "tree.png"))


def generate_park():
    w, h = 64, 36
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    cx, base_y = 32, h
    # Lush green pad
    draw_iso_diamond(
        draw, cx, base_y - 30, half_w=30, half_h=15,
        fill=(92, 168, 68, 255),
        outline=(56, 108, 42, 255),
                  )
    # Stone cross path
    draw_iso_diamond(
        draw, cx, base_y - 22, half_w=12, half_h=6,
        fill=(196, 192, 180, 255),
                  )
    # Small wooden bench
    draw.rectangle([cx - 6, base_y - 20, cx + 6, base_y - 17], fill=(142, 92, 48, 255))
    # Tiny flower dots
    for fx, fy, color in [
        (cx - 14, base_y - 16, (238, 102, 128, 255)),
        (cx + 12, base_y - 18, (245, 212, 72, 255)),
        (cx - 6, base_y - 8, (238, 102, 128, 255)),
        (cx + 8, base_y - 10, (132, 198, 245, 255)),
    ]:
        draw.rectangle([fx, fy, fx + 2, fy + 2], fill=color)

    img.save(os.path.join(OUTPUT_DIR, "park.png"))


def generate_fountain():
    w, h = 64, 48
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    cx, base_y = 32, h - 2
    # Stone basin
    draw_iso_box(
        draw, cx, base_y, half_w=20, half_h=10, height=7,
        top_color=(196, 200, 205, 255),
        left_color=(152, 156, 162, 255),
        right_color=(122, 126, 132, 255),
        outline=(72, 76, 82, 255),
    )
    # Water inside basin
    draw_iso_diamond(
        draw, cx, base_y - 24, half_w=15, half_h=7,
        fill=(86, 178, 228, 255),
                  )
    # Center pedestal
    draw.rectangle([cx - 3, base_y - 34, cx + 3, base_y - 18], fill=(182, 186, 192, 255), outline=(92, 96, 102, 255))
    # Water spray
    draw.line([(cx, base_y - 36), (cx - 6, base_y - 26)], fill=(182, 232, 255, 255), width=2)
    draw.line([(cx, base_y - 36), (cx + 6, base_y - 26)], fill=(182, 232, 255, 255), width=2)
    draw.rectangle([cx - 1, base_y - 40, cx + 1, base_y - 35], fill=(215, 245, 255, 255))

    img.save(os.path.join(OUTPUT_DIR, "fountain.png"))


def generate_statue():
    w, h = 64, 56
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    cx, base_y = 32, h - 2
    # Pedestal
    draw_iso_box(
        draw, cx, base_y, half_w=12, half_h=6, height=16,
        top_color=(205, 208, 212, 255),
        left_color=(165, 168, 174, 255),
        right_color=(135, 138, 144, 255),
        outline=(78, 82, 88, 255),
    )
    # Bronze/gold figure silhouette
    body_y = base_y - 22
    draw.rectangle([cx - 5, body_y - 18, cx + 5, body_y - 2], fill=(208, 172, 82, 255), outline=(112, 88, 36, 255))
    draw.ellipse([cx - 4, body_y - 27, cx + 4, body_y - 18], fill=(228, 194, 102, 255), outline=(112, 88, 36, 255))
    # Raised arm holding a star/torch
    draw.line([(cx + 5, body_y - 14), (cx + 11, body_y - 24)], fill=(208, 172, 82, 255), width=2)
    draw.rectangle([cx + 10, body_y - 27, cx + 12, body_y - 24], fill=(255, 232, 128, 255))

    img.save(os.path.join(OUTPUT_DIR, "statue.png"))


if __name__ == "__main__":
    generate_pier_booth()
    generate_dock_crane()
    generate_lighthouse()
    generate_tree()
    generate_park()
    generate_fountain()
    generate_statue()
    print(f"Generated 7 tiles in {OUTPUT_DIR}/")
