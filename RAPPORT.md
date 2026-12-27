# Rapport de projet : développement d'un moteur de jeu 2D avec LibGDX

## Urbanis : moteur de jeu de gestion isométrique piloté par Tiled

Dépôt GitHub : <https://github.com/Zouzow/Urbanis-Gestion-Game>

## Équipe et contributions

| Nom | Prénom | Numéro d'étudiant | Rôle |
| :-- | :-- | :-- | :-- |
| DEVILLE | Hugo | 22411738 | Développeur du modèle du jeu (`GameModel`, `GameSettings`, `PluggableFactory`), du contrôleur et de l'assemblage MVC ; contrats entre les parties et documentation |
| BERMOND | Enzo | 22406710 | Développeur de la grille (`Tile`, `GameMap`) et du chargement des cartes Tiled (`TiledMapLoader`) |
| RECAYTE | Rémi | 22408253 | Développeur des éléments constructibles (`entity`), du patron Observer et de l'affichage isométrique (`view`) |
| GABEL | Marko | 22300582 | Développeur de la caméra (déplacement et zoom dans `IsometricMapView`, flèches et molette dans `GameController`) et de la sauvegarde en JSON (`SaveFile`, touches F5 et F9) |

## En bref

- **Le jeu** : un jeu de gestion de ville en vue isométrique. On construit sur une grille à trois couches (sol, infrastructure, construction), on dépense de l'or et on en gagne grâce aux bâtiments producteurs.
- **Le moteur** : tout le contenu vient de Tiled (carte, sols, bâtiments, prix, revenus, règles de placement, réglages de la partie). Une nouvelle carte ou un nouveau bâtiment ne demande aucune ligne de Java. Une carte invalide est refusée avec un message qui dit quoi corriger.
- **La sauvegarde** : F5 enregistre la partie dans un fichier JSON, F9 la recharge.
- **L'architecture** : MVC, avec un modèle en Java pur, testable sans fenêtre. Le projet compte 160 tests JUnit.
- **Les patrons du cours** : MVC, Observer (le modèle prévient les vues sans les connaître), Prototype et Pluggable Factory (chaque élément décrit dans Tiled devient un prototype, et chaque construction en est un clone), Memento (sauvegarder et restaurer une partie sans ouvrir l'accès aux données du modèle).
- **Lancer le jeu** : avec un JDK 21, `sh run.sh` (Linux, macOS) ou `run.bat` (Windows). Pour créer sa carte : `GUIDE_TILED.md`.
- **La répartition** : Hugo 30 %, Enzo 25 %, Rémi 25 %, Marko 20 % (détail en section 3).

---

## Section 1. Introduction

### Contexte

Ce projet a été réalisé dans le cadre du cours de programmation orientée objet en Java (L3 Informatique). Le sujet demande de développer un moteur de jeu 2D avec la bibliothèque LibGDX, que l'on enrichit depuis l'éditeur de cartes Tiled sans jamais modifier le code Java.

Nous avons choisi un **jeu de gestion de ville en vue isométrique**, inspiré de Polytopia pour l'affichage et de Cities: Skylines pour le jeu. Le joueur construit sa ville tuile par tuile, dépense de l'or pour construire et en gagne grâce aux bâtiments producteurs.

### Objectifs

1. **Un moteur extensible depuis Tiled.** La carte, les sols, les bâtiments (prix, revenu, règles de placement) et les réglages de la partie sont tous décrits dans Tiled. Aucun identifiant de bâtiment n'est écrit dans le code Java. Une personne extérieure doit pouvoir créer sa propre carte, avec ses propres bâtiments, à l'aide de notre guide, puis y jouer.
2. **Une programmation orientée objet simple et maîtrisée** : encapsulation, héritage, polymorphisme, classes abstraites, interfaces, exceptions et collections, chacun utilisé pour une vraie raison.
3. **Des patrons de conception du cours utilisés à bon escient** : MVC, Observer, Prototype, Pluggable Factory et Memento, chacun pour résoudre un problème précis du projet.
4. **Un code propre, testé et documenté** : séparation MVC, Javadoc en anglais, tests JUnit.

---

## Section 2. Présentation du projet

### Technologies et outils utilisés

| Outil | Version | Usage |
| :-- | :-- | :-- |
| Java | 21 | Langage du projet |
| LibGDX | 1.14.2 | Fenêtre, affichage, clavier et souris, lecture des cartes `.tmx`, lecture et écriture du JSON |
| Tiled | 1.12.2 | Création des cartes et du tileset |
| Gradle | 9.9.2 (wrapper) | Compilation, tests, lancement |
| JUnit | 6.1.3 | Tests unitaires, avec `gdx-backend-headless` (LibGDX sans fenêtre) |
| Git et GitHub | — | Versions, une branche et une pull request par fonctionnalité |
| gdx-liftoff | — | Génération du squelette du projet LibGDX |
| IntelliJ IDEA | — | Développement |

Nous avons développé ce projet avec l'aide d'outils d'IA, pour le code comme pour la documentation.

### Fonctionnalités implémentées

**Le monde**
- Une carte en grille, affichée en vue isométrique.
- Chaque tuile a trois couches :
  - la couche 0, le sol, fixe et non constructible (par exemple la terre ou l'eau) ;
  - la couche 1, une infrastructure (par exemple du béton ou un pont) ;
  - la couche 2, une construction (par exemple une maison, un champ ou une route).

**Construire et détruire**
- Un menu (HUD) liste tous les éléments constructibles lus dans Tiled, avec leur prix. Un bouton est grisé quand le joueur n'a pas assez d'or.
- Clic gauche sur un bouton pour choisir un élément, puis clic gauche sur une tuile pour le construire.
- Un élément ne se pose que sur le sol et l'infrastructure qu'il demande. Par exemple, une maison se pose sur de la terre couverte de béton, et un pont sur de l'eau vide.
- On ne construit rien sur une tuile dont la couche 2 est occupée.
- Une construction refusée ne coûte rien. Le menu affiche la raison du refus : hors de la carte, pas assez d'or, ou tuile incompatible.
- Clic droit pour détruire. On détruit de haut en bas (la couche 2, puis la couche 1) ; le sol est indestructible. Détruire est gratuit et ne rembourse rien.

**L'économie**
- La partie commence avec un solde d'or fixé par la carte.
- À intervalle régulier, chaque bâtiment producteur rapporte son revenu.
- Objectif facultatif : le jeu signale quand le solde atteint l'objectif, puis la partie continue. Un objectif de `0` signifie une partie sans fin.

**Le chargement**
- La carte à jouer est choisie au lancement, sans recompiler.
- Une carte invalide est refusée avec un message qui dit quoi corriger. Par exemple :
  - une propriété manquante, mal écrite ou en trop ;
  - une case de sol vide ;
  - un élément qui demande un sol ou une infrastructure inconnus ;
  - deux éléments avec le même identifiant ;
  - une carte infinie, ou un calque mal nommé ;
  - un bâtiment que le joueur ne pourrait jamais construire.
- La partie peut commencer avec des éléments déjà posés, peints dans Tiled.

**La caméra**
- Les flèches déplacent la carte tant qu'elles sont enfoncées, à la même vitesse quelle que soit la fréquence d'affichage. Le joueur ne peut pas perdre la carte de vue.
- La molette zoome et dézoome, entre deux limites.

**La sauvegarde**
- F5 enregistre la partie, F9 la recharge, même après avoir fermé le jeu. Il y a une sauvegarde par carte, dans `assets/saves`.
- Un message confirme l'opération ou dit pourquoi elle a échoué.
- Une sauvegarde absente, abîmée ou qui ne va pas avec la carte ne change rien à la partie en cours.

### Configuration et ajout de contenu avec Tiled

Le guide pas à pas, avec la règle des images et la liste des messages d'erreur, est dans `GUIDE_TILED.md`. Cette section en donne le principe.

**Format des fichiers.** Le moteur manipule deux formats :
- **XML** pour les cartes (`.tmx`) et les tilesets (`.tsx`) : c'est le format par défaut de Tiled ;
- **JSON** pour les parties sauvegardées. `SaveFile` écrit et relit le fichier champ par champ, et vérifie son contenu.

Une sauvegarde ne contient que ce qui change pendant la partie. Les sols, les prix et les réglages restent dans Tiled, pour ne pas exister en double :

```json
{
  "balance": 1250,
  "timeSinceLastIncome": 0.5,
  "elements": [
    { "x": 5, "y": 9, "id": "CONCRETE" },
    { "x": 5, "y": 9, "id": "HOUSE" }
  ]
}
```

**Créer une carte**
1. Dans Tiled, créer une carte isométrique et un tileset dont chaque tuile porte des propriétés personnalisées (voir le tableau ci-dessous).
2. Peindre le sol dans un calque de tuiles nommé `ground`, sur une carte de taille fixe (non infinie). Chaque case doit contenir un sol.
   Facultatif : peindre des éléments dans les calques `infrastructure` (couche 1) et `construction` (couche 2). Ils sont posés gratuitement au début de la partie, s'ils respectent les règles de construction.
3. Renseigner les réglages de la partie dans les **propriétés de la carte** (Map > Map Properties).
4. Enregistrer la carte dans `assets/maps`, puis la lancer avec `sh run.sh maps/ma_carte.tmx` (ou `run.bat maps\ma_carte.tmx`).

**Propriétés de la carte**

| Propriété | Type | Rôle |
| :-- | :-- | :-- |
| `mapName` | texte | Nom affiché en haut du menu |
| `startingBalance` | int | Or au début de la partie (au moins 0) |
| `incomeInterval` | float | Temps entre deux versements des revenus, en secondes (strictement positif) |
| `goalBalance` | int | Or à atteindre ; `0` pour une partie sans objectif |

**Propriétés des tuiles du tileset**

| Propriété | Type | Pour qui | Rôle |
| :-- | :-- | :-- | :-- |
| `id` | texte | toutes | Identifiant unique (par exemple `LAND`, `CONCRETE`, `HOUSE`) |
| `layer` | int | toutes | `0` pour un sol, `1` pour une infrastructure, `2` pour une construction |
| `price` | int | couches 1 et 2 | Prix en or |
| `requiredGround` | texte | couches 1 et 2 | Sol exigé (l'`id` d'un sol) |
| `requiredInfra` | texte | couche 2 | Infrastructure exigée : `EMPTY` (aucune) ou l'`id` d'une infrastructure |
| `income` | int | couche 2 (facultatif) | Or rapporté à chaque versement ; `0` par défaut |

Une infrastructure ne rapporte rien et se pose toujours sur une couche 1 vide : si sa tuile a un `income` non nul ou un `requiredInfra` autre que `EMPTY`, le chargement s'arrête avec une erreur, plutôt que d'ignorer la propriété sans rien dire.

**Ajouter un nouveau bâtiment** se fait uniquement dans Tiled : on ajoute une image au tileset et on lui donne ses propriétés. Le moteur le crée au chargement et l'ajoute au menu, sans aucune ligne de Java.

**Comment le moteur interprète la carte**
- `TiledMapLoader` lit la carte avec le `TmxMapLoader` de LibGDX, puis les propriétés de la carte et des tuiles avec `TiledProperties`.
- Il refuse une carte infinie ou non isométrique, un calque de tuiles au nom inconnu ou en double, et un groupe de calques.
- Pour chaque tuile du tileset qui a un `id` et un `layer`, il fait selon la couche :
  - couche 0 : il enregistre un sol ;
  - couche 1 : il crée un prototype `Infrastructure` ;
  - couche 2 avec un revenu positif : un `IncomeElement` ;
  - couche 2 sans revenu : un `NonIncomeElement`.
- Il range chaque prototype dans la `PluggableFactory`, et chaque image sous son `id`.
- Il construit la grille du modèle (`GameMap`) à partir du calque `ground`.
- Il pose les éléments des calques `infrastructure` puis `construction`, s'ils existent, en passant par `Tile.place` : les règles de construction sont les mêmes que pour le joueur.
- Il vérifie que chaque sol et chaque infrastructure demandés existent bien, et qu'ils sont compatibles.
- Il lit les réglages de la partie dans les propriétés de la carte, et `GameSettings` vérifie leurs valeurs.

### Compilation et exécution

**Prérequis**
- Un JDK 21 (par exemple Eclipse Temurin).
- Une connexion Internet au premier lancement : le wrapper Gradle télécharge Gradle, LibGDX et JUnit. Il n'y a rien d'autre à installer.

**Compiler**

```sh
./gradlew build      # compile et lance les tests (gradlew.bat build sous Windows)
./gradlew test       # lance uniquement les tests
./gradlew javadoc    # génère la Javadoc dans core/build/docs/javadoc
```

**Lancer le jeu**

| Système | Carte par défaut | Carte de son choix |
| :-- | :-- | :-- |
| Linux, macOS | `sh run.sh` | `sh run.sh maps/ma_carte.tmx` |
| Windows | `run.bat` (ou un double-clic) | `run.bat maps\ma_carte.tmx` |

Le chemin de la carte est relatif au dossier `assets`. Sans les scripts : `./gradlew lwjgl3:run --args="maps/ma_carte.tmx"`.

---

## Section 3. Présentation technique du projet et contributions

### Architecture générale du moteur de jeu

Le moteur suit le patron **MVC** du cours. Le code est dans `core/src/main/java/com/urbanis` :

| Package | Rôle | Dépend de LibGDX ? |
| :-- | :-- | :-- |
| `model` | État de la partie, sa sauvegarde (`GameSave`) et toutes les règles du jeu : grille, éléments, or, temps | **Non** : Java pur, testable sans fenêtre |
| `model.observer` | Patron Observer (`Observable`, `Observer`) | Non |
| `model.entity` | Éléments constructibles et leur hiérarchie (Prototype) | Non |
| `model.factory` | Pluggable Factory | Non |
| `model.grid` | Grille (`GameMap`) et tuiles à couches (`Tile`) | Non |
| `loader` | Traduction d'une carte Tiled en objets du modèle | Oui |
| `storage` | Écriture et lecture d'une partie en JSON (`SaveFile`) | Oui |
| `view` | Affichage isométrique et menu (HUD) | Oui |
| `controller` | Transformation des clics et des touches en actions sur le modèle | Oui |
| `UrbanisGame` | Assemblage de toutes les parties et boucle de jeu | Oui |

**Sens des dépendances.** Le modèle ne connaît ni la vue, ni le contrôleur, ni LibGDX. Les vues lisent le modèle sans jamais le modifier. Le contrôleur agit sur le modèle. `storage` ne connaît que `GameSave` et `SavedElement`, et le modèle ne sait pas que le JSON existe. `UrbanisGame` est la seule classe qui connaît toutes les parties.

**Déroulement d'un clic.**
1. Le contrôleur interroge d'abord le HUD, dessiné par-dessus la carte. Un clic sur un bouton choisit un élément, et un clic sur un bouton ou sur la barre du haut n'atteint jamais la carte.
2. Sinon, il demande à `IsometricMapView` la case affichée à cet endroit (`screenToGrid`). La vue la calcule avec la caméra et l'`IsometricProjection` qui lui servent à dessiner la carte : la case cliquée est donc toujours celle que l'on voit.
3. Il appelle `model.construct(x, y, id)`.
4. Le modèle applique les règles, débite l'or, puis appelle `notifyObservers()`.
5. Les deux vues relisent l'état du modèle dans `update()`.

**Déroulement d'un chargement (F9).**
1. Le contrôleur demande à `SaveFile` si une sauvegarde existe, puis la lit : il obtient un `GameSave`.
2. Il appelle `model.restore(save)`. Le modèle prépare une nouvelle grille à part : la fabrique recrée chaque élément à partir de son `id`, et `Tile.place` applique les règles de pose habituelles.
3. Si tout est valide, la nouvelle grille remplace l'ancienne et `notifyObservers()` met à jour les vues. Sinon, une exception est levée avant tout changement, et le HUD affiche son message.

**Diagrammes de classes**

Ils ne montrent que les attributs et les méthodes principales. Le premier présente le modèle, le second ce qui l'entoure.

![Diagramme de classes du modèle](docs/diagram_model.png)

*Figure 1. Le modèle : `GameModel` et la grille, les éléments constructibles et leur fabrique, le patron Observer et la sauvegarde (`GameSave`).*

![Diagramme de classes du loader, des vues, du contrôleur et de la sauvegarde](docs/diagram_mvc.png)

*Figure 2. Le loader, les vues, le contrôleur et la sauvegarde. `UrbanisGame` crée aussi `GameModel`, `SaveFile` et les deux vues, et `BuildButton` lit son `PlaceableElement` : ces liens ne sont pas dessinés, pour garder le schéma lisible.*

Légende : flèche à triangle vide pour l'héritage (trait plein) ou l'implémentation d'une interface (pointillés), losange plein pour une composition, losange vide pour une agrégation, flèche simple pour une association, flèche en pointillés pour une simple utilisation. Devant un membre, `+` signifie `public`, `-` `private`, `#` `protected` et `~` visible dans le package.

### Patrons de conception

| Patron | Problème résolu | Mise en œuvre |
| :-- | :-- | :-- |
| **MVC** | Ne pas mélanger les règles du jeu avec l'affichage LibGDX ; pouvoir tester le modèle sans fenêtre ; coder à plusieurs en parallèle. | `model` en Java pur, `view` qui ne fait qu'afficher, `controller` qui transmet les clics. `UrbanisGame` joue le rôle de la classe principale du cours, qui crée et relie les trois. |
| **Observer** | Mettre à jour la carte et le compteur d'or quand l'état change (construction, revenus), sans que le modèle connaisse les vues. | `GameModel` hérite de la classe abstraite `Observable` et appelle `notifyObservers()` après chaque changement. `IsometricMapView` et `HudView` implémentent l'interface `Observer` et relisent le modèle dans `update()`. Elles sont inscrites par `UrbanisGame`, et non par elles-mêmes. |
| **Prototype** | Créer chaque construction à partir d'un modèle lu dans Tiled, sans connaître sa classe concrète. | `PlaceableElement` implémente `Cloneable`. Le clonage (`super.clone()`) est écrit une seule fois, dans la classe mère. |
| **Pluggable Factory** | Ajouter un bâtiment depuis Tiled sans écrire une méthode `buildX()` par type, comme dans la version du cours. | `PluggableFactory` range les prototypes dans une `Map<String, PlaceableElement>` remplie par le loader. `build(id)` renvoie un clone du prototype demandé. |
| **Memento** | Sauvegarder et recharger une partie sans ajouter de setter public sur l'or ou sur la grille. | `GameModel.save()` crée un `GameSave`, qui contient l'état de la partie et ne peut pas être modifié. `GameModel.restore(save)` y revient. `SaveFile` garde la sauvegarde dans un fichier, sans décider de ce qu'elle contient : c'est le `Caretaker` du cours. |

Nous n'avons pas ajouté d'autre patron : chacun de ceux-ci répond à un problème réel du projet.

**Pourquoi une `Map` dans la fabrique ?** Dans le cours, la Pluggable Factory a un attribut, un `setPrototypeX()` et un `buildPrototypeX()` par type : ajouter un type oblige à modifier la classe. Nos types sont décrits dans Tiled et inconnus à la compilation. La `Map`, indexée par l'`id`, remplace donc ces méthodes par une seule, `build(id)`.

**Le clonage est-il indispensable ?** Pas aujourd'hui. Un élément posé n'a pas d'état propre : tous ses attributs sont `final`, et toutes les maisons pourraient partager le même objet sans que le jeu change. Nous avons gardé le patron Prototype pour deux raisons :
- c'est la base de la Pluggable Factory du cours : la fabrique crée un `Infrastructure` ou un `IncomeElement` sans connaître sa classe ;
- chaque construction est déjà une instance distincte. Si un bâtiment reçoit un jour un état, comme un niveau d'amélioration, améliorer une maison ne changera pas les autres, et ni la fabrique ni la grille ne seront à modifier.

**Quelles différences avec le Memento du cours ?** Il y en a deux :
- dans le cours, c'est le Memento qui a la méthode `restore()` et qui connaît son objet d'origine. Ici, un `GameSave` relu depuis un fichier ne connaît aucune partie : c'est donc `GameModel` qui le reçoit ;
- dans le cours, le `Caretaker` garde un historique. Le nôtre ne garde qu'un état, car le jeu n'a pas de fonction « annuler ».

**Pourquoi une liste d'observateurs `private` ?** Dans le cours, elle est accessible aux sous-classes. Ici, `GameModel` n'a besoin que d'appeler `notifyObservers()` : il ne peut donc pas modifier la liste par erreur.

### Notions de programmation orientée objet

| Notion | Où dans le code |
| :-- | :-- |
| **Encapsulation** | Attributs `private` (et `final` dès que possible) partout. Le solde n'a pas de setter, même pour recharger une partie (voir Memento). Les collections sont renvoyées en lecture seule (`getPrototypes()`, `getTextures()`). Les vues ne reçoivent jamais la grille ni les tuiles : elles lisent l'état par les méthodes de `GameModel`. `TiledProperties` réunit les propriétés lues dans Tiled, leur lecture et leurs messages d'erreur. |
| **Classe abstraite** | `PlaceableElement` regroupe les attributs, les vérifications et le clonage communs. `Observable` regroupe la gestion de la liste des observateurs. |
| **Interface** | `Observer`, un contrat sans état, implémenté par les deux vues. |
| **Héritage** | `Infrastructure`, `IncomeElement` et `NonIncomeElement` héritent de `PlaceableElement`. `GameModel` hérite d'`Observable`. `GameController` hérite d'`InputAdapter` et `UrbanisGame` d'`ApplicationAdapter` (LibGDX). |
| **Polymorphisme et redéfinition** | `getIncome()` renvoie 0 dans `PlaceableElement` et est redéfinie dans `IncomeElement` : la grille additionne les revenus sans jamais tester le type d'un élément (aucun `instanceof`). LibGDX appelle `touchDown`, `keyDown`, `create` et `render` sans connaître nos classes. `PlaceableElement` redéfinit aussi `equals` et `hashCode` : deux éléments sont égaux s'ils ont la même classe et le même `id`. |
| **Surcharge** | `IsometricProjection.gridToWorld(x, y)` et `gridToWorld(x, y, out)`. La seconde réutilise un vecteur existant pour ne pas créer d'objet à chaque image. |
| **Exceptions** | Une erreur de programmation ou de carte lève une exception avec un message clair : `IllegalArgumentException` (prix négatif, propriété Tiled manquante, identifiant inconnu, sauvegarde abîmée) ou `NullPointerException`. Un refus normal du jeu (pas assez d'or) n'est **pas** une exception : `construct` renvoie `false`. De même, l'absence de sauvegarde est un cas normal : le contrôleur pose la question avec `exists()`. |
| **Collections** | `Map` des prototypes dans la factory, `List` des observateurs et des éléments sauvegardés, tableaux de tuiles et de couches, `Set` des sols connus dans le loader. |
| **L'objet applique ses propres règles** | `PlaceableElement.canBePlacedOn` vérifie le sol et l'infrastructure. `Tile.canPlace` vérifie les couches. `GameSettings` et `GameSave` vérifient leurs valeurs dans leur constructeur. `GameModel` ne fait que coordonner, et ajoute ce qui n'appartient à personne d'autre : l'or et le temps. |

**Choix volontaires**
- Deux classes pour la couche 2, `IncomeElement` et `NonIncomeElement`. Une seule classe, avec un revenu de 0 pour les éléments décoratifs, aurait aussi suffi. Nous les avons séparées pour que chaque classe dise clairement ce qu'elle représente, et pour qu'un élément sans revenu ne porte pas un attribut inutile. La grille n'a pas à les distinguer : elle appelle `getIncome()` sur tous les éléments.
- Aucun `enum` ni `static` dans notre code. Les seules exceptions sont dans le module `lwjgl3`, généré par gdx-liftoff : le `main` du lanceur et sa configuration, et `StartupHelper`, que nous n'avons pas modifié. Les sols et les identifiants sont des `String` venus de Tiled. C'est justement ce qui permet d'ajouter un sol ou un bâtiment sans modifier le Java.
- Pas de `record` : nous avons préféré des classes classiques, avec attributs privés, constructeur qui vérifie les paramètres et getters.

### Tests

Le projet compte 160 tests JUnit (`./gradlew test`), rangés dans `core/src/test`, à part du code du jeu. Le modèle en a 109, faciles à écrire parce qu'il ne dépend pas de LibGDX et que le temps lui est donné en paramètre (`advanceTime`) :

| Classe testée | Tests |
| :-- | :-- |
| `GameModel` | 48 |
| `PlaceableElement` et ses sous-classes | 19 |
| `GameSettings` | 13 |
| `PluggableFactory` | 11 |
| `Tile` | 10 |
| `GameMap` | 5 |
| `GameSave` et `SavedElement` | 3 |
| `TiledMapLoader` | 19 |
| `SaveFile` | 4 |
| `HudView` | 8 |
| `IsometricMapView` (caméra) | 5 |
| `IsometricProjection` | 5 |
| `GameController` | 10 |

Le loader, le contrôleur et les vues ont besoin de LibGDX. Leurs tests utilisent `gdx-backend-headless`, qui fait fonctionner LibGDX sans fenêtre, avec une fausse carte graphique qui ne dessine rien. Ceux du loader chargent de petites cartes volontairement fausses et vérifient le message d'erreur. Ceux de `SaveFile` écrivent dans un dossier temporaire, relisent la partie, et vérifient que neuf fichiers abîmés sont refusés. Le rendu à l'écran, lui, est vérifié à l'œil.

### Utiliser et étendre la librairie du moteur de jeu

**Sans écrire de Java (cas prévu pour l'utilisateur)**
- Nouvelle carte, nouveau sol, nouveau bâtiment, autres prix, revenus, règles de placement ou réglages de partie : tout se fait dans Tiled (voir la section 2).

**En Java**

| Pour… | Il faut… |
| :-- | :-- |
| Un nouveau type d'élément avec un comportement propre (par exemple un bâtiment constructible sur plusieurs sols) | Hériter de `PlaceableElement` et redéfinir la méthode concernée (ici `canBePlacedOn`), puis indiquer dans `TiledMapLoader.createPrototype` quand le créer. Le reste du moteur (factory, grille, modèle, vues) l'utilise sans modification, grâce au polymorphisme et au clonage. |
| Un nouvel affichage (par exemple une mini-carte ou des statistiques) | Implémenter `Observer`, lire l'état avec les getters de `GameModel`, puis l'inscrire dans `UrbanisGame` avec `model.addObserver(...)`. Le modèle n'est pas modifié. |
| De nouvelles commandes (clavier, molette) | Redéfinir la méthode correspondante d'`InputAdapter` dans `GameController`, qui appelle le modèle. |
| Une nouvelle donnée à sauvegarder | L'ajouter à `GameSave`, à `save()` et `restore()` dans `GameModel`, puis au JSON dans `SaveFile`. |
| Une nouvelle règle du jeu | La placer dans la classe qui possède les données (`PlaceableElement`, `Tile` ou `GameModel`), et la tester en JUnit sans lancer le jeu. |

### Répartition des tâches

Les pourcentages sont une estimation approximative de la part de chacun dans le travail total.

| Membre | Contributions au code Java | Autres contributions | Part du travail |
| :-- | :-- | :-- | :-- |
| Hugo DEVILLE | `PluggableFactory`, `GameSettings`, `GameModel`, `GameController`, assemblage dans `UrbanisGame`, `HudPainter`, `TiledProperties` ; sauvegarde dans le modèle (`GameSave`, `SavedElement`, `save()` et `restore()`) ; reprise d'une grande partie de `TiledMapLoader` ; retouches des entités (`canBePlacedOn`, vérifications des paramètres) et de la vue ; tests du modèle, du loader, des clics et du HUD | Conception du jeu et de l'architecture avec le groupe, rédaction des contrats entre les parties (`Urbanis.md`), corrections du tileset, `GUIDE_TILED.md`, scripts de lancement, README, rapport | 30 % |
| Enzo BERMOND | `Tile`, `GameMap` (avec leurs premiers tests), `TiledMapLoader` (écriture du loader, repris ensuite par Hugo), `MapLoadResult` | Conception du jeu et de l'architecture avec le groupe, carte et tileset Tiled, images des bâtiments et leur script (`tools/tiles_generator.py`) | 25 % |
| Rémi RECAYTE | `Observable`, `Observer`, `PlaceableElement` (dont `equals` et `hashCode`), `Infrastructure`, `IncomeElement`, `NonIncomeElement`, `IsometricProjection` (avec ses tests), `IsometricMapView`, `HudView`, `BuildButton` | Conception du jeu et de l'architecture avec le groupe, première version de la carte `first_map.tmx`, Javadoc complétée | 25 % |
| Marko GABEL | Caméra : déplacement avec les flèches, à la même vitesse à l'écran quel que soit le zoom, et zoom borné avec la molette (`moveCamera` et `zoomCamera` dans `IsometricMapView`, commandes dans `GameController`). Séparation MVC respectée : le contrôleur reçoit la commande, la vue déplace la caméra, le modèle n'en sait rien. Sauvegarde en JSON : `SaveFile`, touches F5 et F9 dans `GameController`, messages de réussite et d'erreur dans `HudView`. Tests de la caméra, de la molette et de la sauvegarde en JSON | Conception du jeu et de l'architecture avec le groupe, commandes de la caméra dans le README | 20 % |

**Organisation**
- Les grandes décisions ont été prises à quatre, en appel ou pendant les séances de TD : le game design, l'architecture et le choix des patrons de conception. Chacun a ensuite développé sa partie.
- Une branche par fonctionnalité, fusionnée dans `main` par une pull request.
- Des contrats entre les parties, rédigés par Hugo (ce que renvoie le loader, l'API du modèle, les règles de la vue, du contrôleur et de la sauvegarde), pour coder en parallèle sans se bloquer.
- Un journal des modifications dans `Compte_Rendu.md`.

---

## Section 4. Conclusion et perspectives

### Bilan

Les quatre objectifs de la section 1 sont atteints :

1. **Extensible depuis Tiled.** Une carte, un sol ou un bâtiment s'ajoutent sans modifier le Java. Une carte invalide est refusée avec un message qui aide à la corriger.
2. **Une POO simple.** Chaque notion du cours répond à un besoin du projet, et chaque classe applique ses propres règles.
3. **Des patrons utiles.** MVC et Observer séparent le modèle de l'affichage, la Pluggable Factory rend le jeu extensible, et Memento permet de sauvegarder sans casser l'encapsulation. Prototype est aujourd'hui le moins nécessaire, comme expliqué en section 3.
4. **Un code testé et documenté.** 160 tests couvrent le modèle, le loader, le contrôleur, la sauvegarde et une partie de la vue.

Le projet a aussi ses limites : `TiledMapLoader` reste la classe la plus longue, le dessin à l'écran n'est vérifié qu'à l'œil, et il n'y a qu'une sauvegarde par carte, que F5 remplace sans demander.

### Défis rencontrés

- **La grille isométrique.** Il fallait retrouver la bonne case à partir d'un clic, alors que l'axe `y` part du haut dans Tiled et du bas dans LibGDX. Tout le calcul est maintenant dans `IsometricProjection`, utilisée à la fois pour dessiner et pour cliquer, et le loader remet les lignes dans l'ordre de Tiled.
- **L'alignement des dalles en hauteur.** Les images des sols sont plus hautes que le losange d'une case (48 px contre 32), car elles montrent l'épaisseur du bloc. La vue les descend donc de cette différence, pour que leur face du dessus tombe exactement sur la case. Le béton et le pont ajoutent 4 px d'épaisseur : les bâtiments qui se posent dessus sont dessinés 4 px plus haut dans leur image. Cette règle est expliquée dans `GUIDE_TILED.md`.
- **Une branche `main` cassée.** La fusion de la première version du loader empêchait le projet de compiler. Nous l'avons annulée, puis le loader a été réécrit.
- **Le travail à quatre.** Nos parties dépendent les unes des autres. Nous avons donc écrit des contrats entre elles (`Urbanis.md`) : ce que chaque partie fournit aux autres, avec les noms des méthodes.

### Perspectives

- **Niveaux d'amélioration des bâtiments** : chaque bâtiment aurait son propre niveau, ce qui donnerait tout son sens au clonage du patron Prototype.
- Plusieurs sauvegardes par carte, à choisir dans un menu.
- D'autres ressources que l'or (population, énergie…), décrites elles aussi dans Tiled.
- Des bonus de voisinage (un champ rapporte plus près d'une ferme), configurables dans Tiled.
- Choisir sa carte dans un menu du jeu, plutôt qu'en ligne de commande.

---

## Annexes

### Ressources utilisées

- Documentation de LibGDX : <https://libgdx.com/wiki/>
- Documentation de Tiled : <https://doc.mapeditor.org/>
- gdx-liftoff, générateur de projets LibGDX : <https://github.com/libgdx/gdx-liftoff>
- Images des bâtiments, du béton et du pont : générées par notre script `tools/tiles_generator.py` (bibliothèque Pillow : <https://python-pillow.org/>).
- Images des sols (`land_tile.png`, `water_tile.png`) : générées par un script Python écrit avec l'aide d'une IA.
- Cours de programmation orientée objet et de patrons de conception (CM8, CM9 et supports « patrons de création, comportementaux, structurels et hybrides »)

Nous n'avons pas suivi de tutoriel.

### Documents du dépôt

- `README.md` : compiler et lancer rapidement
- `RAPPORT.md` : ce rapport, en Markdown
- `GUIDE_TILED.md` : créer sa propre carte
- `Urbanis.md` : sujet, conception et contrats entre les parties
- `Compte_Rendu.md` : journal des modifications
