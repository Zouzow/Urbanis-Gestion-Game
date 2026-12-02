# Compte Rendu Urbanis
## Sommaire
1. [[#Informations|Informations sur nous]]
2. à définir

# Informations
- **Bermond Enzo**, `22406710`, L3 Informatique
- *A completer*

# Idée pour tiled

On a commencé à regarder quelles propriétés seraient intéressantes à ajouter dans tiled lors de la création d'une carte.

| nom | type | explication |
| :--: | :--: | :--: |
| `startingBalance` | `int` | la balance de départ |
| `incomeInterval` | `float` | le delta de temps entre la génération de la monnaie par les bâtiments |
| `goalBalance` | `int` | l'objectif de partie, si 0, alors aucun objectif fixé, la partie est infinie |
| `mapName` | `String` | le nom de la map (pour sauvegarder et charger par exemple) (doit être unique) |