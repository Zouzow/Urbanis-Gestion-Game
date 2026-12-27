# Compte Rendu Urbanis
## Sommaire
1. [Informations sur nous](#Informations)
2. [Idée pour tiled](#idée-pour-tiled)
3. [Suivi des modifications](#suivi-des-modifications)

# Informations
- **Bermond Enzo**, `22406710`, L3 Informatique
- **RECAYTE Remi**, `22408253`, L3 Informatique
- **DEVILLE Hugo**, `22411738`, L3 Informatique
- **GABEL Marko**, `22300582`, L3 Informatique

# Idée pour tiled

On a commencé à regarder quelles propriétés seraient intéressantes à ajouter dans tiled lors de la création d'une carte.

| nom | type | explication |
| :--: | :--: | :--: |
| `startingBalance` | `int` | la balance de départ |
| `incomeInterval` | `float` | le delta de temps entre la génération de la monnaie par les bâtiments |
| `goalBalance` | `int` | l'objectif de partie, si 0, alors aucun objectif fixé, la partie est infinie |
| `mapName` | `String` | le nom de la carte, affiché en haut de l'écran (la sauvegarde, elle, porte le nom du fichier de la carte) |

# Suivi des modifications

| date | modification |
| :--: | :-- |
| 17/12/2026 | Passage du projet de Java 8 à Java 21 (`build.gradle` et `lwjgl3/build.gradle`), validé par tout le groupe |
| 17/12/2026 | `Urbanis.md` : règles de construction précisées (béton sur terre vide, rien sur une couche 2 occupée) et ajout d'une section « Décisions prises » (pas d'enum ni de `static`, sol en `String`, etc.) |
| 17/12/2026 | Ajout de `PluggableFactory` (patron Pluggable Factory : prototypes rangés par id, `build(id)` renvoie un clone), de JUnit 6.1.3 et des tests de la factory |
| 17/12/2026 | `Urbanis.md` : noms `Observer` / `Observable` corrigés dans l'arborescence. `gradlew` rendu exécutable (`./gradlew` fonctionne sous Linux et Mac) |
| 17/12/2026 | `Urbanis.md` : rangement des éléments dans `Tile` clarifié (tableau de couches indexé par `getTargetLayer()`, sans `instanceof` ni dépendance circulaire), à la place de `placeOn(Tile)` |
| 18/12/2026 | Annulation de la fusion « Loader (#6) » sur `main` (le build ne compilait plus) : le loader sera réécrit de zéro. La branche `loader_and_grid` est conservée |
| 18/12/2026 | Retouches des entités : `canBePlacedOn(ground, infraId)` dans `PlaceableElement` (l'élément vérifie lui-même son sol et son infrastructure requis), refus d'un prix ou d'un revenu négatif et d'une couche inférieure à 1, Javadoc des getters, tests JUnit |
| 18/12/2026 | `Urbanis.md` : ajout de la section « Contrats entre les parties » (ce que renvoie le loader, API de `GameModel` et `GameSettings`, règles pour la vue, le contrôleur et `UrbanisGame`) et mise à jour de l'arborescence |
| 18/12/2026 | Ajout de `GameSettings` (record du modèle : nom de la carte, solde de départ, intervalle des revenus, objectif), qui vérifie lui-même ses valeurs, avec ses tests JUnit |
| 18/12/2026 | Ajout de la grille (`Tile` : sol et couches 1 et 2, `GameMap` : grille de tuiles et revenu total) et réécriture du loader (`TiledMapLoader`, `MapLoadResult`) : la factory est remplie depuis le tileset, la carte Tiled est gardée pour les textures et libérée par `dispose()` |
| 18/12/2026 | `GameSettings` converti de `record` en classe classique (getters `getX()`, comme le reste du code). `Urbanis.md` : contrats du loader et d'`UrbanisGame` alignés sur le code d'Enzo (`MapLoadResult` en classe `Disposable`, getters, taille des tuiles) et règles d'erreur du loader précisées |
| 18/12/2026 | Loader : lecture des réglages de la partie (`GameSettings`) dans les propriétés de la carte, erreurs claires si une propriété manque, si une tuile n'a pas d'`id` ou de `layer` ou si une case de sol est vide, plus aucun sol écrit en dur |
| 18/12/2026 | Ajout de `GameModel` (modèle du MVC, sujet observé) : construction et destruction, revenus dans le temps, objectif, questions pour le HUD et lecture de l'état pour la vue, avec ses tests JUnit. `Urbanis.md` : contrats mis à jour |
| 18/12/2026 | `Urbanis.md` : contrat de la vue détaillé (`IsometricMapView`, `HudView`, `IsometricProjection` : constructeurs, rôle d'`update()` et de `draw()`, menu et messages de refus), contrats du contrôleur et d'`UrbanisGame` alignés |
| 18/12/2026 | Ajout de la vue (`view`) : `IsometricProjection` (conversion grille ↔ monde partagée avec le contrôleur), `IsometricMapView` (rendu des 3 couches depuis un cache rechargé dans `update()`, alignement du sol avec les clics) et `HudView` (solde, objectif, menu de construction dynamique et alertes de refus). Vues en lecture seule implémentant `Observer`, à inscrire dans `UrbanisGame` |
| 18/12/2026 | Loader : la case `(x, y)` du modèle correspond à la case `(x, y)` de Tiled (ligne `y` comptée depuis le haut, alors que LibGDX compte depuis le bas) ; erreur claire si un élément demande une infrastructure inconnue |
| 18/12/2026 | `Urbanis.md` : contrats de la vue, du contrôleur et d'`UrbanisGame` alignés sur le code de la vue (une caméra par vue, `render`, `getPrototypeIdAt`, `showRefusalFor`, surcharge de `gridToWorld`) ; règle de l'axe `y` du loader et vérification des infrastructures demandées |
| 18/12/2026 | Ajout du contrôleur (`GameController` : choix d'un bâtiment dans le HUD, construction au clic gauche, destruction au clic droit) et assemblage du jeu dans `UrbanisGame` (chargement de la carte, modèle, vues inscrites comme observateurs, boucle de jeu). Carte choisie au lancement, calque de sol nommé `ground`, fenêtre en 1280×720 |
| 20/12/2026 | Ajout des scripts de lancement `run.sh` (Linux, macOS) et `run.bat` (Windows), qui prennent en option la carte à jouer et vérifient qu'elle existe. Le README généré par LibGDX est remplacé par un vrai README (prérequis, lancement, commandes Gradle, commandes du jeu, architecture, équipe) |
| 20/12/2026 | Ajout du squelette du rapport (`RAPPORT.md`), selon le modèle du prof : équipe, introduction, présentation, architecture et diagramme de classes, patrons, notions de POO, extension du moteur, répartition des tâches, conclusion. Les parties à compléter par chacun sont marquées |
| 20/12/2026 | `Urbanis.md` mis à jour : arborescence réelle des `assets`, contrôleur et assemblage attribués, contrat du contrôleur complété (désélection, clic sans élément choisi). Lanceur (`Lwjgl3Launcher`) nettoyé des commentaires générés et documenté, sans changement de comportement |
| 20/12/2026 | `IsometricMapView` vérifie au chargement que tous les prototypes ont une texture : une texture manquante est signalée tout de suite, et non en pleine partie |
| 20/12/2026 | Ajout de la Javadoc d'`Observer` et `Observable` |
| 21/12/2026 | Vue : classe `BuildButton` pour les boutons du menu (au lieu de 3 listes parallèles), nombres magiques nommés, `centerCamera()` privée, tests de `IsometricProjection` |
| 21/12/2026 | Caméra : déplacement avec les flèches et zoom borné avec la molette (`IsometricMapView`, `GameController`), README et `Urbanis.md` mis à jour |
| 21/12/2026 | Retouches de la caméra et de la vue : la carte défile tant qu'une flèche est enfoncée et ne peut plus sortir de l'écran, Javadoc corrigée, classe `HudPainter` pour le code de dessin commun à `HudView` et `BuildButton`, rappel des commandes dans le HUD, carte de test provisoire retirée de `main`, test de `removeObserver` (le `del` du patron Observer du cours, gardé). README, `Urbanis.md` et rapport mis à jour |
| 22/12/2026 | Loader et carte (Enzo, PR #25) : tests de `Tile` et `GameMap`, propriétés de Tiled lues avec un message clair si leur type est faux, sol vérifié (`layer` 0), éléments posés au départ depuis les calques `infrastructure` et `construction`, messages en anglais. Tileset complet (sols, béton, pont et 10 bâtiments) avec leurs images et le script qui les génère, carte jouable `first_map.tmx`, devenue la carte par défaut |
| 23/12/2026 | Corrections du loader : Javadoc, méthode inutilisée et `instanceof` retirés, erreurs claires pour une carte non isométrique, un `id` en double ou une propriété ignorée sur une infrastructure, numéros de tuile identiques à ceux de Tiled dans les messages. Tests de `Tile` et `GameMap` complétés (101 tests). Tileset réordonné pour le menu, tailles d'images corrigées, petit village de départ sur la carte « Riverside ». Script des images rangé dans `tools/`. `Urbanis.md`, README et rapport mis à jour |
| 23/12/2026 | Ajout de `GUIDE_TILED.md` : créer une carte avec le tileset fourni, réglages de la partie, éléments posés au départ, ajout d'un élément ou d'un sol, règle des images, propriétés et classes créées par le loader, messages d'erreur. Loader : message clair si une propriété typée int ou float dans Tiled contient du texte |
| 23/12/2026 | Code mort retiré dans `IsometricMapView` : test d'une carte vide, impossible car `GameMap` refuse une grille vide. `update.bat` supprimé, phrases familières d'`Urbanis.md` reformulées. Numéro d'étudiant de Marko ajouté |
| 23/12/2026 | Documentation : section « Documentation » dans le README (quel fichier lire, dans quel ordre), résumé en tête du rapport, du guide Tiled et d'`Urbanis.md`. Sections 2 à 6 d'`Urbanis.md` (conception du jeu) réécrites proprement, sans perte d'information |
| 23/12/2026 | Corrections de bugs : un clic sur le HUD (barre du haut, boutons) n'atteint plus la carte derrière ; le loader refuse un calque de tuiles au nom inconnu et l'`id` réservé `EMPTY` ; un `incomeInterval` minuscule ne bloque plus le jeu et le solde ne peut plus devenir négatif. Premiers tests du contrôleur et du loader, sans fenêtre grâce à `gdx-backend-headless` (112 tests). Guide et `Urbanis.md` mis à jour |
| 23/12/2026 | Loader : erreurs claires pour une carte infinie, un tileset introuvable ou un fichier abîmé, un groupe de calques, deux calques du même nom et un élément impossible à construire (sol et infrastructure incompatibles). Principaux messages d'erreur du guide couverts par des tests (124 tests) |
| 23/12/2026 | Loader : classe `TiledProperties` (lecture des propriétés de Tiled et messages d'erreur), lecture d'une case écrite une seule fois, listes et méthodes en double retirées. Comportement inchangé |
| 23/12/2026 | Tests du HUD : boutons, barre du haut, fenêtre étroite et raison d'un refus (131 tests) |
| 23/12/2026 | Loader : une propriété inconnue ou mal placée sur une tuile (`incomme`, `price` sur un sol) est refusée avec un message clair. Modèle : l'`id` réservé `EMPTY` est aussi refusé par `PlaceableElement`. Vue : `IsometricMapView.screenToGrid` donne la case sous un clic, à la place du calcul fait par le contrôleur. Guide, `Urbanis.md` et rapport mis à jour (137 tests) |
| 23/12/2026 | Modèle : sauvegarde et restauration d'une partie (patron Memento) avec `GameSave`, `SavedElement`, `GameModel.save()` et `restore()`. Une sauvegarde qui ne va pas avec la carte est refusée sans toucher à la partie en cours. L'écriture du fichier JSON viendra ensuite. `Urbanis.md` mis à jour (146 tests) |
| 24/12/2026 | Ajout de `equals()` et `hashCode()` dans `PlaceableElement` (comparaison basée sur la classe exacte et l'`id` unique, avec Javadoc)|
| 24/12/2026 | Ajout de la javadoc manquante pour éviter les avertissements lors de la création |
| 27/12/2026 | Tests de la caméra : position de départ, déplacement, zoom, limites et molette (152 tests) |
| 27/12/2026 | Sauvegarde de la partie en JSON : F5 pour sauvegarder, F9 pour charger, un fichier par carte (160 tests) |
| 27/12/2026 | Documents mis à jour pour la sauvegarde en JSON et les tests de la caméra : rapport, README, `GUIDE_TILED.md`, `Urbanis.md` et les deux diagrammes de classes |
| 27/12/2026 | Scripts de lancement : `run.sh` et `run.bat` acceptent une carte dont le nom contient des espaces |
| 27/12/2026 | Documentation précisée : type des propriétés dans `GUIDE_TILED.md`, clics sur le HUD dans le rapport et la Javadoc de `GameController` |
| 27/12/2026 | Détails périmés corrigés : Javadoc d'`IsometricProjection`, règle du loader dans `Urbanis.md`, sommaire et `mapName` dans ce fichier |
