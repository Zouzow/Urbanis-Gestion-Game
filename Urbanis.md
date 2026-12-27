# Urbanis (Gestion Game)

> **Document de travail du groupe.** Il a servi à concevoir le projet et à répartir le travail : le sujet du prof (section 1), l'idée du jeu (sections 2 à 4), les patrons et l'architecture, puis les **contrats entre les parties** du code (l'API publique de chaque partie) et les décisions prises.
> Pour lancer le jeu, lire le [`README.md`](README.md). Pour la conception finale et ses justifications, le [`RAPPORT.md`](RAPPORT.md). Pour créer une carte, le [`GUIDE_TILED.md`](GUIDE_TILED.md).

## 1. Consigne à respecter

```txt
Projet : Développement d'un Moteur de Jeu 2D avec LibGDX
Objectif du Devoir

L'objectif de ce devoir est de développer un moteur de jeu en 2D utilisant la librairie LibGDX. Ce moteur devra permettre d'enrichir le jeu à partir l'éditeur de carte Tiled, sans jamais avoir à modifier le code Java pour enrichir le jeu (si le moteur du jeu est bien implémenté!). Vous devrez concevoir un système où de nouvelles cartes, ennemis, obstacles, et autres éléments de jeu pourront être intégrés et configurés directement depuis Tiled.

(1) Projet à rendre par groupe de 3 à 5 personnes. 
(2) Les numéros d'étudiants devront être clairement visible sur la première page du rapport. 
(3) La contribution de chaque étudiant devra être expliquée, et quantifiée (i.e. nombre d'heures associées ou pourcentage). [/!\ Il n'y aura pas forcément d'impact sur la notation, soyez juste honnêtes /!\]
(4) Des pénalités seront appliquées si ces consignes ne sont pas respectées.
(5) Projet à rendre comprenant le rapport, le projet avec les sources ou un lien github. 


Exemples de moteurs de jeu pouvant être implémentés

Vous avez le choix entre plusieurs types de moteurs de jeu que vous pouvez implémenter :

    Moteur pour un RPG en 2D : Utilisation de Tiled pour créer de nouvelles cartes, définir les liens entre les cartes pour permettre le déplacement entre elles, configurer les obstacles, les monstres, et les personnages non-joueurs (PNJ).

    Moteur pour un Jeu de Plateforme : Gestion des ennemis, de leur configuration et de leurs stratégies, etc., à partir de Tiled.

    Moteur pour un Shoot'em Up : Utilisation de Tiled pour gérer les niveaux et configurer les stratégies des ennemis.

    Autres propositions : Vous êtes libres de proposer vos propres idées de moteur de jeu. Toutefois, attention à ne pas choisir un projet trop ambitieux, car cela pourrait entraîner des difficultés techniques imprévues.

Objectifs Pédagogiques

En réalisant ce devoir, vous devrez développer les compétences suivantes :

    Programmation Orientée Objet en Java : Vous devrez appliquer les concepts de base de la POO, notamment les classes, l'héritage, la manipulation d'objets, les interfaces, classes abstraites et certains Design Patterns (optionnel). Ce travail s'inscrit dans la continuité des cours magistraux et travaux pratiques qui seront effectués en parallèle.

    Lecture et Manipulation de Fichiers en Java : Vous devrez lire et manipuler des fichiers (des fichiers JSON).

    Prise en Main Autonome de LibGDX : Vous serez amenés à explorer les ressources disponibles en ligne pour apprendre à utiliser la librairie LibGDX de manière autonome. L'accent sera mis sur votre capacité à monter en compétences de manière indépendante.

    Production d'un Code Propre et Documenté : Votre code devra être bien structuré, commenté, et documenté. Les noms de fonctions et de variables devront être clairs. Il sera important de bien séparer les classes selon les concepts de Modèle, Vue, et Contrôleur (MVC), en minimisant les dépendances entre classes et facilitant l'extensibilité.

    Création d'un Fichier README : Vous devrez rédiger un fichier README expliquant comment comment exécuter et compiler votre programme rapidement. Un script facilitant l'exécution du code devra être fourni, avec les instructions claires dans le README.

    Production d'un Rapport : Vous rédigerez un rapport (au format PDF) expliquant votre projet, la contribution de chaque membre du projet (Qui a fait quoi dans le code JAVA?), comment compiler et executer votre programme. Un modèle de rapport est joint à ce sujet et vous présente quoi mettre dans ce rapport.
    Fournir un lien Git du projet : Vous devrez avancer de manière régulière sur votre projet à partir de l'outil Git et fournir un lien vers votre dépôt sur GitHub dans votre rapport et dans votre README.

Critères d'Évaluation

Votre travail sera évalué selon les critères suivants :

    Respect des Consignes du Devoir :
        Fournir une librairie du moteur de jeu, bien pensée facilitant l'extensibilité et exploitant les concepts de POO présentés en cours (héritage, polymorphisme, interfaces, classes abstraites,etc.).
        Implémentation d'un moteur de jeu en 2D conforme aux consignes.
        Enrichissement du jeu à partir de l'éditeur de cartes Tiled.
        Etre capable de bien présenter sa contribution et documenter son code.

    Le jeu n'a pas besoin d'être sophistiqué. Les fonctionnalités de base énoncées suffiront. Vous êtes libres de proposer vos fonctionnalités, à condition qu'elles puissent être enrichies via Tiled.

    Autonomie et Prise en Main de LibGDX :
        Capacité à prendre en main la librairie LibGDX de manière autonome.
        Application des connaissances vues en cours.

    Qualité du Code :
        Production d'un code propre, bien structuré et documenté.
        Clarté des commentaires, des noms de variables et de fonctions.
        Qualité de la documentation et du README.

    Bonus  :
        Organisation du Code selon le Modèle MVC avec séparation claire des classes selon les concepts de Modèle, Vue, et Contrôleur (MVC) et que nous verrons assez tardivement en cours.
        Implémentation de Design Patterns.

Remarques Finales

    Autonomie : Ce projet vous demande d'être autonome dans l'apprentissage de LibGDX et dans la gestion de votre projet. Profitez-en pour renforcer vos compétences en recherche de documentation et en résolution de problèmes techniques.

    Simplicité et Clarté : Privilégiez la simplicité et la clarté dans votre code et dans vos choix techniques. Un projet bien organisé et facile à comprendre sera toujours mieux perçu qu'un projet complexe mais difficilement maintenable.
    Il n'est pas nécessaire d'avoir un projet complexe avec plein de fonctionnalités pour maximiser la note !! Nous évaluerons avant tout l'organisation du code et la manière dont les concepts vus en cours ont été maîtrisés dans la mise en application sur ce projet ! J'insiste : mieux vaut un code simple et clair, qu'un code confus et complexe, et qui sera difficile à maintenir. Ce qui sera pénalisé !

Les Travaux Dirigés vous guideront dans la conception de ce moteur de jeu en mettant directement en lien les concepts vus en cours avec ce que vous pouvez mettre en place pour votre projet.
Nos objectifs : utiliser à bon escient les patrons de conception présentés en cours.

Respecter les principes de base de la POO (abstraction, encapsulation, héritage, polymorphisme) sans compliquer le code, avec une architecture claire.
```

## 2. Ampleur du projet

C'est un projet étudiant : il doit rester simple, bien structuré et facile à lire. Le prof veut y retrouver les bonnes pratiques du cours, en particulier un ou plusieurs patrons de conception utilisés correctement et à bon escient.

Nous commençons par une version de base (bêta), puis nous l'améliorons itération par itération (une branche GitHub par fonctionnalité). Le projet doit fonctionner à la fin de chaque itération.

## 3. Notre choix

Un moteur de jeu de gestion piloté par Tiled. Le rendu attendu : le prof reçoit le projet avec une documentation qui explique comment créer une carte, crée sa propre carte en la suivant, puis joue dessus.

## 4. Détails du jeu

**Vue** : isométrique fixe, en 2D, inspirée de Polytopia. Le gameplay s'inspire de Cities: Skylines.

**Tuiles** : chaque tuile a trois couches.

| Couche | Rôle | Exemples |
| :-- | :-- | :-- |
| 0 : sol | Non constructible | Eau, Terre |
| 1 : infrastructure | Constructible | Béton, Pont |
| 2 : construction | Constructible | Bâtiment, Champ, Route |

Ce qu'on peut construire dépend des couches 0 et 1 :

| Sol + couche 1 | On peut construire |
| :-- | :-- |
| Terre + vide | du béton (couche 1) ou un champ (couche 2) |
| Terre + béton | un bâtiment ou une route |
| Eau + vide | un pont (couche 1) |
| Eau + pont | un bâtiment marin ou une route |

Si la couche 2 est occupée, on ne construit rien sur la tuile (ni route ni béton sur un champ, par exemple) : il faut d'abord la détruire.

**Économie** : une seule ressource, l'or.
- La partie commence avec une quantité d'or fixée.
- On gagne de l'or grâce à certains bâtiments, qui en produisent passivement. Idée : des classes distinctes pour les bâtiments qui rapportent de l'or et pour les autres.
- L'or sert à construire, et plus tard peut-être à améliorer les bâtiments.

**Destruction** :
- On peut détruire les couches 2 et 1, jamais la couche 0.
- Détruire est gratuit.
- On détruit toujours de haut en bas : si les couches 1 et 2 sont construites, d'abord la couche 2, puis la couche 1.

## 5. Principes de programmation

Utiliser des interfaces et des classes abstraites.

## 6. Patrons de conception utilisés

**1. MVC (patron hybride)**
- *Problème résolu* : ne pas mélanger les règles du jeu (or, validation des trois couches) avec l'affichage LibGDX, et permettre au groupe de coder en parallèle sans conflits.
- *Modèle* : la grille, le stock d'or, la production passive et les règles de placement, en Java pur (aucun import LibGDX).
- *Vue* : uniquement le rendu isométrique de la carte et l'interface (HUD), avec LibGDX.
- *Contrôleur* : récupère les clics, convertit les coordonnées de l'écran en case `(x, y)` et appelle les méthodes de construction ou de destruction du modèle.

**2. Pluggable Factory et Prototype (patrons hybride et de création)**
- *Problème résolu* : ajouter ou modifier des bâtiments et leurs règles depuis Tiled sans recompiler le Java, en garantissant que chaque bâtiment posé est une instance indépendante.
- *Prototype* : la classe abstraite `PlaceableElement` implémente `Cloneable` et `clone()`. Elle stocke les caractéristiques lues dans Tiled (`id`, `price`, `targetLayer`, `requiredGround`, `requiredInfra`).
- *Pluggable Factory* : au lancement, le loader lit les propriétés personnalisées de Tiled et enregistre un prototype par type dans une `Map<String, PlaceableElement>`. Quand le joueur pose un élément, la fabrique clone le prototype correspondant.

**3. Observer (patron comportemental)**
- *Problème résolu* : mettre à jour le compteur d'or et la carte à l'écran (production passive, achats) sans que le modèle dépende de la vue.
- *Mise en œuvre* : `GameModel` (le sujet observé) hérite de la classe abstraite `Observable`, qui tient la liste des observateurs. Les vues (`IsometricMapView`, `HudView`) implémentent l'interface `Observer` : quand le modèle notifie un changement (or, tuile construite ou détruite), elles relisent son état, sans que le modèle les connaisse.

**4. Memento (patron comportemental)**
- *Problème résolu* : sauvegarder une partie et la recharger, sans ajouter au modèle des setters publics sur l'or ou la grille.
- *Mise en œuvre* : `GameModel` crée un `GameSave` avec `save()` et y revient avec `restore(save)`. Dans le cours, c'est le Memento qui a la méthode `restore()` et connaît son objet d'origine. Ici, un `GameSave` relu depuis un fichier ne connaît aucune partie : c'est donc le modèle qui le reçoit. Pas d'historique, car on n'a pas besoin d'annuler. `SaveFile` garde la sauvegarde dans un fichier JSON : c'est le `Caretaker` du cours.

Nous n'ajoutons pas d'autre patron : chacun de ces cinq répond à un problème réel du projet, et un patron de plus compliquerait le code sans rien apporter.

## 7. Architecture du projet

Arborescence du dépôt.

```text
Urbanis-Gestion-Game/
├── assets/                       <-- Ressources lues par le jeu (le jeu se lance depuis ce dossier)
│   ├── maps/                     <-- Cartes Tiled (.tmx), choisies au lancement
│   ├── tilesets/                 <-- Tilesets (.tsx) : propriétés personnalisées des sols et des éléments
│   ├── tiles/                    <-- Images (.png) des tuiles
│   └── saves/                    <-- Parties sauvegardées (.json), une par carte. Créé par le jeu, ignoré par git
│
├── docs/                         <-- Diagrammes de classes du rapport (.png) et leur source Mermaid (.mmd)
│
├── tools/
│   └── tiles_generator.py        <-- Script Python (Pillow) qui a généré les images des bâtiments
│
├── core/src/main/java/com/urbanis/
│   ├── model/                    <-- 100 % Java pur (ZÉRO import LibGDX)
│   │   ├── observer/             <-- Patron Observer
│   │   │   ├── Observer.java
│   │   │   └── Observable.java
│   │   ├── grid/                 <-- Carte et règles de validation des 3 couches
│   │   │   ├── GameMap.java      <-- Grille 2D de Tile + revenu total de la carte, copyGrounds()
│   │   │   └── Tile.java         <-- Sol (String) + tableau des couches 1 et 2 : canPlace(), place(), destroyTopLayer(), getIncome(), getElements()
│   │   ├── entity/               <-- Hiérarchie POO & Patron Prototype (4 fichiers)
│   │   │   ├── PlaceableElement.java <-- Classe abstraite (Cloneable) : id, price, targetLayer, requiredGround, requiredInfra, getIncome() = 0 par défaut
│   │   │   ├── Infrastructure.java   <-- Couche 1 (Béton, Pont), requiredInfra = "EMPTY"
│   │   │   ├── IncomeElement.java    <-- Couche 2 (Ferme, Maison, Port), redéfinit getIncome()
│   │   │   └── NonIncomeElement.java <-- Couche 2 (Route, Champ, Statue), revenu = 0
│   │   ├── factory/              <-- Patron Pluggable Factory
│   │   │   └── PluggableFactory.java <-- Map<String, PlaceableElement> + méthode build(String id)
│   │   ├── GameSettings.java     <-- Réglages de la partie lus dans Tiled, vérifiés à la création
│   │   ├── GameSave.java         <-- Patron Memento : état d'une partie sauvegardée (or, temps, éléments posés)
│   │   ├── SavedElement.java     <-- Un élément d'un GameSave : x, y, id
│   │   └── GameModel.java        <-- Or, timer de revenus, construct(x, y, id), destroyTopLayer(x, y), save(), restore(save)
│   │
│   ├── loader/                   <-- Pont entre Tiled et le jeu (Utilise LibGDX)
│   │   ├── TiledMapLoader.java   <-- Parse le .tmx / .tsx, remplit la factory et extrait les textures
│   │   ├── TiledProperties.java  <-- Lit les propriétés d'une tuile ou de la carte, avec des erreurs qui disent où corriger
│   │   └── MapLoadResult.java    <-- Résultat du chargement : GameMap + PluggableFactory + GameSettings + textures + taille des tuiles (Disposable)
│   │
│   ├── storage/                  <-- Parties sauvegardées (Utilise LibGDX pour le JSON)
│   │   └── SaveFile.java         <-- Écrit un GameSave en JSON et le relit, refuse un fichier abîmé
│   │
│   ├── view/                     <-- Rendu graphique (Implémente Observer)
│   │   ├── IsometricMapView.java <-- Affiche les 3 couches via le dictionnaire de TextureRegion, déplace et zoome la caméra
│   │   ├── HudView.java          <-- Affiche l'or, le menu de construction dynamique et les messages
│   │   ├── BuildButton.java      <-- Un bouton du menu de construction (prototype, icône, position, prix abordable ou non)
│   │   ├── HudPainter.java       <-- Dessine les rectangles, bordures et textes du HUD, partagé par HudView et BuildButton
│   │   └── IsometricProjection.java <-- Conversion case (x, y) <-> position dans le monde, pour dessiner et pour cliquer
│   │
│   ├── controller/               <-- Entrées utilisateur
│   │   └── GameController.java   <-- Clic souris -> coordonnées grille (x, y) -> appelle GameModel ; flèches et molette -> caméra ; F5 et F9 -> sauvegarde
│   │
│   └── UrbanisGame.java          <-- Point d'entrée : lance le Loader et connecte MVC
│
├── lwjgl3/                       <-- Lanceur Desktop généré par gdx-liftoff
├── run.bat                       <-- Script de lancement rapide Windows (exigé dans le sujet)
├── run.sh                        <-- Script de lancement rapide Linux/Mac (exigé dans le sujet)
├── GUIDE_TILED.md                <-- Mode d'emploi pour que le prof crée sa propre carte
└── README.md                     <-- Documentation générale, architecture et membres du groupe
```

# Deux choix de conception

## Ranger un élément dans la bonne couche de `Tile`

**Objectif :** pas d'`instanceof`, et pas de dépendance circulaire entre `entity` et `grid`.

**Pourquoi pas `placeOn(Tile tile)` dans les entités :** `Tile` utilise déjà `PlaceableElement`. Si `PlaceableElement` utilisait aussi `Tile`, les packages `entity` et `grid` dépendraient l'un de l'autre, alors que le sujet demande de minimiser les dépendances.

**Solution retenue :** c'est `Tile` qui range l'élément, à partir de sa couche cible.

* `Tile` contient son sol (`String`, couche 0) et un tableau `PlaceableElement[] layers` de 2 cases : la couche 1 est rangée dans `layers[0]`, la couche 2 dans `layers[1]`. Une case `null` est une couche vide.
* Dans `model`, le nombre de couches n'est écrit que dans `Tile`, sans constante `static`. `IsometricMapView` (3 couches à dessiner, sol compris) et `TiledMapLoader` (un calque Tiled par couche) en dépendent aussi : ajouter une couche demanderait de les modifier.
* Le package `entity` ne connaît pas `Tile` et ne dépend d'aucun autre package.
* `Tile` n'a pas de setter public : seules ses méthodes modifient les couches.

| Méthode de `Tile` | Comportement |
| :-- | :-- |
| `canPlace(PlaceableElement element)` | Renvoie `true` si la couche `element.getTargetLayer()` **et toutes les couches au-dessus** sont vides, et si `element.canBePlacedOn(ground, infraId)` est vrai. `infraId` est l'id de l'élément en couche 1, ou `"EMPTY"` si elle est vide. |
| `place(PlaceableElement element)` | Si `canPlace` est vrai, range l'élément dans `layers[element.getTargetLayer() - 1]` et renvoie `true`. Sinon, ne change rien et renvoie `false`. |
| `destroyTopLayer()` | Vide la couche occupée **la plus haute** et renvoie `true`. Renvoie `false` si les couches 1 et 2 sont vides. Le sol ne se détruit jamais. |
| `getIncome()` | Additionne `getIncome()` de chaque couche occupée (polymorphisme : une infrastructure renvoie 0). |
| `getElements()` | Renvoie les éléments posés, du bas vers le haut, dans une nouvelle liste. Sert à sauvegarder la partie : reposés dans cet ordre, chacun retrouve l'infrastructure qu'il exige. |
| `getGround()`, `getElement(int layer)` | Lecture, pour les règles du modèle et pour la vue. |

Conséquences directes, sans cas particulier dans le code :
* on ne peut rien poser sous un élément existant (pas de béton sous un champ) ;
* on ne peut rien poser sur une couche 2 occupée (pas de route sur un champ) ;
* la destruction se fait toujours de haut en bas.

**Erreurs :** une couche cible invalide est une erreur de carte, donc une exception. `PlaceableElement` refuse une couche inférieure à 1. `Tile`, seule à connaître son nombre de couches, lève une `IllegalArgumentException` si la couche demandée n'existe pas.

## Choisir la classe à créer dans `TiledMapLoader`

Documenté dans `GUIDE_TILED.md` (section 10) : le loader choisit la classe à instancier selon les propriétés de la tuile dans le `.tsx`.
- Si layer == 1 -> new Infrastructure(...)
- Si layer == 2 et income > 0 -> new IncomeElement(...)
- Si layer == 2 et income == 0 -> new NonIncomeElement(...)

# Contrats entre les parties

Cette section fixe ce que chaque partie fournit aux autres, pour que chacun puisse coder en parallèle. Les noms et signatures ci-dessous font foi : si quelqu'un a besoin d'en changer un, il en parle au groupe **avant**, puis met cette section à jour.

## Qui fait quoi

| Partie | Package | Responsable |
| :-- | :-- | :-- |
| Entités | `model/entity` | Rémi (retouches faites par Hugo, PR #7) |
| Factory | `model/factory` | Hugo |
| Grille (`Tile`, `GameMap`) | `model/grid` | Enzo |
| Modèle de jeu (`GameModel`, `GameSettings`, `GameSave`, `SavedElement`) | `model` | Hugo |
| Loader et contrat Tiled | `loader` | Enzo (`GUIDE_TILED.md` : Hugo) |
| Sauvegarde en JSON (`SaveFile`) | `storage` | Marko |
| Vue (carte et HUD) | `view` | Rémi (caméra et messages de sauvegarde : Marko) |
| Contrôleur | `controller` | Hugo (flèches, molette, F5 et F9 : Marko) |
| Assemblage (`UrbanisGame`) et lanceur | `com.urbanis`, `lwjgl3` | Hugo |

## Sens des dépendances

```text
UrbanisGame ──> loader ──> model
     │                       ▲
     ├────> view ────────────┤   (lecture seule)
     ├────> storage ─────────┤   (GameSave et SavedElement seulement)
     └────> controller ──────┘   (actions)
```

* `model` ne dépend d'aucun autre package et n'importe **rien** de LibGDX.
* `loader`, `view`, `storage` et `controller` dépendent de `model`, jamais l'inverse.
* `view` ne fait que **lire** le modèle. Seul `controller` appelle les méthodes qui le modifient.
* `controller` utilise aussi `view` : la vue de la carte (case sous un clic, caméra) et le HUD (menu, messages), comme dans le MVC du cours, où le contrôleur connaît sa vue. La vue, elle, ne connaît pas le contrôleur.
* `controller` utilise `storage` pour sauvegarder et recharger. Le modèle et la vue ne connaissent pas `storage`.

## Contrat 1 : loader → reste du jeu (Enzo)

Le loader transforme une carte Tiled en objets du modèle. Les conventions Tiled (noms des calques, propriétés des tuiles) relèvent du contrat Tiled d'Enzo et sont décrites dans `GUIDE_TILED.md`. Ce que le loader **renvoie** est fixé ici.

### `TiledMapLoader` (`loader`)

```java
public MapLoadResult load(String filePath, String groundLayerName,
                          String infrastructureLayerName, String constructionLayerName)
```

* `filePath` : chemin de la carte depuis `assets/` (par exemple `"maps/first_map.tmx"`).
* `groundLayerName` : nom du calque de tuiles qui contient le sol (couche 0). Obligatoire : chaque case doit contenir un sol.
* `infrastructureLayerName`, `constructionLayerName` : noms des calques des couches 1 et 2. **Facultatifs** : la carte peut ne pas les avoir. Un calque de tuiles qui porte un autre nom est une erreur. Les éléments qui y sont peints sont posés gratuitement au début de la partie, avec les mêmes règles de pose qu'une construction du joueur (la couche 1 est donc remplie avant la couche 2).
* `UrbanisGame` utilise les noms `ground`, `infrastructure` et `construction`.

### `MapLoadResult` (`loader`)

Une classe `final` qui implémente `Disposable` (LibGDX). Elle garde la `TiledMap` chargée en attribut **privé** : les textures en dépendent, donc la carte reste en mémoire pendant toute la partie et n'est libérée que par `dispose()`.

| Méthode | Renvoie |
| :-- | :-- |
| `GameMap getGameMap()` | la grille, chaque `Tile` créée avec le sol lu dans Tiled |
| `PluggableFactory getFactory()` | la factory **créée et remplie par le loader** : `new PluggableFactory()`, puis un `addPrototype(...)` par élément du tileset. Pas de `Map` de prototypes à côté : la factory la contient déjà. |
| `GameSettings getSettings()` | les réglages de la partie, lus dans les propriétés de la carte (voir ci-dessous) |
| `Map<String, TextureRegion> getTextures()` | une texture par identifiant, en lecture seule : chaque sol (`"LAND"`, `"WATER"`…) et chaque élément (`getId()`) |
| `int getTileWidth()`, `int getTileHeight()` | la taille d'une tuile en pixels, lue dans le calque de sol. Elle sert à la vue pour passer de l'écran à la grille. |
| `void dispose()` | libère la `TiledMap` et ses textures. Appelée **une seule fois**, par `UrbanisGame.dispose()`, à la fermeture du jeu. |

### Règles du loader

* Si le chargement échoue, le loader libère lui-même la `TiledMap` avant de relancer l'erreur. Sinon, il ne la libère **jamais** : c'est le rôle de `MapLoadResult.dispose()`.
* Le loader vérifie les données de Tiled et lève une `IllegalArgumentException` dont le message dit où est l'erreur (identifiant de l'élément, propriété, case). Une erreur de carte ne doit **jamais** passer sans message. En particulier :
  * une propriété obligatoire manquante (`price`, `requiredGround`, `requiredInfra`…) est une erreur, pas une valeur par défaut ;
  * une tuile de tileset qui a un `id` sans `layer`, ou un `layer` sans `id`, est une erreur ;
  * une case vide dans le calque de sol est une erreur. Aucun sol n'est écrit en dur dans le Java : les sols viennent tous de Tiled ;
  * une valeur qui n'est pas du bon type (`cent` ou `50.5` pour un `price`, par exemple) : erreur ;
  * deux tuiles avec le même `id`, sols et éléments confondus : erreur (les textures sont rangées par `id`) ;
  * une tuile du tileset sans image : erreur ;
  * une infrastructure (couche 1) avec un `income` non nul ou un `requiredInfra` autre que `EMPTY` : erreur, car le jeu l'ignorerait. Les valeurs attendues sont lues dans l'objet `Infrastructure`, pas réécrites dans le loader ;
  * un élément qui demande un sol inconnu : erreur ;
  * un élément qui demande une infrastructure inconnue (ni `EMPTY`, ni l'`id` d'une infrastructure de couche 1) : erreur ;
  * dans les calques des couches 1 et 2 : une tuile de la mauvaise couche, ou un élément qui ne peut pas être posé sur sa case : erreur ;
  * une carte qui n'est pas isométrique : erreur ;
  * un calque de tuiles dont le nom n'est pas connu du jeu ou déjà utilisé, ou un groupe de calques : erreur, car des éléments disparaîtraient sans message ;
  * une carte infinie : erreur, car LibGDX plante en la lisant ;
  * un élément dont l'infrastructure exigée ne se construit pas sur le sol exigé : erreur, car le joueur ne pourrait jamais le construire ;
  * une tuile dont l'`id` est `EMPTY`, mot réservé : erreur. `PlaceableElement` refuse aussi cet `id` ;
  * une propriété que le jeu ne lit pas sur une tuile du jeu (faute de frappe comme `incomme`, ou `price` sur un sol) : erreur. Les champs intégrés de Tiled (`type`, `probability`, `terrain`), que LibGDX range avec les propriétés, sont acceptés.
* Les messages désignent une tuile du tileset par **l'ID affiché par Tiled**. LibGDX numérote les tuiles de tous les tilesets à la suite (à partir du `firstgid` de chaque tileset) : le loader retire ce décalage.
* Les réglages de la partie sont lus dans les **propriétés de la carte** (`tiledMap.getProperties()`), pas dans celles d'un calque. Une propriété manquante est une erreur. Leurs valeurs sont vérifiées par `GameSettings`, le loader n'a pas à le refaire.
* **La case `(x, y)` du modèle est la case `(x, y)` de Tiled** : colonne `x`, ligne `y` comptée depuis le haut. `TmxMapLoader` range les lignes à l'envers (`getCell(x, 0)` est la **dernière** ligne de Tiled) : le loader lit donc la case du modèle `(x, y)` avec `getCell(x, hauteur - 1 - y)`.

### `GameSettings` (`model`)

Une classe `final` du modèle, créée par le loader, qui regroupe les réglages de la partie et **vérifie elle-même** leur validité dans son constructeur. Un `GameSettings` invalide ne peut donc pas exister. La règle « `incomeInterval` doit être strictement positif » appartient au jeu : elle est écrite dans le modèle, une seule fois.

```java
public GameSettings(String mapName, int startingBalance, float incomeInterval, int goalBalance)
```

| Paramètre | Getter | Contrainte (sinon `IllegalArgumentException`) |
| :-- | :-- | :-- |
| `mapName` | `getMapName()` | non `null` (sinon `NullPointerException`), peut être vide |
| `startingBalance` | `getStartingBalance()` | `>= 0` |
| `incomeInterval` | `getIncomeInterval()` | `> 0` et fini (ni infini, ni `NaN`), en secondes |
| `goalBalance` | `getGoalBalance()` | `>= 0`. `0` signifie une partie sans objectif. |

`boolean hasGoal()` renvoie `true` si `goalBalance > 0` : la règle « `0` = pas d'objectif » n'est écrite qu'à cet endroit, et `GameModel.isGoalReached()` s'en sert.

## Contrat 2 : `GameModel` (Hugo)

`GameModel` (`model`) étend `Observable`. Il est en Java pur et ne connaît ni la vue ni le contrôleur. Il contient l'or, le temps écoulé et toutes les règles du jeu.

### Création

```java
public GameModel(GameMap map, PluggableFactory factory, GameSettings settings)
```

Lève une `NullPointerException` si un paramètre est `null`. Le solde de départ vaut `settings.getStartingBalance()`.

### Actions (appelées par le contrôleur et par `UrbanisGame`)

| Méthode | Comportement |
| :-- | :-- |
| `boolean construct(int x, int y, String id)` | Construit l'élément `id` sur la case `(x, y)`. Renvoie `true` si la case est dans la carte, si le joueur a assez d'or et si l'élément peut être posé. Le prix n'est retiré **qu'après** une pose réussie. Sinon, renvoie `false` sans rien changer. |
| `boolean destroyTopLayer(int x, int y)` | Détruit la couche occupée la plus haute de la case, gratuitement et sans remboursement. Renvoie `false` si la case est hors de la carte ou si ses couches 1 et 2 sont vides. |
| `void advanceTime(float deltaSeconds)` | Fait avancer le temps. Chaque fois que `incomeInterval` secondes sont écoulées au total, le solde augmente du revenu de toute la carte. Le temps qui dépasse est conservé pour le cycle suivant. Le solde est plafonné à `Integer.MAX_VALUE`. |

Erreurs :
* un `id` qu'aucun prototype ne porte est une erreur de programmation : `IllegalArgumentException` (levée par la factory). C'est vrai pour toutes les méthodes qui prennent un `id`, questions comprises ;
* `advanceTime` avec un temps négatif, infini ou `NaN` : `IllegalArgumentException`.

Un refus normal du jeu (clic hors de la carte, pas assez d'or, case occupée) n'est **pas** une exception : la méthode renvoie `false`.

### Sauvegarde (patron Memento)

| Méthode | Comportement |
| :-- | :-- |
| `GameSave save()` | Renvoie l'état actuel de la partie, sans la changer. |
| `void restore(GameSave save)` | Remet la partie dans cet état. Les éléments suivent les règles de pose habituelles, sans être payés de nouveau. Si l'un d'eux est inconnu ou ne va pas sur sa case : `IllegalArgumentException`, et la partie en cours reste intacte. |

```java
public GameSave(int balance, float timeSinceLastIncome, List<SavedElement> elements)
public SavedElement(int x, int y, String id)
```

* `GameSave` et `SavedElement` ne peuvent pas être modifiés. Chaque paramètre a son getter.
* Ils vérifient leurs valeurs, avec une `IllegalArgumentException` : `balance` négatif, `timeSinceLastIncome` négatif, infini ou `NaN`, `id` `null` ou vide.
* Pour chaque case, `getElements()` donne la couche 1 avant la couche 2. Il faut garder cet ordre.
* Un `GameSave` ne contient que ce qui change pendant la partie : les sols, les prix et les réglages viennent de Tiled.

### Questions (pour le HUD)

Elles ne modifient rien. Le HUD les utilise pour afficher la raison d'un refus, sans enum de résultat.

| Méthode | Renvoie `true` si… |
| :-- | :-- |
| `boolean isInside(int x, int y)` | la case existe dans la carte |
| `boolean canAfford(String id)` | le solde couvre le prix de l'élément `id` |
| `boolean canBuildAt(int x, int y, String id)` | l'élément `id` peut être posé sur la case selon les règles des couches (l'or n'est pas pris en compte). Renvoie `false` si la case est hors de la carte. |
| `boolean isGoalReached()` | la partie a un objectif (`goalBalance > 0`) et le solde l'a atteint. La partie continue ensuite : c'est la vue qui affiche la victoire. |

`construct(x, y, id)` réussit donc exactement quand `isInside`, `canAfford` et `canBuildAt` sont vrais.

### Lecture de l'état (pour la vue)

La vue lit tout par `GameModel`, sans accès direct au `GameMap` ni aux `Tile` : elle ne peut donc pas modifier la carte en contournant l'or et les règles.

| Méthode | Renvoie |
| :-- | :-- |
| `int getBalance()` | le solde actuel |
| `int getGoalBalance()` | l'objectif (`0` si aucun) |
| `String getMapName()` | le nom de la carte |
| `int getMapWidth()`, `int getMapHeight()` | la taille de la carte, en cases |
| `String getGround(int x, int y)` | le sol de la case (couche 0) |
| `PlaceableElement getElement(int x, int y, int layer)` | l'élément de la couche `layer` (`1` ou `2`), ou `null` si elle est vide. Sans risque : un `PlaceableElement` ne peut pas être modifié. |
| `Collection<PlaceableElement> getPrototypes()` | les éléments constructibles, en lecture seule, dans l'ordre du tileset (menu de construction) |

`getGround` et `getElement` lèvent une `IndexOutOfBoundsException` si la case est hors de la carte (comme `GameMap.getTile`) : la vue ne parcourt que `0 <= x < getMapWidth()` et `0 <= y < getMapHeight()`. `getElement` lève une `IllegalArgumentException` si la couche n'existe pas (comme `Tile.getElement`).

### Notifications (patron Observer)

`GameModel` appelle `notifyObservers()` après chaque changement d'état : une construction réussie, une destruction réussie, un revenu encaissé, une partie restaurée. Un refus ne notifie personne. `advanceTime` notifie au plus une fois par appel, même si plusieurs revenus sont versés, et seulement si le solde a changé.

`Observer.update()` ne transmet aucune donnée : chaque observateur relit ce dont il a besoin avec les méthodes de lecture ci-dessus.

## Contrat 3 : vue (Rémi)

La vue affiche le modèle et rien d'autre. Elle utilise LibGDX, mais ne contient **aucune règle du jeu** et n'appelle **jamais** `construct`, `destroyTopLayer` ni `advanceTime` : seul le contrôleur agit sur le modèle.

### Les classes du package `view`

| Classe | Rôle |
| :-- | :-- |
| `IsometricMapView` | Dessine la carte : le sol et les couches 1 et 2 de chaque case. Possède la caméra du monde. |
| `HudView` | Dessine l'interface fixe : nom de la carte, or, objectif, menu de construction, messages (refus, sauvegarde). Possède la caméra de l'écran. |
| `IsometricProjection` | Convertit une case `(x, y)` en position dans le monde, et l'inverse. Utilisée par `IsometricMapView` pour dessiner **et** pour retrouver la case sous un clic. |
| `BuildButton` | Un bouton du menu de construction : son prototype, son icône, sa position et s'il est abordable. Il sait se dessiner et dire si un clic le touche. |
| `HudPainter` | Dessine les rectangles, les bordures et les textes du HUD. Partagé par `HudView` et `BuildButton`, pour écrire ce code une seule fois. Possède la police et la texture d'un pixel. |

Toutes les classes sont `final`. `BuildButton` et `HudPainter` ne sont visibles que dans le package `view` : ce sont des outils internes du HUD. Les classes sont écrites par Rémi, sauf `HudPainter` (Hugo) ; le déplacement et le zoom de la caméra, ainsi que `showInfo` et `showError`, sont de Marko.

### Principe commun aux deux vues : Observer

Une vue a deux méthodes, avec deux rôles différents :

* `update()` (de l'interface `Observer`) : appelée par le modèle **quand il change**. La vue relit le modèle et **prépare** ce qu'elle affiche (textures de chaque case, textes et boutons du HUD).
* `render(SpriteBatch batch)` : appelée par `UrbanisGame` **à chaque image**. La vue dessine ce qu'elle a préparé, sans relire le modèle.

C'est ce qui donne un vrai rôle au patron Observer : LibGDX redessine l'écran 60 fois par seconde, mais l'état du jeu ne change que de temps en temps. La vue ne recalcule ce qu'elle affiche que quand le modèle le lui signale.

Autres règles communes :

* Le constructeur prépare l'affichage de départ lui-même, car le modèle ne notifie qu'au premier changement.
* Une vue **ne s'inscrit pas elle-même** auprès du modèle : c'est `UrbanisGame` qui appelle `model.addObserver(view)` (contrat 5). Un objet qui se donne lui-même à un autre dans son constructeur peut être utilisé avant d'être complètement construit.
* Chaque vue possède **sa caméra** et s'en occupe dans `render` : elle règle la matrice de projection du `SpriteBatch`, puis appelle `begin()` et `end()`. `UrbanisGame` ne crée qu'**un seul** `SpriteBatch` pour tout le jeu, comme le recommande LibGDX, et le donne aux deux vues.
* `resize(width, height)` met à jour la caméra quand la fenêtre change de taille. `UrbanisGame` l'appelle sur les deux vues.
* Les textures appartiennent à `MapLoadResult` : les vues ne les libèrent **jamais**.
* Une texture manquante lève une `IllegalStateException` avec l'identifiant en cause.

### `IsometricMapView`

```java
public IsometricMapView(GameModel model, Map<String, TextureRegion> textures, IsometricProjection projection)
public void update()
public void render(SpriteBatch batch)
public void resize(int viewportWidth, int viewportHeight)
public OrthographicCamera getCamera()
public GridPoint2 screenToGrid(int screenX, int screenY)
public void moveCamera(float dx, float dy)
public void zoomCamera(float amount)
```

* **`update()`** remplit un tableau `TextureRegion[couche][x][y]` : la texture du sol (clé `getGround(x, y)`), puis celle de chaque couche occupée (clé `getElement(x, y, couche).getId()`), ou `null` si la couche est vide. Les recherches dans la `Map` de textures ne se font qu'au changement du modèle.
* **`render(batch)`** dessine couche par couche (sol, puis couche 1, puis couche 2) et, dans chaque couche, les cases du fond vers le devant (diagonales `x + y` croissantes).
* **Position des images** :
  * le sol est un cube plus haut que le losange d'une case (64×48 pour des cases de 64×32). Il est **descendu** de la différence de hauteur, pour que sa face du dessus coïncide exactement avec le losange de la case : un clic sur la face visible tombe ainsi sur la bonne case ;
  * les images des couches 1 et 2 sont posées avec leur coin bas-gauche sur celui du losange de la case.
  
  Règle des images, détaillée dans `GUIDE_TILED.md` (section 9) : 64 px de large ; pour un sol, la face du dessus occupe les 32 px du haut ; pour un élément, le bas de l'image est la pointe basse du losange (4 px plus haut pour un objet posé sur une dalle).
* **`screenToGrid(screenX, screenY)`** renvoie la case affichée à ce point de l'écran, avec exactement la caméra et la projection qui dessinent la carte. Comme `getPrototypeIdAt` du HUD, elle prend les coordonnées d'écran de LibGDX : le contrôleur n'a rien à convertir. La case peut être hors de la carte.
* **`getCamera()`** renvoie la caméra de la carte, pour les tests. Le constructeur la centre sur la carte.
* Le constructeur vérifie la texture du sol de chaque case, des éléments déjà posés **et de tous les prototypes** (`model.getPrototypes()`) : une texture manquante est signalée au chargement, et non au moment où l'élément est construit.
* **`moveCamera(dx, dy)`** déplace la caméra. Le décalage est multiplié par le zoom, pour que la carte défile à la même vitesse à l'écran quel que soit le zoom. Le centre de la caméra reste dans le rectangle qui entoure la carte : le joueur ne peut pas la perdre de vue.
* **`zoomCamera(amount)`** ajoute `amount` au zoom, borné entre 0,5 (vue rapprochée) et 2 (vue éloignée).

### `HudView`

```java
public HudView(GameModel model, Map<String, TextureRegion> textures)
public void update()
public void render(SpriteBatch batch)
public void resize(int width, int height)
public boolean covers(int screenX, int screenY)
public String getPrototypeIdAt(int screenX, int screenY)
public void setSelectedElementId(String elementId)
public void showRefusalFor(int gridX, int gridY, String elementId)
public void showInfo(String message)
public void showError(String message)
public String getStatusMessage()
public void clearMessage()
public void dispose()
```

| Méthode | Rôle |
| :-- | :-- |
| `HudView(model, textures)` | Crée un `BuildButton` par prototype, avec son icône. Une icône manquante lève une `IllegalStateException`. |
| `update()` | Relit le solde, l'objectif, la victoire et le nom de la carte et, pour chaque bouton, `canAfford(id)` (bouton grisé si trop cher). |
| `render(batch)` | Dessine la barre du haut (carte, or, objectif ou « Goal reached! », rappel des commandes), le message en cours et les boutons : icône, identifiant, prix, revenu s'il y en a un. Le bouton de l'élément choisi est encadré. |
| `covers(screenX, screenY)` | Renvoie `true` si le point est sur la barre du haut ou sur un bouton. Le contrôleur n'envoie alors pas le clic à la carte cachée derrière. |
| `getPrototypeIdAt(screenX, screenY)` | Renvoie l'`id` du bouton sous le clic, ou `null`. Prend directement les **coordonnées d'écran de LibGDX** (origine en haut à gauche) : le contrôleur n'a rien à convertir. |
| `setSelectedElementId(id)` | Mémorise l'élément à encadrer (`null` : aucun). C'est le contrôleur qui garde l'élément choisi : le HUD ne fait que l'afficher. |
| `showRefusalFor(x, y, id)` | Affiche la raison d'un refus de construction, en **posant les questions au modèle** : `canAfford(id)` est appelée en premier (un `id` inconnu lève donc toujours une exception), puis le message dépend de `isInside(x, y)`, `canAfford(id)` et `canBuildAt(x, y, id)`. Passe par `showError`. |
| `showInfo(message)`, `showError(message)` | Affichent un message dans un cadre vert (réussite) ou rouge (erreur), pendant 3 secondes. Un message `null` lève une `NullPointerException`. |
| `getStatusMessage()` | Renvoie le message affiché, ou `null`. Sert aux tests. |
| `clearMessage()` | Efface le message affiché. Le contrôleur l'appelle après une construction réussie. |
| `dispose()` | Libère la police et la texture d'un pixel, que le HUD a créées à travers son `HudPainter`. `HudView` implémente `Disposable`. |

Le menu suit `getPrototypes()` : un bâtiment ajouté dans Tiled y apparaît sans toucher au Java.

### `IsometricProjection`

```java
public IsometricProjection(int tileWidth, int tileHeight)
public Vector2 gridToWorld(int gridX, int gridY)
public Vector2 gridToWorld(int gridX, int gridY, Vector2 out)
public GridPoint2 worldToGrid(float worldX, float worldY)
public int getTileWidth()
public int getTileHeight()
```

* `tileWidth` et `tileHeight` : la taille du losange d'une case en pixels, donnée par `MapLoadResult.getTileWidth()` et `getTileHeight()`. Une taille nulle ou négative lève une `IllegalArgumentException`.
* Convention : la case `(0, 0)` est en haut, centrée sur l'origine du monde. `x` croissant descend vers la droite, `y` croissant descend vers la gauche, comme dans une carte isométrique de Tiled.
* `gridToWorld` renvoie le coin bas-gauche du rectangle qui entoure le losange de la case. Elle est **surchargée** : la version avec `out` remplit un `Vector2` existant, pour ne pas créer un objet par case à chaque image.
* `worldToGrid` renvoie la case sous un point du monde (après `camera.unproject`). Elle peut renvoyer une case hors de la carte : c'est `GameModel` qui refuse alors l'action, avec `false`.
* Classe de calcul pur (`Vector2` et `GridPoint2` sont de simples classes de calcul de LibGDX) : elle se teste en JUnit sans lancer le jeu (`IsometricProjectionTest`).

## Contrat 4 : contrôleur (Hugo)

* `GameController` (`controller`) hérite d'`InputAdapter` (LibGDX) et redéfinit `touchDown(screenX, screenY, pointer, button)`, `scrolled(amountX, amountY)` et `keyDown(keycode)`, au lieu d'implémenter toutes les méthodes d'`InputProcessor`.
* Il connaît le modèle, le HUD, la vue de la carte (pour la case sous un clic et pour la caméra) et le `SaveFile`. Il retient l'élément choisi (son `id`, `null` au départ).
* **Clic gauche** :
  1. si `hud.getPrototypeIdAt(screenX, screenY)` renvoie un `id`, cet élément devient l'élément choisi, puis `hud.setSelectedElementId(id)`. Un clic sur le bouton de l'élément déjà choisi le désélectionne (`null`) ;
  2. sinon, si un élément est choisi et que `hud.covers(screenX, screenY)` est faux : conversion du clic en case avec `mapView.screenToGrid(screenX, screenY)`, puis `model.construct(x, y, id)`. En cas de succès, `hud.clearMessage()` ; en cas de refus, `hud.showRefusalFor(x, y, id)` ;
  3. sinon (aucun élément choisi, ou clic sur la barre du haut), le clic est ignoré.
* **Clic droit** : ignoré si `hud.covers(screenX, screenY)` est vrai. Sinon, conversion du clic en case de la même façon, puis `model.destroyTopLayer(x, y)`. Un refus (rien à détruire) n'affiche rien.
* **Flèches** : `update(deltaSeconds)`, appelée à chaque image par `UrbanisGame`, regarde quelles flèches sont enfoncées et appelle `mapView.moveCamera(dx, dy)`. La distance est proportionnelle au temps écoulé : la carte défile tant que la touche est enfoncée, à la même vitesse quelle que soit la fréquence d'affichage.
* **Molette** : `scrolled` appelle `mapView.zoomCamera(...)`. Vers le bas, on dézoome ; vers le haut, on zoome.
* **F5** : `saveFile.write(model.save())`, puis `hud.showInfo("Game saved.")`. Si l'écriture échoue, `hud.showError(...)` affiche le message de l'exception.
* **F9** : si `saveFile.exists()` est faux, `hud.showError("No saved game for this map.")`. Sinon, `model.restore(saveFile.read())`, puis `hud.showInfo("Game loaded.")`. Si la sauvegarde est refusée, `hud.showError(...)` affiche le message de l'exception, et la partie continue sans changement. Les vues ne sont pas appelées : `restore` les notifie.
* Il n'applique **aucune** règle du jeu : il transmet les actions au modèle, et c'est le HUD qui demande au modèle la raison d'un refus. La caméra ne concerne que la vue : le modèle n'en sait rien.

## Contrat 5 : assemblage dans `UrbanisGame`

`UrbanisGame` est le seul endroit qui connaît toutes les parties :

1. `create()` :
   * charge la carte avec `new TiledMapLoader().load(cheminDeLaCarte, "ground", "infrastructure", "construction")` ;
   * crée `new GameModel(result.getGameMap(), result.getFactory(), result.getSettings())` ;
   * crée le `SpriteBatch` et `new IsometricProjection(result.getTileWidth(), result.getTileHeight())` ;
   * crée `new IsometricMapView(model, result.getTextures(), projection)` et `new HudView(model, result.getTextures())`, puis **les inscrit** avec `model.addObserver(mapView)` et `model.addObserver(hud)` ;
   * crée le `SaveFile` de la carte : `saves/first_map.json` pour `maps/first_map.tmx`, avec `Gdx.files.local(...)` car `Gdx.files.internal(...)` est en lecture seule ;
   * crée le `GameController` (modèle, vues et `SaveFile`) et le donne à LibGDX avec `Gdx.input.setInputProcessor(controller)`.
2. `render()` : appelle `model.advanceTime(delta)` et `controller.update(delta)` avec `delta = Gdx.graphics.getDeltaTime()`, efface l'écran, puis `mapView.render(batch)` et `hud.render(batch)`, dans cet ordre (le HUD par-dessus la carte).
3. `resize(width, height)` : appelle `mapView.resize(...)` et `hud.resize(...)`.
4. `dispose()` : appelle `hud.dispose()`, `batch.dispose()`, puis `result.dispose()` (carte Tiled et textures).

## Contrat 6 : sauvegarde dans un fichier (Marko)

```java
public SaveFile(FileHandle file)
public boolean exists()
public void write(GameSave save)
public GameSave read()
```

| Méthode | Comportement |
| :-- | :-- |
| `exists()` | Dit si une sauvegarde existe. Son absence est un cas normal, pas une exception. |
| `write(save)` | Écrit la partie en JSON (UTF-8), à la place de la précédente. Si c'est impossible : `IllegalStateException`, avec le chemin du fichier. |
| `read()` | Relit la partie. Si le fichier est abîmé, quelle qu'en soit la raison : `IllegalArgumentException`, avec un message qui commence par `The saved game cannot be read`. |

* Champs du fichier : `balance`, `timeSinceLastIncome` et `elements`, une liste de `{ x, y, id }` dans l'ordre de `GameSave.getElements()`.
* `SaveFile` ne connaît aucune règle du jeu : c'est `GameModel.restore` qui vérifie que la sauvegarde va avec la carte.
* Elle reçoit son fichier au lieu de le choisir : les tests lui donnent un dossier temporaire.

# Décisions prises

* Le projet est en **Java 21**.
* Tout le code est en anglais, Javadoc comprise.
* **Pas d'enum ni de `static`** (le prof trouve qu'ils cassent l'intérêt de la POO). Seule exception : le code généré par gdx-liftoff dans le module `lwjgl3` (le `main` du lanceur et `StartupHelper`).
* Le sol est un `String` (`"LAND"`, `"WATER"`) venant de Tiled. Le loader vérifie que chaque sol demandé existe dans la carte.
* Un seul couple `requiredGround` / `requiredInfra` par élément : une route sur terre et une route sur pont sont deux prototypes (deux textures dans Tiled).
* `PlaceableElement` vérifie elle-même ses règles avec `canBePlacedOn(String ground, String infraId)`. `Tile` vérifie que la couche visée et toutes celles au-dessus sont vides, puis range l'élément selon `getTargetLayer()` (voir « Ranger un élément dans la bonne couche de `Tile` »).
* `construct` renvoie un `boolean`. Le HUD trouve la raison d'un refus avec `canAfford(id)`, `canBuildAt(x, y, id)` et `isInside(x, y)`.
* Le loader crée et remplit la `PluggableFactory` puis la renvoie dans `MapLoadResult`, avec la `GameMap`, les `GameSettings` et les textures. La vue lit l'état uniquement par `GameModel` (voir « Contrats entre les parties »).
* **La carte à jouer est choisie au lancement** (`./gradlew lwjgl3:run --args="maps/ma_carte.tmx"`, chemin relatif au dossier `assets`), sans recompiler. Sans argument, le jeu lance `maps/first_map.tmx`.
* **Le calque de sol d'une carte s'appelle `ground`** dans Tiled. Les calques facultatifs des couches 1 et 2 s'appellent `infrastructure` et `construction`.
* **Les parties sont sauvegardées en JSON**, car le sujet demande de manipuler des fichiers JSON. Les cartes restent en `.tmx`, le format de Tiled. Une seule sauvegarde par carte, sans menu ni historique.
* Chaque modification du projet est notée dans la section « Suivi des modifications » de `Compte_Rendu.md`.
