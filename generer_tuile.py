from pathlib import Path
import random
from PIL import Image

WIDTH, HEIGHT = 64, 48
TOP_HEIGHT = 32
SIDE_HEIGHT = 16


def is_in_top_diamond(x: int, y: int) -> bool:
  """Détermine si le pixel (x, y) appartient au losange supérieur 64x32."""
  if y < 0 or y >= TOP_HEIGHT:
    return False
  # Demi-largeur qui s'ouvre de 0 à 15, puis se referme de 16 à 31
  dist_from_mid_y = y if y < 16 else (31 - y)
  min_x = 30 - 2 * dist_from_mid_y
  max_x = 33 + 2 * dist_from_mid_y
  return min_x <= x <= max_x


def get_side_info(x: int, y: int):
  """
  Renvoie (face, profondeur_sous_le_bord) pour les faces latérales :
  - face = 'left' ou 'right' si le pixel appartient à un flanc du bloc
  - profondeur = distance verticale (0 à 15) depuis l'arête basse du losange
  """
  if 0 <= x < 32:
    # Arête basse gauche du losange (suit la descente de 16 à 31)
    edge_y = 16 + (x // 2)
    depth = y - edge_y
    if 0 <= depth < SIDE_HEIGHT:
      return ("left", depth)
  elif 32 <= x < 64:
    # Arête basse droite du losange (remonte de 31 à 16)
    edge_y = 31 - ((x - 32) // 2)
    depth = y - edge_y
    if 0 <= depth < SIDE_HEIGHT:
      return ("right", depth)
  return (None, -1)


def generate_terre_tile(seed: int = 42) -> Image.Image:
  """Génère tile_terre.png : herbe nuancée + flancs en terre avec rebord d'herbe."""
  rng = random.Random(seed)
  img = Image.new("RGBA", (WIDTH, HEIGHT), (0, 0, 0, 0))
  pixels = img.load()

  # Palette Herbe (face supérieure)
  grass_base = (106, 176, 76, 255)
  grass_light = (132, 204, 92, 255)
  grass_dark = (82, 148, 58, 255)
  grass_edge_hi = (154, 222, 108, 255)

  # Palette Terre & Rebord (face gauche plus éclairée, droite plus sombre)
  grass_lip_left = (88, 156, 62, 255)
  grass_lip_right = (64, 122, 46, 255)

  dirt_left_base = (138, 92, 58, 255)
  dirt_left_light = (158, 110, 72, 255)
  dirt_left_dark = (112, 72, 44, 255)

  dirt_right_base = (104, 68, 42, 255)
  dirt_right_light = (124, 82, 52, 255)
  dirt_right_dark = (84, 52, 32, 255)

  outline_bottom = (58, 36, 22, 255)

  # Texture du losange d'herbe
  for y in range(TOP_HEIGHT):
    for x in range(WIDTH):
      if is_in_top_diamond(x, y):
        r = rng.random()
        if r < 0.14:
          pixels[x, y] = grass_light
        elif r < 0.28:
          pixels[x, y] = grass_dark
        else:
          pixels[x, y] = grass_base

        # Fin reflet de lumière sur les arêtes supérieures
        if not is_in_top_diamond(x, y - 1) and y < 16:
          pixels[x, y] = grass_edge_hi

  # Texture des faces latérales (terre + rebord d'herbe irrégulier)
  for x in range(WIDTH):
    # Variation de l'épaisseur du rebord d'herbe (2 à 3 px)
    lip_thickness = 2 + (1 if (x % 5 in (0, 2)) else 0)
    for y in range(16, HEIGHT):
      face, depth = get_side_info(x, y)
      if face is None:
        continue

      # Arête centrale verticale légèrement marquée
      is_center_seam = (x == 31 or x == 32)

      if depth == SIDE_HEIGHT - 1:
        pixels[x, y] = outline_bottom
      elif depth < lip_thickness:
        if face == "left":
          pixels[x, y] = grass_lip_left if depth == 0 else grass_dark
        else:
          pixels[x, y] = grass_lip_right
      else:
        r = rng.random()
        if face == "left":
          if is_center_seam:
            pixels[x, y] = dirt_left_dark
          elif r < 0.15:
            pixels[x, y] = dirt_left_light
          elif r < 0.30:
            pixels[x, y] = dirt_left_dark
          else:
            pixels[x, y] = dirt_left_base
        else:
          if is_center_seam:
            pixels[x, y] = dirt_right_dark
          elif r < 0.12:
            pixels[x, y] = dirt_right_light
          elif r < 0.30:
            pixels[x, y] = dirt_right_dark
          else:
            pixels[x, y] = dirt_right_base

  return img


def generate_eau_tile(seed: int = 99) -> Image.Image:
  """Génère tile_eau.png : eau océan nuancée avec reflets de vagues + flancs sombres."""
  rng = random.Random(seed)
  img = Image.new("RGBA", (WIDTH, HEIGHT), (0, 0, 0, 0))
  pixels = img.load()

  # Palette Eau (face supérieure)
  water_base = (41, 128, 185, 255)
  water_mid = (52, 152, 219, 255)
  water_light = (130, 204, 242, 255)
  water_foam = (195, 232, 252, 255)

  # Palette Flancs d'eau
  side_left_base = (30, 96, 146, 255)
  side_left_light = (42, 118, 174, 255)
  side_right_base = (22, 74, 116, 255)
  side_right_dark = (16, 56, 90, 255)

  # Petits motifs de vagues isométriques
  wave_offsets = [(14, 10), (26, 7), (36, 14), (20, 20), (34, 23), (28, 16)]

  for y in range(TOP_HEIGHT):
    for x in range(WIDTH):
      if is_in_top_diamond(x, y):
        r = rng.random()
        if r < 0.18:
          pixels[x, y] = water_mid
        else:
          pixels[x, y] = water_base

        # Légère bordure claire sur les arêtes avant
        if not is_in_top_diamond(x, y + 1) and y >= 16:
          pixels[x, y] = water_light

  # Dessin des reflets de vagues en pixel art
  for wx, wy in wave_offsets:
    for dx in range(6):
      px = wx + dx
      py = wy + (1 if dx in (2, 3) else 0)
      if is_in_top_diamond(px, py):
        pixels[px, py] = water_foam if dx in (1, 2) else water_light

  # Faces latérales plus sombres
  for x in range(WIDTH):
    for y in range(16, HEIGHT):
      face, depth = get_side_info(x, y)
      if face is None:
        continue

      is_bottom = (depth == SIDE_HEIGHT - 1)
      if face == "left":
        if is_bottom:
          pixels[x, y] = side_right_dark
        elif depth == 0:
          pixels[x, y] = water_mid
        elif (x + depth) % 9 == 0:
          pixels[x, y] = side_left_light
        else:
          pixels[x, y] = side_left_base
      else:
        if is_bottom or x == 32:
          pixels[x, y] = side_right_dark
        elif depth == 0:
          pixels[x, y] = side_left_base
        else:
          pixels[x, y] = side_right_base

  return img


def main() -> None:
  downloads_dir = Path.home() / "Downloads"
  downloads_dir.mkdir(parents=True, exist_ok=True)

  terre_path = downloads_dir / "tile_terre.png"
  eau_path = downloads_dir / "tile_eau.png"

  terre_img = generate_terre_tile()
  eau_img = generate_eau_tile()

  terre_img.save(terre_path, format="PNG")
  eau_img.save(eau_path, format="PNG")

  print(f"Tuile terre enregistrée : {terre_path.resolve()}")
  print(f"Tuile eau enregistrée   : {eau_path.resolve()}")


if __name__ == "__main__":
  main()
