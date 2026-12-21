# Compte Rendu Urbanis
## Sommaire
1. [Informations sur nous](#Informations)
2. à définir
3. [Suivi des modifications](#suivi-des-modifications)

# Informations
- **Bermond Enzo**, `22406710`, L3 Informatique
- **RECAYTE Remi**, `22408253`, L3 Informatique
- **DEVILLE Hugo**, `22411738`, L3 Informatique

# Idée pour tiled

On a commencé à regarder quelles propriétés seraient intéressantes à ajouter dans tiled lors de la création d'une carte.

| nom | type | explication |
| :--: | :--: | :--: |
| `startingBalance` | `int` | la balance de départ |
| `incomeInterval` | `float` | le delta de temps entre la génération de la monnaie par les bâtiments |
| `goalBalance` | `int` | l'objectif de partie, si 0, alors aucun objectif fixé, la partie est infinie |
| `mapName` | `String` | le nom de la map (pour sauvegarder et charger par exemple) (doit être unique) |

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
| 20/12/2026 | Correctif `IsometricMapView` : vérification au chargement via `checkPrototypeTextures()` que tous les prototypes (`model.getPrototypes()`) ont une texture (`IllegalStateException` immédiate plutôt qu'en pleine partie) et mise à jour de sa Javadoc.|
| 20/12/2026 |Ajout de la Javadoc d'`Observer` et `Observable` (contrat de `update()`, méthodes d'abonnement et de notification avec `{@link}`/`{@code}`, distinction avec `Object.notify()`, constructeur `protected` documenté et commentaire sur la liste `private`). |
| 21/12/2026 | Améliorations `view` : passage de `centerCamera()` en `private` dans `IsometricMapView`, vérification des textures de tous les prototypes dans le constructeur de `HudView` (retrait du `if (region != null)` redondant dans `drawButton`), création de `BuildButton` pour remplacer les 3 listes parallèles et suppression des nombres magiques |
| 21/12/2026 | Implementation des deux methodes moveCamera(....) et zoomCamera(....) dans la classe IsometricMapView.java. Implementation des deux methodes keyDown(....) et scrolled(....) dans la classe GameController.java. Mise a jour des fichiers `README.md` et `Urbanis.md` |
