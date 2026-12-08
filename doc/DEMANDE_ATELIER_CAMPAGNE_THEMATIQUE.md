# Demande : un défi créatif, une campagne à thème complète

> **Ouverte** (2026-12-08). Demande de Corentin à l'Atelier, en « petit défi créatif » :
>
> - « Imagine un décor (inspire-toi de ce que tu veux) en faisant un nouveau lot plutôt conséquent.
> - Tu imagines 5 maps complètes, avec ce nouveau lot, et je voudrais un lien entre les maps, un genre de lore, soit
>   avec simplement une "suite" de maps, soit avec d'autres informations.
> - Je voudrais que tu fasses comme si c'était une campagne à part, avec une progression dans la difficulté.
> - Et de ton côté Dungeon Defenders, tu vas la mettre dans un nouvel onglet avec le nom de la campagne en fonction du
>   thème choisi.
> - De plus je veux que tu ajoutes 1 boss avec un nouveau modèle plutôt complexe que tu choisis toi-même en fonction du
>   thème,
> - et 2 nouveaux monstres en fonction de ton thème, avec des fonctionnalités originales.
> - Pour continuer dans la lignée, j'aimerais également un nouveau héros, en fonction du thème également, avec là aussi
>   une ou plusieurs fonctionnalités originales. »

Le thème, le nom et l'histoire sont **au choix de l'Atelier**. Seule règle d'inspiration, celle de toujours : une
création originale, ni un niveau, ni un personnage, ni un monstre recopié d'un jeu existant.

## Qui fait quoi

| | Atelier | Dungeon Defenders |
|---|---|---|
| Thème, nom de la campagne, histoire | conçoit | affiche (onglet, textes) |
| Lot de décor | modèles, textures, blocs déployés | intègre, vérifie l'affichage |
| 5 maps | construit, règle les vagues | onglet, contrôles, tests |
| Boss et 2 monstres | modèles, animations, sons, fiches ; **propose** leurs mécaniques | code des mécaniques (Java), équilibrage |
| Héros | modèles des 6 tours, de l'arme et des effets des 2 sorts ; **propose** ses mécaniques | code du héros, des tours et des sorts |

## Étape 1 : la proposition, avant de construire

Une courte note (dans la branche de l'Atelier ou par message), pour que je vérifie que les mécaniques se codent et
que Corentin la voie :

1. Le thème, le nom de la campagne (nom de l'onglet), l'histoire en quelques lignes et le fil des cinq maps.
2. Le lot : son nom de série (préfixe des blocs, un id libre) et la liste des blocs prévus.
3. Le boss et les deux monstres : silhouette, taille, animations, et **la mécanique de chacun en une ou deux phrases**.
4. Le héros : son rôle, ses six tours (une phrase chacune), ses deux sorts, son arme.

Je réponds sur la faisabilité de chaque mécanique ; ensuite tout se construit sans attendre.

## Le lot de décor

- « Plutôt conséquent » : de l'ordre de 40 à 60 blocs, de quoi bâtir cinq maps différentes sans se répéter (sols,
  murs, toits, passages, éclairage, mobilier, grandes pièces en plusieurs blocs, éléments animés si le thème s'y prête).
- Règles connues : pas de faces superposées ni d'`uvlock` sur un modèle d'atlas (`tools/verifier-faces.py`), blocs en
  plusieurs parties entiers, `noOcclusion` pour ce qui ne remplit pas le cube, liquides du mod uniquement et enfermés.
- Les blocs vont dans un nouvel onglet créatif du lot, comme les séries existantes.

## Les cinq maps

- Namespace propre à la campagne : `dungeon_defenders_<campagne>` (minuscules et `_`), maps `<campagne>_01` à `_05`,
  `order` 1 à 5. Structures dans `src/main/resources/data/dungeon_defenders_<campagne>/structure/map/`, aperçus dans
  `src/main/resources/assets/dungeon_defenders_<campagne>/textures/gui/maps/`.
- Complètes : cristal sur un bloc plein hors du centre, spawners réglés par vague, coffres de mana dispersés,
  `player_spawn` dans la map (pas de salle dédiée), bloc de configuration (nom, heure).
- **Progression** : de la 1 à la 5, plus de portes, des chemins plus retors, plus de vagues et des effectifs plus
  forts. Les deux nouveaux monstres apparaissent au fil de la campagne (les présenter seuls avant de les mêler aux
  autres). **Le boss arrive à la dernière vague de la map 5** (il peut se montrer plus tôt dans le décor ou l'histoire).
- Mêmes principes que la campagne refaite : chemins intégrés à l'architecture, hauteurs données par les bâtiments, pas
  de symétrie, décor intégré aux volumes, ni clôture ni portillon, raccourci bas 2 × 2 pour les petits si utile,
  chaque porte ses monstres, difficulté selon la distance au cristal. Tailles variées.
- **Le lien entre les maps** : au choix, une suite de lieux (on avance d'une map à l'autre), et/ou des informations.
  Pour des textes, fournir pour chaque map un **texte d'introduction** de 2 à 4 phrases (français et anglais) : je
  l'afficherai à l'arrivée sur la map. Des indices dans le décor (pupitres avec livres écrits, inscriptions, ruines
  qui annoncent la map suivante) sont bienvenus.

## Le boss

- Un modèle « plutôt complexe » : grande silhouette, plusieurs parties qui bougent, glowmask si le thème s'y prête.
- Animations au minimum : `idle`, `walk`, `attack`, `hurt`, `death`, plus une par capacité spéciale et, si possible,
  une entrée en scène (`spawn`) et une transition de phase.
- Mécanique à proposer : par exemple des phases selon ses PV, une capacité qui oblige les joueurs à bouger ou à
  défendre autrement. Elle doit se lire à l'écran (animation ou effet avant le coup) et se contrer.
- Côté jeu, je lui ajoute une barre de boss et ce qui sort des fiches actuelles. Sa hitbox doit passer dans les
  chemins de la map 5.

## Les deux monstres

- Chacun avec une fonctionnalité **qui n'existe pas encore** dans le jeu. Ce qui existe : mêlée sur tours puis cristal,
  tir sur le cristal, vol, explosion au contact (kobold), coureur, brute. Pistes possibles, sans obligation : soigner
  ou protéger ses voisins, se diviser à la mort, désactiver une tour un moment, creuser sous un mur, devenir invisible
  loin des joueurs, porter un plus petit.
- Fiches de monstre et JSON d'ennemi comme les monstres actuels (voir [ATELIER.md](ATELIER.md) : `enemy/<id>.json`,
  œuf, noms, sons). Une animation pour chaque geste de la mécanique.

## Le héros

- Comme les quatre héros existants : **six tours et deux sorts**, plus une arme (le modèle tenu en main et dans
  l'écran de choix). Une ou plusieurs fonctionnalités originales, par rapport à l'Écuyer (bloquer, frapper),
  l'Alchimiste (ralentir, fragiliser, mana), l'Ingénieur (machines) et le Géomancien.
- Tours au format des 24 existantes (`atelier_tours/<id>.json`, rôles `idle`, `build`, `attack`, `hurt`, `upgrade`,
  `destroy`, os de visée et locator `bouche` si elle tire), projectiles et effets des sorts dans `atelier_projectiles`
  et `atelier_effets`.
- Je code les tours, les sorts, l'arme et l'entrée dans l'écran de choix des héros ; l'équilibrage suit les
  tours actuelles.

## Livraison

Par morceaux, dans cet ordre si possible : la proposition, le lot, les monstres et le boss, les tours du héros, puis
les maps une par une (une map peut déjà utiliser les monstres livrés). Sur `atelier/modeles`, comme d'habitude.

## Côté Dungeon Defenders, à la livraison

- Onglet : clé `dungeon_defenders.map_pack.dungeon_defenders_<campagne>` (nom de la campagne) dans les deux langues.
- Maps : `ATELIER_MAPS` et `map_paths` dans les tests, contrôle des fichiers, note dans [06-a-tester.md](06-a-tester.md).
- Monstres et boss : leurs mécaniques en Java (nouveaux types de comportement, voir
  [data-driven/ennemis.md](data-driven/ennemis.md)), barre de boss.
- Héros : entrée dans `HeroDefinition`, ses tours, ses sorts.
- Textes d'introduction : affichés à l'arrivée sur chaque map.
- Sur une branche à part (`feature/campagne-<campagne>`), au-dessus de `feature/atelier`.
