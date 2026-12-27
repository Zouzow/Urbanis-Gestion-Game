# Guide : créer sa propre carte Urbanis avec Tiled

Ce guide explique comment créer une carte jouable avec l'éditeur [Tiled](https://www.mapeditor.org/), puis comment ajouter de nouveaux bâtiments et de nouveaux sols. **Tout se fait dans Tiled, sans écrire une ligne de Java.**

Il faut Tiled 1.10 ou plus récent (la carte fournie a été faite avec Tiled 1.12.2). Les noms de menus sont ceux de la version anglaise de Tiled 1.12.

## En bref : une carte jouable en 5 étapes

1. *File > New > New Map…* : orientation **Isometric**, format **CSV**, tuiles **64 × 32** px. Enregistrer la carte dans `assets/maps`, par exemple `assets/maps/ma_carte.tmx`.
2. *Map > Add External Tileset…* : choisir `assets/tilesets/advanced_first_tileset.tsx`.
3. Renommer le calque de tuiles en **`ground`**, puis le remplir entièrement de sols (`LAND`, `WATER`).
4. *Map > Map Properties…* : ajouter `mapName` (string), `startingBalance` (int), `incomeInterval` (float) et `goalBalance` (int).
5. Lancer : `sh run.sh maps/ma_carte.tmx`, ou `run.bat maps\ma_carte.tmx` sous Windows. Si la carte contient une erreur, le message dit quoi corriger.

La suite du guide détaille ces étapes (sections 1 à 5), explique comment ajouter un bâtiment ou un sol (sections 6 à 8) et sert de référence (sections 9 à 12).

## Sommaire

1. [Principe du jeu](#1-principe-du-jeu)
2. [Créer une carte avec le tileset fourni](#2-créer-une-carte-avec-le-tileset-fourni)
3. [Les réglages de la partie](#3-les-réglages-de-la-partie)
4. [Poser des éléments dès le départ](#4-poser-des-éléments-dès-le-départ)
5. [Lancer la carte](#5-lancer-la-carte)
6. [Ajouter un nouvel élément](#6-ajouter-un-nouvel-élément)
7. [Ajouter un nouveau sol](#7-ajouter-un-nouveau-sol)
8. [Créer son propre tileset](#8-créer-son-propre-tileset)
9. [Règles des images](#9-règles-des-images)
10. [Référence : propriétés et interprétation par le moteur](#10-référence--propriétés-et-interprétation-par-le-moteur)
11. [Messages d'erreur](#11-messages-derreur)
12. [Check-list](#12-check-list)

## 1. Principe du jeu

Une carte est une grille de cases isométriques. Chaque case a trois couches :

| Couche | Contenu | Exemples |
| :-- | :-- | :-- |
| 0 : sol | Fixé par la carte, indestructible | `LAND` (terre), `WATER` (eau) |
| 1 : infrastructure | Construite par le joueur | `CONCRETE` (béton), `BRIDGE` (pont) |
| 2 : construction | Construite par le joueur | `HOUSE`, `FARM`, `LIGHTHOUSE`… |

Chaque élément constructible (couches 1 et 2) déclare **le sol** et **l'infrastructure** qu'il exige. Par exemple, une maison exige `LAND` et `CONCRETE` : elle ne se pose que sur une case de terre déjà bétonnée. `EMPTY` signifie « couche 1 vide ». On ne pose rien sur une case dont la couche 2 est occupée, ni en couche 2 ni en couche 1.

Le joueur commence avec de l'or, et chaque construction coûte son prix. À intervalle régulier, chaque bâtiment producteur rapporte son revenu. Toutes ces valeurs viennent de Tiled :

- **les réglages de la partie** sont des propriétés de la carte (section 3) ;
- **les sols et les éléments** sont des tuiles d'un tileset, décrites par des propriétés personnalisées (section 10).

## 2. Créer une carte avec le tileset fourni

Le dépôt fournit un tileset prêt à l'emploi, `assets/tilesets/advanced_first_tileset.tsx`, avec 2 sols et 12 éléments. Il suffit de le réutiliser.

**1. Créer la carte.** Ouvrir *File > New > New Map…* et régler :

| Réglage | Valeur |
| :-- | :-- |
| Orientation | **Isometric** (et non *Orthogonal*, ni *Isometric (Staggered)*) |
| Tile layer format | **CSV** (ou *Base64 (zlib)*, mais pas *Zstandard*) |
| Map size | **Fixed** (et non *Infinite*), par exemple 20 × 20 tuiles |
| Tile size | **64 × 32** px |

**2. L'enregistrer dans `assets/maps`.** Choisir *File > Save As…* et enregistrer par exemple `assets/maps/ma_carte.tmx`. La carte, son tileset et ses images doivent tous être dans le dossier `assets`, sinon le jeu ne les trouve pas.

**3. Ajouter le tileset.** Ouvrir *Map > Add External Tileset…* et choisir `assets/tilesets/advanced_first_tileset.tsx`. Les 14 tuiles apparaissent dans le panneau *Tilesets*.

**4. Nommer le calque de sol.** Dans le panneau *Layers*, renommer le calque créé par Tiled (*Tile Layer 1*) en **`ground`**, avec un double-clic. Le nom doit être exactement celui-ci, en minuscules.

**5. Peindre le sol.** Sélectionner la tuile `LAND` dans le tileset, puis l'outil *Bucket Fill* (touche `F`) et cliquer dans la carte : toute la carte devient de la terre. Avec l'outil *Stamp Brush* (touche `B`) et la tuile `WATER`, dessiner ensuite des lacs et des rivières. **Chaque case du calque `ground` doit contenir un sol**, et uniquement un sol.

**6. Renseigner les réglages de la partie** (section 3).

**7. Enregistrer** (*Ctrl+S*), puis lancer la carte (section 5).

## 3. Les réglages de la partie

Ouvrir *Map > Map Properties…*. Dans le panneau *Properties*, sous *Custom Properties*, ajouter ces 4 propriétés avec le bouton **+** (*Add Property*). Le nom et le type se choisissent dans la fenêtre qui s'ouvre.

| Nom | Type | Rôle | Contrainte |
| :-- | :-- | :-- | :-- |
| `mapName` | string | Nom affiché en haut de l'écran | non vide |
| `startingBalance` | int | Or au début de la partie | 0 ou plus |
| `incomeInterval` | float | Temps entre deux versements des revenus, en secondes | strictement positif |
| `goalBalance` | int | Or à atteindre pour gagner ; `0` = partie sans fin | 0 ou plus |

Exemple, la carte fournie : `mapName` = `Riverside`, `startingBalance` = `1000`, `incomeInterval` = `2`, `goalBalance` = `10000`.

Ces propriétés vont dans les propriétés **de la carte**, pas dans celles d'un calque. Les noms respectent les majuscules et les minuscules.

## 4. Poser des éléments dès le départ

Facultatif. Pour que la partie commence avec un village déjà construit, ajouter deux calques de tuiles avec *Layer > New > Tile Layer*, et les nommer exactement :

| Calque | Contient |
| :-- | :-- |
| `infrastructure` | des éléments de couche 1 (`CONCRETE`, `BRIDGE`…) |
| `construction` | des éléments de couche 2 (`HOUSE`, `FARM`…) |

Placer ces calques au-dessus de `ground` dans le panneau *Layers*, pour que l'aperçu de Tiled ressemble au jeu.

Les éléments peints dans ces calques sont posés **gratuitement** au lancement, mais ils suivent **les mêmes règles** qu'une construction du joueur. Une maison dans `construction` doit donc avoir un béton à la même case dans `infrastructure`, sur un sol `LAND`. Sinon, le jeu refuse la carte et dit quelle case corriger.

Si ces calques n'existent pas, la partie commence sans aucune construction. Un calque **de tuiles** qui porte un autre nom est refusé, pour qu'une faute de frappe (`Infrastructure` au lieu de `infrastructure`) ne fasse pas disparaître ses éléments sans prévenir. Un groupe de calques et deux calques de tuiles du même nom sont refusés pour la même raison. Les calques d'objets et d'image sont ignorés par le jeu.

## 5. Lancer la carte

Depuis le dossier du projet, avec un chemin relatif au dossier `assets` :

| Système | Commande |
| :-- | :-- |
| Linux, macOS | `sh run.sh maps/ma_carte.tmx` |
| Windows | `run.bat maps\ma_carte.tmx` |
| Avec Gradle | `./gradlew lwjgl3:run --args="maps/ma_carte.tmx"` |

Si la carte n'existe pas, le script affiche la liste des cartes disponibles. Si la carte contient une erreur, le jeu s'arrête dès le chargement : voir la section 11.

En jeu :

- un **clic gauche** sur un bouton du menu choisit un élément, puis un clic gauche sur une case le construit ;
- un **clic droit** détruit la couche la plus haute de la case ;
- les **flèches** déplacent la carte et la **molette** zoome ;
- **F5** sauvegarde la partie et **F9** la recharge.

**Si la carte change après une sauvegarde.** Une sauvegarde ne contient que l'or, le temps écoulé et les éléments posés. Le reste est relu dans Tiled :

- un prix ou un revenu modifié s'applique aussi à une ancienne sauvegarde ;
- un `id` renommé ou un sol repeint sous un bâtiment peut la rendre incompatible. F9 affiche alors un message et la partie en cours continue. Il suffit de refaire une sauvegarde avec F5 ;
- les éléments ajoutés dans les calques de départ (section 4) n'apparaissent que dans une nouvelle partie.

Le fichier porte le nom de la carte : `assets/saves/ma_carte.json` pour `ma_carte.tmx`. On peut le supprimer sans risque.

## 6. Ajouter un nouvel élément

Exemple : un marché qui coûte 180 golds, rapporte 30 golds par versement, et se construit sur de la terre bétonnée.

**1. Préparer l'image.** Un PNG de 64 px de large, avec un fond transparent, qui respecte la section 9. Le placer dans `assets/tiles`, par exemple `assets/tiles/market.png`.

**2. Ouvrir le tileset.** Ouvrir `assets/tilesets/advanced_first_tileset.tsx` avec *File > Open…*, ou cliquer sur *Edit Tileset* dans le panneau *Tilesets* de la carte. Tiled ouvre l'éditeur de tileset.

**3. Ajouter la tuile.** Cliquer sur le bouton *Add Tiles* (le **+** en bas du panneau du tileset) et choisir `market.png`.

**4. Lui donner ses propriétés.** Sélectionner la nouvelle tuile, puis ajouter dans *Custom Properties* :

| Nom | Type | Valeur |
| :-- | :-- | :-- |
| `id` | string | `MARKET` |
| `layer` | int | `2` |
| `price` | int | `180` |
| `requiredGround` | string | `LAND` |
| `requiredInfra` | string | `CONCRETE` |
| `income` | int | `30` |

**5. Enregistrer le tileset** (*Ctrl+S*) et relancer le jeu. Le bouton `MARKET` apparaît dans le menu, à la position de sa tuile dans le tileset. Il n'y a rien à compiler ni à modifier dans le code.

Variantes :

- **un élément décoratif**, qui ne rapporte rien : mettre `income` à `0`, ou ne pas mettre la propriété `income` ;
- **une infrastructure**, sur laquelle d'autres éléments se posent : `layer` = `1`, sans `income` ni `requiredInfra`. Son `id` peut ensuite servir de `requiredInfra` à d'autres éléments ;
- **un élément sur l'eau** : `requiredGround` = `WATER` et, s'il se pose sur un pont, `requiredInfra` = `BRIDGE`.

Un élément n'accepte qu'**un seul** sol et **une seule** infrastructure. Pour une route sur terre et une route sur pont, il faut créer deux tuiles (par exemple `ROAD` et `ROAD_BRIDGE`), chacune avec son image.

## 7. Ajouter un nouveau sol

Exemple : du sable, sur lequel on peut construire une cabane de plage.

1. Ajouter au tileset une image de sol (section 9), avec deux propriétés seulement : `id` (string) = `SAND` et `layer` (int) = `0`.
2. Peindre des cases `SAND` dans le calque `ground` de la carte.
3. Ajouter les éléments qui se posent dessus, avec `requiredGround` = `SAND`. Par exemple, une tuile `BEACH_HUT` avec `layer` = `2` et `requiredInfra` = `EMPTY`.

Un sol n'a ni prix ni revenu, et ne peut pas être construit par le joueur : il n'apparaît pas dans le menu. Un élément qui exige un sol absent du tileset est refusé au lancement, ce qui évite les fautes de frappe (`Land` au lieu de `LAND`, par exemple).

## 8. Créer son propre tileset

Pour repartir de zéro au lieu de compléter le tileset fourni :

1. Ouvrir *File > New > New Tileset…*, choisir le type **Collection of Images**, et l'enregistrer dans `assets/tilesets`.
2. Ajouter les images avec *Add Tiles*, puis donner leurs propriétés à chaque tuile (section 10). Il faut au moins un sol.
3. Dans la carte, l'ajouter avec *Map > Add External Tileset…*.

Une carte peut utiliser plusieurs tilesets. Les `id` doivent alors être uniques **sur l'ensemble des tilesets**.

Une tuile qui n'a ni `id` ni `layer` est ignorée par le jeu : elle peut servir de décoration dans Tiled, mais ne doit pas être peinte dans les calques `ground`, `infrastructure` ou `construction`.

## 9. Règles des images

Toutes les images sont des PNG avec un fond transparent, de **64 px de large**, c'est-à-dire la largeur d'une case. La hauteur est libre.

**Sols (couche 0).** L'image est un bloc vu de dessus. Ses 32 px du haut forment un losange de 64 × 32 px, la face supérieure de la case ; le reste, en dessous, est l'épaisseur du bloc. Les sols fournis font 64 × 48 px. Le jeu descend l'image pour que la face supérieure tombe exactement sur la case, et un clic sur cette face sélectionne donc la bonne case.

**Éléments (couches 1 et 2).** Le bas de l'image correspond à la **pointe basse du losange** de la case. L'objet doit donc reposer sur un losange de 64 × 32 px dessiné en bas de l'image, et il peut monter aussi haut que nécessaire (le gratte-ciel fait 64 × 112 px).

```text
      Sol (64 × 48 px)                    Élément (64 × h px)

 y = 0  +------------------+         y = 0      +------------------+
        |  face du dessus  |                    |     l'objet      |
        |  losange 64 × 32 |                    |  (hauteur libre) |
 y = 32 +------------------+         y = h - 32 +------------------+
        |    épaisseur     |                    |  base : losange  |
        |   (16 px, bord)  |                    |     64 × 32      |
 y = 48 +------------------+         y = h      +------------------+
                                                 bas de l'image =
                                                 pointe basse du losange
```

**Éléments posés sur une dalle.** Le béton et le pont fournis sont des dalles de 4 px d'épaisseur. Un bâtiment qui se pose dessus doit être dessiné **4 px plus haut** dans son image, pour reposer sur la dalle et non sur le sol.

Les images fournies ont été générées par le script `tools/tiles_generator.py` (Python 3 et Pillow). Il peut servir de modèle pour en créer d'autres.

## 10. Référence : propriétés et interprétation par le moteur

### Propriétés des tuiles

| Propriété | Type | Sols (`layer` 0) | Couche 1 | Couche 2 | Rôle |
| :-- | :-- | :--: | :--: | :--: | :-- |
| `id` | string | obligatoire | obligatoire | obligatoire | Identifiant unique, affiché sur le bouton du menu |
| `layer` | int | `0` | `1` | `2` | Couche de la tuile |
| `price` | int | — | obligatoire | obligatoire | Prix en or, 0 ou plus |
| `requiredGround` | string | — | obligatoire | obligatoire | `id` du sol exigé |
| `requiredInfra` | string | — | interdite (ou `EMPTY`) | obligatoire | `EMPTY`, ou `id` de l'infrastructure exigée |
| `income` | int | — | interdite (ou `0`) | facultative, `0` par défaut | Or rapporté à chaque versement, 0 ou plus |

Quelques règles à connaître :

- les noms de propriétés et les valeurs respectent les majuscules et les minuscules (`LAND` n'est pas `Land`) ;
- une tuile du jeu n'accepte que les propriétés de ce tableau, et un sol seulement `id` et `layer` : une propriété en trop ou mal écrite (`incomme` au lieu de `income`) est refusée ;
- `EMPTY` est un mot réservé : il désigne une couche 1 vide. Une tuile qui a cet `id` est refusée ;
- un `id` court (une dizaine de lettres) s'affiche en entier dans le menu, un `id` plus long y est raccourci avec « ... » ;
- il faut choisir dans Tiled le type indiqué dans le tableau. En particulier, un nombre entier (`price`, `income`, `layer`) déclaré en `float` est refusé, même s'il vaut `50` : le jeu lit alors `50.0`.

### Éléments fournis

| ID Tiled | `id` | Couche | Prix | Revenu | Sol | Infrastructure exigée |
| :--: | :-- | :--: | --: | --: | :-- | :-- |
| 0 | `LAND` | 0 | | | | |
| 1 | `WATER` | 0 | | | | |
| 2 | `CONCRETE` | 1 | 20 | | `LAND` | |
| 3 | `BRIDGE` | 1 | 35 | | `WATER` | |
| 4 | `FARM` | 2 | 50 | 10 | `LAND` | `EMPTY` |
| 5 | `TREE` | 2 | 10 | 0 | `LAND` | `EMPTY` |
| 6 | `HOUSE` | 2 | 100 | 20 | `LAND` | `CONCRETE` |
| 7 | `SKYSCRAPER` | 2 | 350 | 80 | `LAND` | `CONCRETE` |
| 8 | `PARK` | 2 | 40 | 0 | `LAND` | `CONCRETE` |
| 9 | `FOUNTAIN` | 2 | 80 | 0 | `LAND` | `CONCRETE` |
| 10 | `STATUE` | 2 | 150 | 0 | `LAND` | `CONCRETE` |
| 11 | `PIER_BOOTH` | 2 | 120 | 25 | `WATER` | `BRIDGE` |
| 12 | `DOCK_CRANE` | 2 | 220 | 45 | `WATER` | `BRIDGE` |
| 13 | `LIGHTHOUSE` | 2 | 400 | 90 | `WATER` | `BRIDGE` |

### Comment le moteur interprète la carte

Au lancement, la classe `TiledMapLoader` lit la carte et crée les objets du jeu :

1. elle vérifie que la carte est isométrique et lit les 4 réglages de la partie ;
2. elle parcourt les tuiles de chaque tileset, dans l'ordre de leur ID. Selon `layer`, elle enregistre un sol, ou crée un **prototype** d'élément :

   | Tuile | Classe Java créée |
   | :-- | :-- |
   | `layer` = 0 | aucune : l'`id` devient un sol connu |
   | `layer` = 1 | `Infrastructure` |
   | `layer` = 2 et `income` > 0 | `IncomeElement` (bâtiment producteur) |
   | `layer` = 2 et `income` = 0 ou absent | `NonIncomeElement` |

   Chaque prototype est rangé dans une fabrique (`PluggableFactory`) sous son `id`. Pendant la partie, chaque construction est une **copie** de ce prototype ;
3. elle construit la grille à partir du calque `ground` ;
4. elle vérifie que chaque sol et chaque infrastructure exigés existent ;
5. elle pose les éléments des calques `infrastructure` puis `construction`, s'ils existent.

Le menu de construction affiche tous les éléments des couches 1 et 2, **dans l'ordre des tuiles du tileset**. Pour changer l'ordre des boutons, il suffit de changer l'ordre des tuiles dans Tiled.

## 11. Messages d'erreur

Avec une carte invalide, le jeu s'arrête dès le chargement et le terminal affiche une erreur. Seule la ligne qui commence par **`Exception in thread "main"`** compte, le reste est le détail technique. Par exemple :

```text
Exception in thread "main" java.lang.IllegalArgumentException: Property 'price' on tile 6 of tileset 'advanced_first_tileset' ('HOUSE'): an integer is expected, got 'cent'.
```

Les messages désignent les tuiles et les cases avec les numéros affichés par Tiled :

- « tile 6 of tileset 'x' » est la tuile dont l'**ID** vaut 6 dans le panneau *Properties* du tileset ;
- « cell (5, 9) » est la case de coordonnées (5, 9), affichées dans la barre d'état de Tiled au survol de la souris.

| Message (début) | Cause | Correction |
| :-- | :-- | :-- |
| `Map file not found in assets/` | Mauvais chemin | Donner le chemin depuis `assets`, par exemple `maps/ma_carte.tmx` |
| `Failed to load Tiled map: … a property declared as int or float … is not a number` | Propriété de type int ou float qui contient du texte (fichier modifié à la main) | Écrire un nombre, ou changer le type de la propriété en string |
| `Failed to load Tiled map` | Fichier illisible, ou image ou tileset introuvable | Vérifier que le tileset et les images sont dans `assets`, et le format des calques (CSV) |
| `The map must not be infinite` | Carte infinie | *Map > Map Properties* : décocher **Infinite** |
| `The map must be isometric` | Carte orthogonale ou *staggered* | *Map > Map Properties > Orientation* : **Isometric** |
| `Missing property 'mapName' on the map` (ou une autre) | Réglage de la partie manquant | Section 3 |
| `startingBalance cannot be negative`, `goalBalance cannot be negative` | Valeur négative | Mettre 0 ou plus |
| `incomeInterval must be a strictly positive number` | `incomeInterval` à 0 ou négatif | Mettre une durée en secondes, par exemple `2` |
| `Unknown tile layer 'X'` | Calque de tuiles mal nommé | Le renommer en `ground`, `infrastructure` ou `construction`, en minuscules, ou le supprimer |
| `Several tile layers have the same name` | Deux calques de tuiles du même nom | N'en garder qu'un |
| `The game does not read groups of layers` | Calques rangés dans un groupe | Sortir les calques du groupe |
| `The map has no tile layer named 'ground'` | Calque de sol absent | Ajouter un calque de tuiles `ground` |
| `The cell (x, y) of layer 'ground' is empty` | Case sans sol | Peindre un sol sur cette case |
| `... which is not a ground (its 'layer' is not 0)` | Élément peint dans le calque `ground` | Le déplacer dans `infrastructure` ou `construction` |
| `... contains a tile without an 'id' property` | Tuile sans `id` peinte dans un calque du jeu | Ajouter l'`id`, ou effacer la tuile |
| `Missing property 'price' on tile …` (ou `layer`, `requiredGround`, `requiredInfra`) | Propriété obligatoire absente | Section 10 |
| `... defines the 'layer' property but is missing 'id'` | Tuile avec `layer` sans `id` | Ajouter l'`id` |
| `Unexpected property 'X' on tile …` | Propriété mal écrite, ou qui n'existe pas pour cette couche (`price` sur un sol, par exemple) | Corriger son nom, ou la supprimer |
| `... an integer is expected, got …` | Valeur qui n'est pas un nombre entier, ou propriété de type float | Écrire un entier (`100`, pas `cent` ni `100.5`), avec le type int |
| `Property 'layer' … expected 0 (ground), 1 (infrastructure) or 2 (construction)` | `layer` invalide | Mettre 0, 1 ou 2 |
| `... uses an id that another tile already uses` | Deux tuiles avec le même `id` | Donner un `id` unique à chacune |
| `... uses a reserved id` | Tuile dont l'`id` est `EMPTY` | Choisir un autre `id` |
| `... has no image` | Tuile sans image | Utiliser un tileset *Collection of Images* |
| `Property 'income' … an infrastructure (layer 1) never earns gold` | `income` sur une infrastructure | Supprimer la propriété ou la mettre à 0 |
| `Property 'requiredInfra' … an infrastructure (layer 1) is always built on an empty layer 1` | `requiredInfra` sur une infrastructure | Supprimer la propriété ou la mettre à `EMPTY` |
| `Element 'X' requires an unknown ground` | `requiredGround` qui ne correspond à aucun sol | Corriger la faute de frappe, ou ajouter ce sol (section 7) |
| `Element 'X' requires an unknown infrastructure` | `requiredInfra` qui n'est ni `EMPTY` ni l'`id` d'une infrastructure | Corriger la faute de frappe, ou ajouter cette infrastructure |
| `Element 'X' can never be built` | L'infrastructure exigée ne se construit pas sur le sol exigé (par exemple `WATER` et `CONCRETE`) | Corriger `requiredGround` ou `requiredInfra` |
| `Price cannot be negative`, `Income cannot be negative` | Valeur négative | Mettre 0 ou plus |
| `... which belongs to layer 2 (expected layer 1)` | Élément peint dans le mauvais calque | Le déplacer dans le calque de sa couche |
| `Cannot place 'X' on the cell (x, y) of layer '…'` | Élément posé au départ sur une case qui ne l'accepte pas | Vérifier le sol, l'infrastructure en dessous, et que la couche 2 est libre |

## 12. Check-list

Avant de lancer une nouvelle carte :

- [ ] carte **Isometric**, cases de **64 × 32**, calques en **CSV** ;
- [ ] carte, tileset et images dans le dossier **`assets`** ;
- [ ] un calque de tuiles **`ground`** dont chaque case contient un sol ;
- [ ] les 4 propriétés de la carte : `mapName`, `startingBalance`, `incomeInterval`, `goalBalance` ;
- [ ] chaque tuile du jeu a un `id` unique et un `layer`, et chaque élément a son `price`, son `requiredGround` et, en couche 2, son `requiredInfra` ;
- [ ] facultatif : calques `infrastructure` et `construction` pour les éléments posés au départ.
