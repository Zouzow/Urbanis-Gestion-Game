# Urbanis

Urbanis est un moteur de jeu de gestion en 2D isométrique, écrit en Java 21 avec [LibGDX](https://libgdx.com/). On y construit une ville tuile par tuile pour gagner de l'or.

Tout le contenu du jeu vient de l'éditeur de cartes [Tiled](https://www.mapeditor.org/) : la carte, les sols, les bâtiments, leurs prix, leurs revenus, leurs règles de placement et les réglages de la partie. On peut donc créer une nouvelle carte, et même de nouveaux bâtiments, sans modifier le code Java.

Dépôt GitHub : <https://github.com/Zouzow/Urbanis-Gestion-Game>

## Documentation

| Fichier | Contenu |
| :-- | :-- |
| `README.md` | Lancer le jeu, jouer, architecture en bref. **À lire en premier.** |
| [`RAPPORT.md`](RAPPORT.md) | Le rapport complet : conception, patrons de conception, tests, contributions. Une version PDF est rendue à part. |
| [`GUIDE_TILED.md`](GUIDE_TILED.md) | Créer sa propre carte et ses propres bâtiments dans Tiled, avec la liste des messages d'erreur. |
| [`Urbanis.md`](Urbanis.md) | Document de travail du groupe : sujet, conception de départ et contrats entre les parties du code. |
| [`Compte_Rendu.md`](Compte_Rendu.md) | Journal des modifications. |
| Javadoc | `./gradlew javadoc`, puis ouvrir `core/build/docs/javadoc/index.html`. |

## Prérequis

- Un **JDK 21** (par exemple [Eclipse Temurin](https://adoptium.net)), avec la commande `java` disponible ou la variable `JAVA_HOME` définie.
- Une connexion Internet au premier lancement : Gradle se télécharge tout seul, avec les bibliothèques du jeu. Il n'est pas nécessaire de l'installer.

## Lancer le jeu rapidement

Depuis le dossier du projet :

| Système | Carte par défaut | Carte de son choix |
| :-- | :-- | :-- |
| Linux, macOS | `sh run.sh` | `sh run.sh maps/ma_carte.tmx` |
| Windows | `run.bat` (ou un double-clic) | `run.bat maps\ma_carte.tmx` |

La carte par défaut est `maps/first_map.tmx`. Le script compile le projet puis ouvre le jeu. Le chemin de la carte est relatif au dossier `assets` (`assets/maps/ma_carte.tmx` est aussi accepté). Si la carte n'existe pas, le script affiche la liste des cartes disponibles.

Le premier lancement peut prendre quelques minutes. Les suivants sont beaucoup plus rapides.

## Compiler et lancer sans les scripts

Le projet utilise le wrapper Gradle (`./gradlew` sous Linux et macOS, `gradlew.bat` sous Windows) :

| Commande | Effet |
| :-- | :-- |
| `./gradlew build` | Compile le projet et lance les tests |
| `./gradlew test` | Lance uniquement les tests JUnit |
| `./gradlew lwjgl3:run` | Lance le jeu sur la carte par défaut |
| `./gradlew lwjgl3:run --args="maps/ma_carte.tmx"` | Lance le jeu sur une autre carte |
| `./gradlew javadoc` | Génère la Javadoc dans `core/build/docs/javadoc` |

## Jouer

| Action | Commande |
| :-- | :-- |
| Choisir un élément à construire | Clic gauche sur son bouton dans le menu (un second clic le désélectionne) |
| Construire l'élément choisi | Clic gauche sur une tuile |
| Détruire | Clic droit sur une tuile |
| Déplacer la carte | Flèches du clavier (maintenues enfoncées) |
| Zoomer, dézoomer | Molette de la souris (vers le haut, vers le bas) |
| Sauvegarder la partie | F5 |
| Recharger la partie sauvegardée | F9 |

- Chaque tuile a un sol fixe (couche 0) et deux couches constructibles : une infrastructure (couche 1, par exemple du béton ou un pont) et une construction (couche 2, par exemple une maison ou un champ).
- Un élément ne se pose que sur le sol et l'infrastructure qu'il demande. On ne construit rien sur une tuile dont la couche 2 est occupée.
- Construire coûte de l'or. Si la construction est refusée (hors de la carte, pas assez d'or, tuile incompatible), rien n'est payé et le menu affiche la raison.
- Détruire est gratuit et ne rembourse rien. On détruit toujours de haut en bas : la couche 2, puis la couche 1. Le sol est indestructible.
- À intervalle régulier, chaque bâtiment producteur rapporte son revenu. Si la carte fixe un objectif d'or, le jeu indique quand il est atteint, puis la partie continue.
- Il y a une sauvegarde par carte, dans `assets/saves` (fichier JSON). F5 remplace la précédente. Le jeu démarre toujours une nouvelle partie : appuyer sur F9 pour reprendre l'ancienne.

## Créer sa propre carte

Une carte se crée dans Tiled et se place dans `assets/maps`. Elle se lance ensuite avec `sh run.sh maps/ma_carte.tmx` ou `run.bat maps\ma_carte.tmx`.

Le guide pas à pas (calques, tileset, propriétés des tuiles et de la carte) est dans [`GUIDE_TILED.md`](GUIDE_TILED.md). Si la carte contient une erreur, le jeu s'arrête avec un message qui dit quoi corriger.

Les images des bâtiments ont été générées par le script `tools/tiles_generator.py` (Python 3 et Pillow). La commande `python3 tools/tiles_generator.py` les recrée dans `assets/tiles`.

## Architecture

Le code est dans `core/src/main/java/com/urbanis` et suit le modèle MVC :

| Package | Rôle |
| :-- | :-- |
| `model` | Règles du jeu en Java pur, sans LibGDX : or, temps, grille, éléments constructibles |
| `loader` | Lecture de la carte Tiled et création des objets du modèle |
| `storage` | Écriture et lecture d'une partie sauvegardée, en JSON |
| `view` | Affichage isométrique de la carte et du menu (HUD) |
| `controller` | Transformation des clics et des touches en actions sur le modèle |
| `UrbanisGame` | Assemblage de toutes les parties et boucle de jeu |

Patrons de conception utilisés :

- **MVC** : les règles, l'affichage et les entrées sont séparés.
- **Observer** : le modèle prévient les vues quand l'or ou la carte change, sans les connaître.
- **Prototype** et **Pluggable Factory** : chaque élément décrit dans Tiled devient un prototype, et chaque construction en est un clone.
- **Memento** : le modèle crée une sauvegarde de son état et sait y revenir, sans setter public.

## Équipe

- Hugo Deville
- Enzo Bermond
- Rémi Recayte
- Marko Gabel
