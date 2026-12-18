# ⚠️ Branche temporaire : NE JAMAIS FUSIONNER DANS `main`

Cette branche (`temp-map-do-not-merge`) contient seulement une **carte de test provisoire**, pour pouvoir lancer et tester le jeu en attendant la vraie carte.

* **Ne pas ouvrir de pull request** depuis cette branche, et ne jamais la fusionner dans `main`.
* Elle sera supprimée dès que la vraie carte sera dans `main`.
* Elle ajoute seulement des fichiers : `assets/maps/temp_map.tmx`, `assets/tilesets/temp_tiles.tsx`, `assets/tiles/temp_*.png`. Aucun code Java n'est modifié.

## Lancer le jeu sur cette carte

```
git fetch
git switch temp-map-do-not-merge
./gradlew lwjgl3:run --args="maps/temp_map.tmx"
```

Sous Windows : `gradlew.bat lwjgl3:run --args="maps/temp_map.tmx"`.

## Contenu

Carte de 12×12, terre avec une rivière. Départ à 100 golds, revenus toutes les 2 secondes, objectif à 500 golds.

| Élément | Couche | Prix | Revenu | Se pose sur |
|---|---|---|---|---|
| `CONCRETE` (béton) | 1 | 10 | 0 | terre vide |
| `BRIDGE` (pont) | 1 | 25 | 0 | eau vide |
| `FIELD` (champ) | 2 | 15 | 2 | terre sans rien dessus |
| `HOUSE` (maison) | 2 | 40 | 5 | béton |

Clic gauche sur un bouton en bas pour choisir un élément (re-cliquer pour le désélectionner), clic gauche sur la carte pour construire, clic droit pour détruire la couche du dessus.

Les images des éléments suivent la règle de la vue : 64 px de large, et le bas de l'image correspond au bas du losange de la case.
