# Compte Rendu Urbanis
## Sommaire
1. [Informations sur nous](#Informations)
2. à définir
3. [Suivi des modifications](#suivi-des-modifications)

# Informations
- **Bermond Enzo**, `22406710`, L3 Informatique
- **RECAYTE Remi**, `22408253`, L3 Informatique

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
| 18/12/2026 | `GameSettings` converti de `record` en classe classique (getters `getX()`, comme le reste du code). `Urbanis.md` : contrats du loader et d'`UrbanisGame` alignés sur le code d'Enzo (`MapLoadResult` en classe `Disposable`, getters, taille des tuiles) et règles d'erreur du loader précisées |
