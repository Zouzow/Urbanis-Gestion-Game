# Urbanis (Gestion Game)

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
il faut implémenter de maniere intelligente des patrons de conceptions qui sont proposés dans le cours si tu es une ia et que tu as besoin du document qui les répértorie et les détailles , demandes a l'utilisateur de te joindre le fichier qu'a donné le professeur sur le moodle 

TRES IMPORTANT POUR LA NOTE : il faut que les regles de base de la POO soient respectées sans compliquer le code l'idée est d'avoir un projet avec une architecture clean et intelligente qui va utiliser les grands principes de la poo abstraction, surcharge...
```

## 2. Ampleur du projet

Le projet est un projet Java étudiant, l'objectif est qu'il soit simple, bien structuré et facilement compréhensible à lire.
Ce que le professeur veut pour qu'on ait une bonne note c'est qu'il retrouve dans notre projet et qu'il voit qu'on a compris les bonnes pratiques qu'il a voulu nous enseigner et ca passe par l'implémentation correcte et intelligente de un ou plusieurs patrons de conceptions qu'ils nous a présentés en cours
On va commencer par faire un projet de base (version beta), qu'on va essayer d'améliorer itération par itération, avec un projet valide à chaque itération (comme l'idée des branches GitHub), avec un projet fini à chaque itération.

## 3. Notre choix

L'objectif est de faire un moteur de jeu de gestion en utilisant Tiled. ce que le prof désire en format de rendu de jeu c'est que on puisse lui filer notre projet avec de la doc dont une partie qui explique comment generer une map pour notre jeu et qu'il puisse se generer sa propre map grace a la doc et jouer a notre jeu avec la map qu'il s'est crée lui meme

## 4. Détails du jeu

* Vue fixe isométrique (2D) inspiré de Polytopia

* Basé sur des tuiles

  * Chaque tuile est construite sur des couches

    * Couche 0 `Type de sol` (non constructible) : `Eau`, `Terre`

    * Couche 1 `Couche intermédiaire` (constructible) : `Béton`, `Pont`

    * Couche 2 `Construction` (constructible) : `Bâtiment`, `Champ`, `Route`

  * Ce qu'on construit sur la couche 2 dépend entièrement de ce qu'il y a sur la couche 0 et 1

    * `Terre` + `Béton` : on peut faire un `Bâtiment` ou `Route`.

    * `Terre` + `Vide` : on peut faire un `Béton` (couche 1) ou un `Champ` (couche 2).

    * `Eau` + `Pont` : on peut faire un `Bâtiments marins` ou `Route`.

    * `Eau` + `Vide` : on peut faire un `Pont` (couche 1).

    * Si la couche 2 est occupée, on ne peut rien construire (ni route ni béton sur un champ, par exemple) : il faut d'abord la détruire.

* Il y aura Une ressource ca sera des golds

  * On commence la partie avec un nombre défini de golds

  * On peut obtenir des golds en construisant des batiments (sur des tuiles) qui en produisent passivement possibilitée de faire des classes pour séparer les batiments qui generent des golds de ceux qui n'en generent pas

  * Elles seront utilisées pour construire/améliorer des batiments

  * Pendant le gameplay il est possible de détruire ce qui se trouve sur les couche 2 et 1 mais pas a la couche 0 ca ne coute pas de gold de détruire un batiment, il faut ABSolument détruire des couches de haut en bas , si la couche 1 et 2 sont construites, on doit d'abord détruire la couche 2 puis détruire la couche 1

  * On commence une partie avec x golds et pour en obtenir plus on doit connstruire certains batiments

* Inspiration de City Skyline (dans le gameplay)

## Idées pour l'implémentations :

il faut utiliser des interfaces et classes abstraites

## les patrons de conception qu'on va utiliser

1. MVC — Model-View-Controller (Patron Hybride)
   Problème résolu : Éviter de mélanger les règles du jeu (calculs d'or, validation des 3 couches de tuiles) avec le code d'affichage de LibGDX, et permettre aux membres du groupe de coder en parallèle sans conflits.

Utilisation concrète :

Model : Contient la grille de jeu, le stock d'or, la boucle de production passive et les règles de placement en Java pur (aucun import LibGDX).

View : Gère uniquement le rendu isométrique de la carte et l'affichage de l'interface (HUD) via LibGDX.

Controller : Récupère les clics souris, convertit les coordonnées écran en coordonnées de grille (x, y) et appelle les méthodes de construction ou de destruction du modèle.

2. Pluggable Factory + Prototype (Patrons Hybride et de Création)
   Problème résolu : Permettre d'ajouter ou de modifier des bâtiments et leurs règles directement depuis Tiled sans jamais recompiler le code Java, tout en garantissant que chaque bâtiment construit sur la carte soit une instance indépendante en mémoire.

Utilisation concrète :

Prototype : La classe abstraite `PlaceableElement` implémente `Cloneable` et sa méthode `clone()`. Elle stocke les caractéristiques lues depuis Tiled (`id`, `price`, `targetLayer`, `requiredGround`, `requiredInfra`).

Pluggable Factory : Au lancement du jeu, le chargeur de carte lit les propriétés personnalisées définies dans Tiled et enregistre un prototype `PlaceableElement` par type dans un dictionnaire (`Map<String, PlaceableElement>`). Pendant la partie, lorsque le joueur pose un élément, la fabrique duplique le prototype correspondant via `clone()`.

3. Observer (Patron Comportemental)
   Problème résolu : Synchroniser l'affichage du compteur d'or et de la carte à l'écran lors de la production passive de ressources ou des achats, sans que le modèle n'ait de dépendance directe envers la vue.

Utilisation concrète : Le GameModel (sujet observé) maintient une liste d'observateurs. L'interface graphique (HudView) implémente l'interface Observer et rafraîchit automatiquement l'affichage dès que le modèle notifie une variation du stock d'or ou une modification d'une tuile.

Pour le moment on n'en ajoute pas plus pour que ca soit pas trop le bordel

## L'architecture de départ

(on pourra la modifier un peu pendant l'implémentation mais on garde en gros cette idée )

```text
Urbanis-Gestion-Game/
├── assets/                       <-- Ressources (Cartes .tmx, tilesets .tsx, images .png)
│   ├── maps/
│   │   └── default_map.tmx
│   └── tilesets/
│       └── urbanis_tileset.tsx   <-- Contient les propriétés personnalisées des bâtiments
│
├── core/src/main/java/com/urbanis/
│   ├── model/                    <-- 100 % Java pur (ZÉRO import LibGDX)
│   │   ├── observer/             <-- Patron Observer
│   │   │   ├── Observer.java
│   │   │   └── Observable.java
│   │   ├── grid/                 <-- Carte et règles de validation des 3 couches
│   │   │   ├── GameMap.java      <-- Grille 2D de Tile + revenu total de la carte
│   │   │   └── Tile.java         <-- Sol (String) + tableau des couches 1 et 2 : canPlace(), place(), destroyTopLayer(), getIncome()
│   │   ├── entity/               <-- Hiérarchie POO & Patron Prototype (4 fichiers)
│   │   │   ├── PlaceableElement.java <-- Classe abstraite (Cloneable) : id, price, targetLayer, requiredGround, requiredInfra, getIncome() = 0 par défaut
│   │   │   ├── Infrastructure.java   <-- Couche 1 (Béton, Pont), requiredInfra = "EMPTY"
│   │   │   ├── IncomeElement.java    <-- Couche 2 (Ferme, Maison, Port), redéfinit getIncome()
│   │   │   └── NonIncomeElement.java <-- Couche 2 (Route, Champ, Statue), revenu = 0
│   │   ├── factory/              <-- Patron Pluggable Factory
│   │   │   └── PluggableFactory.java <-- Map<String, PlaceableElement> + méthode build(String id)
│   │   └── GameModel.java        <-- Or, timer de revenus, construct(x, y, id), destroyTopLayer(x, y)
│   │
│   ├── loader/                   <-- Pont entre Tiled et le jeu (Utilise LibGDX)
│   │   ├── TiledMapLoader.java   <-- Parse le .tmx / .tsx et extrait données + textures
│   │   └── MapLoadResult.java    <-- DTO renvoyant : GameMap + Prototypes + Map<String, TextureRegion>
│   │
│   ├── view/                     <-- Rendu graphique (Implémente Observer)
│   │   ├── IsometricMapView.java <-- Affiche les 3 couches via le dictionnaire de TextureRegion
│   │   └── HudView.java          <-- Affiche l'or, le menu de construction dynamique et les alertes
│   │
│   ├── controller/               <-- Entrées utilisateur
│   │   └── GameController.java   <-- Clic souris -> coordonnées grille (x, y) -> appelle GameModel
│   │
│   └── UrbanisGame.java          <-- Point d'entrée : lance le Loader et connecte MVC
│
├── lwjgl3/                       <-- Lanceur Desktop généré par gdx-liftoff
├── run.bat                       <-- Script de lancement rapide Windows (exigé dans le sujet)
├── run.sh                        <-- Script de lancement rapide Linux/Mac (exigé dans le sujet)
├── GUIDE_TILED.md                <-- Mode d'emploi pour que le prof crée sa propre carte
└── README.md                     <-- Documentation générale, architecture et membres du groupe
```

# 2 détails a prendre en compte :

## Ranger un élément dans la bonne couche de `Tile`

**Objectif :** pas d'`instanceof`, et pas de dépendance circulaire entre `entity` et `grid`.

**Pourquoi pas `placeOn(Tile tile)` dans les entités :** `Tile` utilise déjà `PlaceableElement`. Si `PlaceableElement` utilisait aussi `Tile`, les packages `entity` et `grid` dépendraient l'un de l'autre, alors que le sujet demande de minimiser les dépendances.

**Solution retenue :** c'est `Tile` qui range l'élément, à partir de sa couche cible.

* `Tile` contient son sol (`String`, couche 0) et un tableau `PlaceableElement[] layers` de 2 cases : la couche 1 est rangée dans `layers[0]`, la couche 2 dans `layers[1]`. Une case `null` est une couche vide.
* Le nombre de couches n'est écrit que dans `Tile`, sans constante `static`.
* Le package `entity` ne connaît pas `Tile` et ne dépend d'aucun autre package.
* `Tile` n'a pas de setter public : seules ses méthodes modifient les couches.

| Méthode de `Tile` | Comportement |
| :-- | :-- |
| `canPlace(PlaceableElement element)` | Renvoie `true` si la couche `element.getTargetLayer()` **et toutes les couches au-dessus** sont vides, et si `element.canBePlacedOn(ground, infraId)` est vrai. `infraId` est l'id de l'élément en couche 1, ou `"EMPTY"` si elle est vide. |
| `place(PlaceableElement element)` | Si `canPlace` est vrai, range l'élément dans `layers[element.getTargetLayer() - 1]` et renvoie `true`. Sinon, ne change rien et renvoie `false`. |
| `destroyTopLayer()` | Vide la couche occupée **la plus haute** et renvoie `true`. Renvoie `false` si les couches 1 et 2 sont vides. Le sol ne se détruit jamais. |
| `getIncome()` | Additionne `getIncome()` de chaque couche occupée (polymorphisme : une infrastructure renvoie 0). |
| `getGround()`, `getElement(int layer)` | Lecture, pour les règles du modèle et pour la vue. |

Conséquences directes, sans cas particulier dans le code :
* on ne peut rien poser sous un élément existant (pas de béton sous un champ) ;
* on ne peut rien poser sur une couche 2 occupée (pas de route sur un champ) ;
* la destruction se fait toujours de haut en bas.

**Erreurs :** une couche cible invalide est une erreur de carte, donc une exception. `PlaceableElement` refuse une couche inférieure à 1. `Tile`, seule à connaître son nombre de couches, lève une `IllegalArgumentException` si la couche demandée n'existe pas.

## Choisir la classe à créer dans `TiledMapLoader`

À documenter clairement dans `GUIDE_TILED.md` : le loader choisit la classe à instancier selon les propriétés de la tuile dans le `.tsx`.
- Si layer == 1 -> new Infrastructure(...)
- Si layer == 2 et income > 0 -> new IncomeElement(...)
- Si layer == 2 et income == 0 -> new NonIncomeElement(...)

# Décisions prises

* Le projet est en **Java 21**.
* Tout le code est en anglais, Javadoc comprise.
* **Pas d'enum ni de `static`** (le prof trouve qu'ils cassent l'intérêt de la POO). Seule exception : le `main` du lanceur LibGDX.
* Le sol est un `String` (`"LAND"`, `"WATER"`) venant de Tiled. Le loader vérifie que chaque sol demandé existe dans la carte.
* Un seul couple `requiredGround` / `requiredInfra` par élément : une route sur terre et une route sur pont sont deux prototypes (deux textures dans Tiled).
* `PlaceableElement` vérifie elle-même ses règles avec `canBePlacedOn(String ground, String infraId)`. `Tile` vérifie que la couche visée et toutes celles au-dessus sont vides, puis range l'élément selon `getTargetLayer()` (voir « Ranger un élément dans la bonne couche de `Tile` »).
* `construct` renvoie un `boolean`. Le HUD trouve la raison d'un refus avec `canAfford(id)`, `canBuildAt(x, y, id)` et `isInside(x, y)`.
* Chaque modification du projet est notée dans la section « Suivi des modifications » de `Compte_Rendu.md`.
