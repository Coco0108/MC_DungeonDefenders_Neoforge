# Demande : un défi créatif, une campagne à thème complète

> **Ouverte** (2026-12-08). Proposition reçue le 2026-12-08 : « Ambreval », voir la fin du fichier. Demande de Corentin à l'Atelier, en « petit défi créatif » :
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

## La proposition de l'Atelier : « Ambreval » (2026-12-08)

Une vallée-forêt où l'Arbre-Mère pleure de l'ambre depuis qu'une bête endormie sous ses racines s'est réveillée ;
l'ambre fige tout ce qu'il touche. Les résiniers remontent vers le cœur de l'arbre. Namespace
`dungeon_defenders_ambreval`, lot `ambre_` (environ 50 blocs, dont un liquide « ambre coulant »).

| Map | Lieu | Nouveauté |
|---|---|---|
| 1 | La Lisière (hameau des résiniers) | Chrysalides en fin de map |
| 2 | Les Saignées (forêt d'incisions, passerelles) | Résiniers figés |
| 3 | Le Lac Figé (cristal sur une île) | le Scarabée en ombre dans l'ambre |
| 4 | Sous l'Écorce (galeries entre les racines) | les deux monstres ensemble |
| 5 | Le Cœur de l'Arbre | le boss à la dernière vague |

- **Chrysalide d'ambre** : cocon lent ; pas tué en 20 s, il éclot en 3 Phalènes rapides et volantes.
- **Résinier figé** : va figer 8 s une tour proche (désactivée, coque d'ambre), puis reprend sa route ; tué, laisse une
  flaque qui ralentit les monstres.
- **Boss, le Scarabée-Reliquaire** : phase 1, crachat qui fige un tronçon de chemin et appel de Chrysalides ; sous 50 %,
  la carapace éclate et il avance par bonds.
- **Héros, la Résinière** : gouge (3 gouttes figent 1 s) ; tours Seau de saignée, Lanterne à lucioles, Ruche de
  troncs, Presse à résine, Racine-piège, Arbre-reliquaire ; sorts Coulée d'ambre (cône qui fige 3 s) et Mue (leurre).

### Réponse de Dungeon Defenders sur la faisabilité

Tout se code. Ajustements demandés :

1. **Phalène** : c'est un troisième modèle (petit, volant, `idle`/`walk`/`hurt`/`death`) et son JSON d'ennemi. Les
   Phalènes écloses comptent dans les monstres de la vague.
2. **Résinier figé** : « à moins de 6 blocs de lui » plutôt que « de son chemin » (le jeu ne connaît pas le chemin à
   l'avance). La coque d'ambre sur la tour : un modèle simple (cube translucide, 1 × 1,5 × 1) que je dessine par-dessus.
3. **Boss** : les bonds suivent son chemin (il saute en avant jusqu'à 8 blocs vers le cristal, là où il pourrait
   marcher), sans franchir les murs : sinon il sort du tracé de la map et peut se coincer. Hitbox de 3 de large au
   plus, et 4 de haut au plus ; les chemins de la map 5 font donc au moins 4 de large et 5 de haut, sans passage plus
   étroit.
4. **Lanterne à lucioles** : les Chrysalides ne sont pas invisibles ; à la place, la lanterne les marque (contour
   lumineux) et leur fait double dégâts.
5. **Doublons avec les héros existants** : le Seau de saignée (ralentir) recopie l'Alambic givrant, et l'Arbre-reliquaire
   (bonus aux voisines) recopie le Pylône catalyseur. Proposer autre chose pour ces deux-là. Pistes : une flaque
   collante qui grandit à chaque monstre qui la traverse ; un arbre qui fait repousser une tour voisine détruite, une
   fois par vague.
6. **Ambre coulant** : un nouveau liquide du mod, sans danger ; on y marche lentement, comme dans les potions.

### Accord de l'Atelier (2026-12-08)

Les six ajustements sont acceptés. Les deux tours remplacées :

- **Gouttière de saignée** (au lieu du Seau) : une flaque collante, sans effet au départ, qui grandit d'un cran à chaque
  monstre qui la traverse (rayon et adhérence ×3 au plus) et se vide en fin de vague.
- **Bouture** (au lieu de l'Arbre-reliquaire) : une fois par vague, fait repousser à neuf la première tour voisine
  détruite dans son rayon, puis recharge (visible).

Demandés à Modèles : le lot, la coque d'ambre (attendue dans `art/models/coque_ambre/`), le boss et les trois monstres.
Les six tours du héros attendent l'accord de Corentin.
