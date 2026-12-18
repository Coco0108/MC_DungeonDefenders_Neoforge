# Ce que Dungeon Defenders lit de l'Atelier

L'**Atelier** est le mod bac à sable de Corentin (repo privé `Coco0108/MC_Atelier_Neoforge`). Chaque modèle
Blockbench y est testé en jeu et réglé dans une **fiche** JSON, puis **déployé** vers les mods qui le demandent
(`destinations` de la fiche). Ce document dit ce que Dungeon Defenders lit de ce qui arrive, où, et ce qu'il ignore.
Le format exact des fiches est dans le `CLAUDE.md` de l'Atelier (« Format de la fiche », « Objets et blocs ») et dans
ses `schemas/`.

## Les règles

- **L'Atelier est la seule source de vérité des modèles.** Les fichiers qu'il déploie ne se retouchent **jamais** ici :
  ni modèle, ni texture, ni fiche, ni son. Chaque fiche copiée porte un bloc `origine` avec une empreinte : une copie
  modifiée à la main bloque les déploiements suivants. Un fichier reçu qui pose problème se corrige **dans l'Atelier**,
  puis se redéploie.
- **Un monstre = des fichiers, pas du code.** Aucune classe par monstre, par objet ni par bloc : tout passe par le code
  générique du package `atelier/`. Si un besoin ne rentre pas dans la fiche, on fait évoluer le format (dans l'Atelier)
  et ce code générique, jamais un cas particulier.
- **Une fiche invalide est ignorée avec un message de log clair**, elle ne fait jamais planter le jeu.
- Les déploiements arrivent par GitHub, en commits `modele: <id> depuis l'atelier @<commit>` (`blocs: …` pour les
  blocs, `map: <id> …` pour une structure).

## Où arrivent les fichiers

Le namespace `atelier:` devient `dungeon_defenders:` dans tout ce qui est copié.

| Quoi | Où (sous `src/main/resources/`) | Lu par |
|---|---|---|
| Fiche d'un monstre | `data/dungeon_defenders/atelier_monstres/<id>.json` | `AtelierLoader` |
| Géométrie, animations (GeckoLib) | `assets/dungeon_defenders/geckolib/models/entity/<id>.geo.json`, `geckolib/animations/entity/<id>.animation.json` | GeckoLib (client), `AtelierLoader` (vérification, instants d'impact) |
| Textures, variantes, glowmask | `assets/dungeon_defenders/textures/entity/<id>/…` (`<texture>_glowmask.png` à côté si elle existe) | `AtelierMonsterRenderer` |
| Sons | `assets/dungeon_defenders/sounds/entity/<id>/<nom>.ogg` + entrées `entity.<id>.<nom>` de `assets/dungeon_defenders/sounds.json` | `AtelierSounds` |
| Ennemi de vague | `data/dungeon_defenders/dungeon_defenders/enemy/<id>.json` | `EnemyRegistry` (le système d'ennemis du mod, voir [data-driven/ennemis.md](data-driven/ennemis.md)) |
| Fiche d'un objet, sa texture | `data/dungeon_defenders/atelier_objets/<id>.json`, `assets/dungeon_defenders/textures/item/<id>.png` | `AtelierLoader`, `AtelierObjets` |
| Fiche d'un bloc, sa texture | `data/dungeon_defenders/atelier_blocs/<id>.json`, `assets/dungeon_defenders/textures/block/<id>.png` (et `_top`, `_bottom`, `_side`) | `AtelierLoader`, `AtelierObjets` |
| Bloc `modele` : modèle converti, forme | `assets/dungeon_defenders/models/block/<id>.json`, `data/dungeon_defenders/atelier_formes_bloc/<id>.json` | Minecraft (modèle), `BlocModele` (forme) |
| Fichiers natifs des objets et blocs | états de bloc, modèles et définitions d'objet (`items/<id>.json`), butin du bloc, tags d'outil, noms | Minecraft : **écrits par le déploiement**, pas par ce code |
| Structure de la taverne | `data/dungeon_defenders/structure/tavern.nbt` (blocs `atelier:` déjà renommés, blocs de réservation remplacés) et sa référence `data/dungeon_defenders/atelier_maps/taverne.json` (taille, remplacements, nombre de blocs, `origine`) | `TavernSpawn` (la structure) ; la référence n'est lue par aucun code |
| Effets, projectiles | `data/dungeon_defenders/atelier_effets/<id>.json`, `atelier_projectiles/<id>.json` | **rien** (références inertes, voir plus bas) |

## Au démarrage

`AtelierLoader.load` tourne à la **construction du mod** (`DungeonDefendersMod`), avant le gel des registres :
chaque fiche devient son propre type d'entité, et chaque son son événement. On ne peut pas en ajouter à chaud : ce
chargement ne passe donc **pas** par un reload listener de datapack, et les fiches doivent être **dans le jar**.
Ajouter ou modifier un monstre demande de rebâtir le mod (le `/reload` ne le relit pas).

Le log résume ce qui a été chargé :

```
Atelier : 1 monstre(s) chargé(s) [gluant], 0 fiche(s) rejetée(s) []
```

### Vérifications

Pour chaque fiche, un message par problème, puis la fiche est ignorée (repris de `FicheLoader` de l'Atelier) :

- nom de fichier invalide, `id` différent du nom du fichier, `id` déjà pris par une entité du mod
  (`mana_crystal`, `training_dummy`, `weapon_projectile`) ;
- valeur inconnue ou mal formée (le codec s'arrête à la première erreur de forme : `comportement`, `hitbox`…) ;
- modèle, animations ou texture introuvable, hors du namespace `dungeon_defenders`, ou hors du dossier que le jeu lit
  (GeckoLib 5 ne charge que `geckolib/models/` et `geckolib/animations/`) ; modèle sans `minecraft:geometry` ;
- rôle `idle` ou `walk` manquant, rôle vers une animation absente du `.animation.json` ;
- marqueur `impact` après la fin de son animation, instant de timeline qui n'est pas un nombre ;
- son de la fiche (`sons`) absent du `sounds.json` ;
- variante sans texture, déclarée deux fois, ou d'id invalide.

Simples avertissements (la fiche est chargée) : une section que Dungeon Defenders ne lit pas (voir « Ignoré »), un
champ inconnu, un monstre `neutre`/`hostile` sans rôle `attack`, une animation `attack` sans marqueur `impact`,
plusieurs marqueurs `impact`, une keyframe de son vers un événement non déclaré (elle serait muette), un comportement
`fuyard`/`marchand`.

## Les monstres

Un **type d'entité par fiche**, `dungeon_defenders:<id>`, et son œuf `dungeon_defenders:<id>_spawn_egg` (onglets
« Œufs d'apparition » et « Monstres »). **Une seule classe d'entité** (`atelier/AtelierMonster`), **un seul
modèle et un seul renderer** (`client/atelier/`), qui prennent tout dans la fiche.

| Champ de la fiche | Effet dans Dungeon Defenders |
|---|---|
| `modele`, `animations`, `texture` | Modèle et animations GeckoLib, texture principale |
| `variantes` | Tirée au hasard à l'apparition (la texture principale compte comme une variante), synchronisée, sauvegardée sous `Variante` : `/summon dungeon_defenders:<id> ~ ~ ~ {Variante:"rouge"}` |
| glowmask | Calque lumineux GeckoLib si `<texture>_glowmask.png` existe, pour cette texture seulement ; rien sinon |
| `roles_animation` | `idle`/`walk` selon le mouvement ; `attack` à chaque coup ; `hurt` quand il est blessé (jamais au milieu d'un coup) ; `death` à sa mort (le corps reste le temps de l'animation, 5 s au plus, sans basculer sur le côté) |
| `echelle`, `hitbox` | Taille du rendu (et de l'ombre), boîte de collision |
| `stats.pv`, `degats`, `vitesse` | Attributs vanilla : PV max, dégâts d'un coup **sur un joueur**, vitesse |
| `stats.recharge_attaque` | Secondes entre deux coups (défaut 1), jamais moins que l'animation `attack` |
| `comportement` | La réaction aux **joueurs** : `passif` ne les attaque jamais, `neutre` riposte, `hostile` les attaque à vue comme un zombie. `fuyard`/`marchand` se comportent en `passif` |
| `deplacement` | `sol` ; `vol` vole comme une abeille (pas de gravité ni de chute, vitesse de vol 2 × `vitesse`) |
| `sons` | `ambient`, `hurt`, `death` joués automatiquement (sinon les sons par défaut d'un monstre vanilla) ; les autres ne servent qu'aux keyframes des animations |
| `nom` | Nom affiché si le fichier de langue n'a pas `entity.dungeon_defenders.<id>` |
| `origine` | Réservé au déploiement : le jeu l'ignore |

### Le coup et son impact

Les dégâts d'un coup tombent à l'instruction `impact;` de la timeline de l'animation `attack`
(`"timeline": { "0.4": "impact;" }`), sinon à la moitié de l'animation. GeckoLib ne lit les instructions que côté client :
le serveur lit donc cet instant dans le `.animation.json` au démarrage (`Impact`, repris de l'Atelier). Une nouvelle
attaque ne part pas avant la fin de l'animation, ni avant `stats.recharge_attaque` secondes.

C'est vrai pour **tous** ses coups :
- sur un joueur (`comportement` `neutre`/`hostile`) : touché seulement s'il est encore à portée à l'impact, avec 1 bloc
  de marge pour un recul pendant le geste ;
- sur une tour ou le cristal, et pour un tir sur le cristal : les goals de Dungeon Defenders (`AttackPriorityTargetGoal`,
  `RangedAttackEterniaCrystalGoal`) passent par `AnimatedAttacker.strike`. Un zombie ou un squelette vanilla frappe
  toujours tout de suite ; un monstre de l'Atelier joue `attack` et les dégâts tombent à l'impact.

### C'est un `Monster`

L'entité générique étend `Monster`, pas seulement `PathfinderMob` : dans Dungeon Defenders, les tours, les armes des
héros, l'IA des vagues (`ModEvents.onMonsterSpawn`), l'XP, le score et le butin ne visent que des `Monster`.
Catégorie `MONSTER`, sans aucune apparition naturelle : il n'apparaît que par un spawner de map, un œuf ou `/summon`.

## Les objets et les blocs

Même principe : un objet par fiche d'objet, un bloc et son objet par fiche de bloc, enregistrés au démarrage
(`atelier/AtelierObjets`, repris d'`objet/AtelierObjets.java` de l'Atelier). Les objets vont dans l'onglet créatif
« Dungeon Defenders ». Les blocs ont **un onglet par série** (2026-11-28) : la série est le début de l'id jusqu'au
premier `_` (`taverne_*`, `puits_*`, `fonderie_*`…), et les décors `dd_*` vont avec la taverne. Les onglets suivent
l'onglet du mod et l'onglet « Monstres », dans l'ordre taverne, puis les maps de la campagne (`AtelierObjets.SERIES`, qui donne aussi le bloc
d'icône). Titre : `itemGroup.dungeon_defenders.blocs_<serie>`, sinon le nom de la série. Une nouvelle série a son onglet
sans code ; l'ajouter à `SERIES` et aux fichiers de langue pour choisir sa place, son icône et son titre.
Ce code ne fait qu'**enregistrer** : les fichiers natifs (états de bloc, modèles, définitions d'objet, butin du bloc,
tags d'outil, noms) arrivent avec le déploiement, comme l'Atelier les génère pour lui-même.

**Objet** `dungeon_defenders:<id>` : `pile` (1 à 99, défaut 64), `rarete` (`commun`, `peu_commun`, `rare`, `epique` :
couleur du nom), `brillant` (reflet d'enchantement), `nourriture` (`faim`, `saturation`, `toujours`).

**Bloc** `dungeon_defenders:<id>` et son objet :

| Champ | Effet |
|---|---|
| `durete`, `resistance` | Temps pour le casser ; résistance aux explosions (défaut : `durete`) |
| `outil`, `niveau` | `niveau` autre que `aucun` : ne tombe qu'avec le bon outil (le tag d'outil arrive avec le déploiement) ; un `niveau` sans `outil` est refusé |
| `lumiere` | 0 à 15 |
| `son` | `pierre`, `bois`, `terre`, `herbe`, `sable`, `metal`, `verre`, `laine`, `amethyste` |
| `transparent` | Comme le verre : ne cache rien derrière lui, rien n'y apparaît, on n'y étouffe pas |
| `modele: true` | Modèle Blockbench converti en modèle de bloc : sélection et collision suivent les boîtes de sa forme (`BlocModele`, repris de l'Atelier), il ne cache jamais les faces voisines et laisse passer la lumière du ciel |
| `orientation` (prompt v2) | `aucune` (défaut) ; `horizontale` (bloc `modele` seulement) : dessiné devant au nord, il regarde le joueur qui le pose, comme un four (état `facing`, forme tournée par quarts, `rotate`/`mirror` pour les structures : `BlocModeleOriente`, repris de l'Atelier) ; `axe` (cube seulement) : comme une bûche (`RotatedPillarBlock` vanilla, état `axis`) |
| `variantes` (prompt v2.2) | Poids des variantes d'aspect (`[6, 2, 1]` : `<id>`, `<id>_2`, `<id>_3`), tirées au hasard bloc par bloc par les états de bloc déployés ; rien à faire ici, le champ est seulement accepté |
| `type` (prompt v2) | `simple` (défaut) ou une **menuiserie**, la classe vanilla de l'équivalent en chêne : `porte` (`DoorBlock`, `BlockSetType.OAK`, `noOcclusion`, détruite par un piston), `trappe` (`TrapDoorBlock`, rien n'y apparaît), `escalier` (`StairBlock` des planches de chêne), `dalle` (`SlabBlock`), `barriere` (`FenceBlock`), `portillon` (`FenceGateBlock`, `WoodType.OAK`) ; barrière et portillon `forceSolidOn`. Forme du vanilla, pas de `.forme.json`. Avec `modele`, un modèle par état `models/block/<id>_<suffixe>.json` (porte : `bas_gauche`, `haut_gauche`, `bas_droite`, `haut_droite` ; trappe : —, `haut`, `ouverte` ; escalier : —, `interieur`, `exterieur` ; dalle : —, `haut` ; barrière : `poteau`, `cote` ; portillon : —, `ouvert`) ; sans, les templates vanilla avec sa texture. Les tags (`wooden_doors`, `wooden_fences`… : c'est eux qui font raccorder les barrières) et le butin (une porte ne donne qu'un objet) arrivent avec le déploiement |

Vérifications (fichier ignoré, un message par problème) : texture absente, `id` différent du nom du fichier, `id` déjà
pris (par un objet ou un bloc du mod, un œuf de monstre, ou entre un objet et un bloc de l'Atelier), `_spawn_egg`
réservé, `niveau` sans `outil`, bloc `modele` sans son modèle ou avec une forme invalide (boîtes de 6 nombres, de -16 à
32 pixels), menuiserie `modele` sans l'un de ses modèles d'état, menuiserie avec une `orientation`, `horizontale` sur un
cube, `axe` sur un bloc `modele` (les mêmes refus que l'Atelier). `cache` (bloc-cachette) : ignoré, avec un avertissement.

## Les blocs animés

Format du prompt de l'Atelier v2.3, qui a retenu tel quel celui de
[DEMANDE_ATELIER_BLOCS_ANIMES.md](DEMANDE_ATELIER_BLOCS_ANIMES.md). Premier déploiement : `d769cc0` (2026-11-28),
`dd_forge_v2`, `dd_dummy` et `dd_cristal_v2`.

**La fiche** : un champ `anime` dans un bloc `modele` simple : `modele` (`geckolib/models/block/<id>.geo.json`),
`animations` (`geckolib/animations/block/<id>.animation.json`), `texture` (`textures/geckolib/block/<id>.png`, hors de
l'atlas des blocs, glowmask `<texture>_glowmask.png` à côté), `roles_animation` (rôle → nom d'animation). Le modèle fixe,
sa texture et sa forme restent : objet en main, particules, forme, repli. Refusé (fiche ignorée) : `anime` sur une
menuiserie ou un cube, un fichier absent, un rôle vers une animation qui n'existe pas. Un rôle inconnu : avertissement.
Le chargeur lit l'instant d'effet de chaque rôle (`Atelier.impactBloc`, marqueur `impact` ou moitié de l'animation).

**Le code** (aucun code par bloc) :

| Classe | Rôle |
|---|---|
| `atelier/AnimationsBloc` | Les animations d'un bloc : un contrôleur, `idle` en boucle (`opened` quand il est ouvert), chaque rôle déclenché une fois par le serveur (`jouer`), envoyé par GeckoLib aux joueurs autour ; état ouvert synchronisé. `death` reste sur sa dernière image |
| `atelier/BlocAnimable` | Interface des block entities qui le portent (`jouer(role)`) |
| `atelier/BlocAnime`, `BlocAnimeOriente`, `BlocAnimeEntity` | Le bloc de décor animé (forme de rendu invisible) et son block entity, un type par bloc, enregistrés par `AtelierObjets` |
| `block/entity/AnimatedBlockEntity` | Base des blocs du jeu qui empruntent le modèle animé d'un décor : `ForgeBlockEntity`, `TavernCrystalBlockEntity`, `TrainingDummyBlockEntity`, `EterniaCrystalBlockEntity` |
| `client/atelier/BlocAnimeRenderer` | Le renderer commun (`GeoBlockRenderer`), tourné selon `facing`, glowmask ; `EterniaCrystalGeoRenderer` y ajoute la barre de vie |

Sans modèle animé déployé, un bloc du jeu garde son modèle fixe (`AnimationsBloc.dessineParGeckoLib`) et n'a pas de
renderer GeckoLib.

**Les déclencheurs** :

| Bloc du jeu | Modèle | Rôle | Quand |
|---|---|---|---|
| Forge | `dd_forge_v2` | `open` puis `opened` | Le premier joueur ouvre son écran (`ForgeBlock#useWithoutItem` → `ForgeViewers.open`) |
| | | `close` | Le dernier le ferme : `ForgeScreen#removed` envoie `ForgeActionPayload.CLOSE` ; aussi à la déconnexion ou au changement de dimension |
| Mannequin | `dd_dummy` | `hurt` | Son entité encaisse un coup (`TrainingDummyEntity#hurtServer` → `TrainingDummyBlockEntity#onHit`) |
| | | `hurt_heavy` | Un coup d'au moins 8 dégâts (`HEAVY_HIT_DAMAGE`) |
| Cristal de la taverne | `dd_cristal_v2` | `idle` | Toujours (il n'est jamais détruit) |
| Cristal d'Eternia | `dd_cristal_v2` | `death` | À 0 PV : explosion au marqueur `impact`, défaite à la fin de l'animation (voir [02-gameplay.md](02-gameplay.md)) |

**Pour tester** : `/dd_bloc_anim <pos> <role>` (niveau 2) joue un rôle sur n'importe quel bloc animé, décors compris
(`death` ne fait que l'animation). Gametests `animated_blocks`, `forge_open_close`, `training_dummy_hurt`,
`eternia_crystal_damage`.

**Pathfinding** (écart avec le `BlocModele` de l'Atelier, 2026-11-28) : un bloc modèle qui a une forme est un obstacle
pour les monstres (`isPathfindable` faux sur terre). Par défaut, le pathfinding vanilla traverse tout ce qui n'est pas un
cube plein : il menait les monstres droit dans la margelle du puits, sans sauter, et à travers les passerelles, d'où ils
tombaient dans l'eau. Vu par les gametests `map_paths_*` : 4 monstres sur 10 bloqués dans `puits_a`, 8 sur 11 dans
`puits_b`, tous arrivés après la correction. À signaler à l'Atelier, dont les monstres ont le même souci dans ses mondes.

## Le lien avec les vagues

Un monstre de l'Atelier devient un ennemi de vague par un fichier `enemy/<id>.json` du système d'ennemis du mod
([data-driven/ennemis.md](data-driven/ennemis.md)), qui pointe vers son type d'entité :

```json
{
  "entity_type": "dungeon_defenders:orc",
  "icon": "dungeon_defenders:orc_spawn_egg",
  "xp_value": 20,
  "order": 10,
  "behavior": { "type": "dungeon_defenders:melee_priority", "damage_per_hit": 4 }
}
```

- `entity_type` : `dungeon_defenders:<id>`. `icon` : un objet, l'œuf du monstre est le choix naturel.
- `xp_value` (XP et score), `order` (rang dans l'éditeur de spawner).
- `behavior` : `dungeon_defenders:melee_priority` (tours puis cristal, au corps à corps ; `damage_per_hit` optionnel, les
  dégâts **sur les tours et le cristal**) ou `dungeon_defenders:ranged_crystal` (tir sur le cristal ; `damage_per_shot`,
  `ticks_between_shots`, `shoot_range`).
- Optionnels, par-dessus la fiche : `max_health`, `movement_speed`, `scale`.
- Nom dans l'éditeur de spawner : clé `dungeon_defenders.enemy.<id>` des fichiers de langue (sinon l'identifiant brut).

Sans ce fichier, le monstre reçoit quand même l'IA de mêlée par défaut s'il apparaît (œuf, `/summon`), mais ne peut pas
être choisi dans un spawner. Les deux sources de dégâts sont distinctes : `stats.degats` de la fiche sur un joueur,
`damage_per_hit` (ou la config) sur les tours et le cristal.

## Ce que Dungeon Defenders attend de l'Atelier

Le code est prêt à lire ce qui arrive ; voici ce qui doit arriver avec le déploiement, en plus de la copie habituelle
(fiche, modèle, animations, textures, glowmasks, sons et entrées de `sounds.json`).

1. **Branche de déploiement.** Le code qui lit les fiches est sur `feature/atelier` (au-dessus de `integration/tout`,
   PR #67, qui contient `feature/data-driven`), pas encore dans `main`. **À terme : `main`**, une fois ces deux PR
   fusionnées. D'ici là, `atelier/modeles` convient, mais créée **depuis `feature/atelier`** (`"depuis":
   "feature/atelier"` dans `deploiement.json`) plutôt que depuis `main`, qui n'a ni le système d'ennemis ni ce code.
2. **Un `format: "dungeon_defenders"`** qui écrit `data/dungeon_defenders/dungeon_defenders/enemy/<id>.json` depuis une
   carte « Réglages Dungeon Defenders » (`cibles.dungeon_defenders`) :
   - toujours : `entity_type` = `dungeon_defenders:<id>`, `icon` = `dungeon_defenders:<id>_spawn_egg` ;
   - réglables : `xp_value` (défaut conseillé 10), `order`, `behavior` (`type` `dungeon_defenders:melee_priority` avec
     `damage_per_hit` optionnel, ou `dungeon_defenders:ranged_crystal` avec `damage_per_shot`, `ticks_between_shots`,
     `shoot_range`), et en option `max_health`, `movement_speed`, `scale` ;
   - le nom de l'ennemi : clé `dungeon_defenders.enemy.<id>` des fichiers de langue.
   Rien ne reste à fusionner de ce côté : l'Atelier écrit tout le fichier de ses monstres. Les ennemis propres au mod
   (`zombie`, `skeleton`, `brute`, `runner`, `marksman`) restent écrits à la main et ne sont jamais touchés.
   Sans section `cibles.dungeon_defenders`, pas de fichier : le monstre existe (œuf, `/summon`) mais n'est pas dans
   les spawners.
3. **L'œuf** `dungeon_defenders:<id>_spawn_egg` sert d'icône (spawners, HUD des vagues). Le code l'enregistre ; son
   apparence doit arriver comme dans l'Atelier : `assets/dungeon_defenders/items/<id>_spawn_egg.json` (le modèle
   partagé teinté de ses deux couleurs), le modèle `models/item/oeuf.json` et ses textures `textures/item/oeuf.png`,
   `oeuf_taches.png`. Sans eux, l'œuf s'affiche en damier violet et noir.
4. **Les noms**, dans `lang/fr_fr.json` et `lang/en_us.json` du mod (seulement les lignes de l'Atelier, comme pour
   DQM) : `entity.dungeon_defenders.<id>`, `item.dungeon_defenders.<id>_spawn_egg`, `dungeon_defenders.enemy.<id>`,
   `item.dungeon_defenders.<objet>`, `block.dungeon_defenders.<bloc>`. Sans nom de monstre, son `nom` de fiche sert de
   repli.
5. **Les fichiers natifs des objets et des blocs**, comme le build de l'Atelier les génère pour lui-même : états de bloc
   (`blockstates/<id>.json`), modèles (`models/block/<id>.json`, `models/item/<id>.json`), définitions d'objet
   (`items/<id>.json`), butin du bloc (`data/dungeon_defenders/loot_table/blocks/<id>.json` : il se ramasse lui-même),
   tags d'outil (`data/minecraft/tags/block/mineable/<outil>.json`, `needs_<niveau>_tool.json` : à **compléter**, jamais
   à écraser), et pour un bloc `modele` sa forme en `data/dungeon_defenders/atelier_formes_bloc/<id>.json`.
6. **Des ids libres** : un id déjà pris par le mod est refusé au démarrage (entités `mana_crystal`, `training_dummy`,
   `weapon_projectile` ; tous les objets et blocs du mod, dont `forge`, `eternia_crystal`, les tours…).

## Les capacités, les projectiles et les effets (2026-11-28)

- **Effets** (`atelier_effets/<id>.json`, `atelier/Effet`) : des salves de particules vanilla et un son, repris tels quels
  de l'Atelier.
- **Projectiles** (`atelier_projectiles/<id>.json`, `atelier/FicheProjectile`, `atelier/AtelierProjectile`) : un type
  d'entité chacun, `dungeon_defenders:projectile_<id>`, qui vole comme une boule de neige avec sa traînée et joue son
  effet d'impact. Dessiné par `client/atelier/ProjectileRenderer` s'il a un modèle. Dans Dungeon Defenders, il n'a **pas
  de dégâts** : le cristal et les tours sont des blocs, c'est le jeu qui fait les dégâts (comme la flèche des tourelles).
- **Capacités** (`capacites` de la fiche, `atelier/Capacites`) : seules deux sont jouées, celles qui changent la façon
  de frapper.
  - `tir` (l'archer, le mage) : son tir sur le cristal (`RangedAttackEterniaCrystalGoal`) joue ce rôle (`shoot`, `cast`)
    et lance son projectile à l'impact, à la place de la flèche vanilla. Les dégâts, la cadence et la portée restent
    ceux du JSON d'ennemi. Le projectile part du locator `depart` (la pointe de la flèche, le bout du bâton), posé à
    l'instant d'impact du rôle et le monstre tourné vers sa cible (`atelier/Pose`, voir plus bas) ; sans locator, de
    devant ses yeux.
  - `explosion` (le kobold) : son coup joue `explode` ; à l'impact, sa cible prend le coup de son JSON d'ennemi, puis
    chaque tour, le cristal et chaque joueur dans le rayon `puissance` prennent ses `stats.degats`. Jamais les autres
    monstres ni les blocs. Puis il meurt, et compte comme un monstre tué de la vague.
  - Les autres types (`coup`, `soin`, `invocation`…) sont sans effet.

## Les blocs sur plusieurs blocs (2026-11-28)

Un bloc `modele` dont la forme (`atelier_formes_bloc/<id>.json`) a un `par_bloc` occupe plusieurs blocs : la cheminée de
la taverne, `taverne_cheminee`, 3 × 2. `atelier/BlocMultiple` et `atelier/Partie` sont repris tels quels de l'Atelier :
- un état `partie` (0 = l'ancrage, en bas au milieu, qui porte le modèle ; puis par dy, dz, dx) en plus de `facing` ;
- chaque partie a ses boîtes, tournées avec `facing` (décalage (dx, dz) → (−dz, dx) par quart de tour depuis le nord) ;
- posé seulement là où toutes les parties tiennent, face au joueur ; retirer une partie retire tout ; seul l'ancrage
  donne l'objet.
En plus de l'Atelier : un obstacle pour le pathfinding, comme `BlocModele`.

**Les sons et les œufs** (même déploiement, `516ab65`) : 261 sons (monstres et tours), enregistrés sans code par
`AtelierSounds` depuis le `sounds.json` ; les tours jouent les keyframes de son de leurs animations. Les 9 œufs ont
leur apparence, et les JSON d'ennemi les prennent comme icône.

## Les tours animées (2026-11-28)

Les 24 tours ont leur modèle GeckoLib, déployé par l'Atelier (format : `docs/TOURS.md` de l'Atelier) : une fiche
`atelier_tours/<id>.json` par tour du jeu (`atelier/FicheTour`, lue et vérifiée par `AtelierLoader#verifierTour` : l'id
est celui d'une tour, les fichiers existent, chaque rôle vise une animation, le projectile ou l'effet existe). Sans
fiche, une tour garde son modèle de bloc provisoire.

- **Le rendu** : le bloc devient invisible (`block/TowerRender`) et `client/atelier/TowerGeoRenderer` dessine le
  modèle, tourné selon `facing`, avec son glowmask et la barre de vie de `TowerHealthBarRenderer`.
- **L'os de visée** (`visee.os`, `tete`) : le serveur synchronise l'entité visée (`AbstractTowerBlockEntity#aimTarget`,
  dans le paquet du block entity) ; le client tourne l'os vers elle (lacet autour du pivot, tangage borné par
  `visee.tangage`), avec un léger amorti. Le mortier (`tangage` `[-45, 0]`, 0 = vertical) penche vers l'avant avec la
  distance, jusqu'à 45° à 16 blocs.
- **Les rôles** (tous dans `AbstractTowerBlockEntity`, contrôleur `tour`) :

| Rôle | Quand |
|---|---|
| `idle` | En boucle |
| `build` | À la pose : le tick de la pose (`BuiltAt`) est synchronisé, le client joue `build` tant qu'elle est récente. Une tour sauvegardée avant ce changement ne le joue pas |
| `attack` | Quand elle frappe (`animateAttack`) : tir d'une tourelle, impulsion d'une tour d'effet qui touche quelqu'un, contact d'un mur. Jamais recommencé avant sa fin : la boucle de Slice N Dice |
| `hurt` | Un coup encaissé |
| `upgrade` | Une amélioration |
| `repair` | La barricade de fer qui se répare |
| `destroy` | À 0 PV : la tour le joue (`DyingSince`, synchronisé), ne tire plus, ne prend plus de coups ; son effet tombe à l'impact (l'explosion de la Cuve), puis le bloc disparaît un tick avant la fin (`TowerDestructions`) |

- **Le projectile** : à la place de la flèche provisoire, la tour lance le projectile de sa fiche depuis son locator
  `bouche` (voir « Les locators » plus bas ; sans locator, de devant elle à 1 bloc de haut), sans dégâts : les dégâts restent ceux de la tour,
  tout de suite. La boule de bowling reste la vraie boule (`BowlingBallEntity`) : seul le geste se joue.
- **L'effet** : la Flèche de cristal trace un trait d'étincelles de sa bouche à sa première cible et y joue
  `eclair_impact` ; le Pulvérisateur d'acide joue `jet_acide` à sa bouche.
- **Le Condenseur de mana** joue `attack` quand un monstre meurt dans son rayon et qu'il lâche le cristal en plus
  (`ManaCondenserBlockEntity#condenseAt`, appelé par `ModEvents` ; seul le condenseur retenu, le meilleur, le joue).
  `bonusManaAt` reste une simple question, sans geste.
- **Les projectiles lumineux** : un projectile dont la texture a son `<texture>_glowmask.png` (l'obus de mortier, la
  fiole) a le calque lumineux de GeckoLib (`ProjectileRenderer`).

## Les locators (2026-11-29)

Le serveur ne pose pas les modèles (GeckoLib ne le fait qu'au rendu, côté client) : `atelier/Pose`, repris de
`fiche/Pose.java` de l'Atelier, rejoue la pose depuis les fichiers (`.geo.json` et `.animation.json`, lus au démarrage
par `AtelierLoader` pour chaque monstre et chaque tour). Os tournés autour de leur pivot (ordre ZYX), keyframes
interpolées linéairement, Molang compté comme 0.
- **Monstre** : `AtelierMonster#departTir`, le locator `depart` du tir à l'instant d'impact de son rôle, mis à l'échelle
  (`echelle` × `scale` du JSON d'ennemi) et tourné comme le corps (`Pose#toWorld`).
- **Tour** : `AbstractTowerBlockEntity#muzzle(target)`, le locator `bouche` à l'impact de `attack`, l'os de visée tourné
  en plus vers la cible avec les mêmes angles que le rendu (`atelier/ViseeTour`, partagé avec `TowerGeoRenderer`), puis
  le modèle tourné selon `facing` (`Pose#toWorldBlock`).
- Un `depart` ou une `bouche` qui n'est pas un locator du modèle : avertissement au démarrage, le tir part de l'ancien
  point (devant les yeux, devant la tour).

## Ambreval : les comportements des nouveaux monstres (2026-12-08)

Trois `behavior` de plus pour les JSON d'ennemi (`enemy/<id>.json`), dans `init/EnemyBehavior` et `ambreval/`. Chacun
garde la mêlée habituelle (`damage_per_hit` optionnel) et ajoute sa mécanique. Tous les autres champs sont optionnels,
avec les valeurs par défaut indiquées.

| `type` | Monstre | Champs |
|---|---|---|
| `dungeon_defenders:hatching` | Chrysalide d'ambre | `into` (obligatoire, id d'ennemi, ex. `dungeon_defenders:phalene`), `hatch_ticks` 400, `count` 3 |
| `dungeon_defenders:tower_freezer` | Résinier figé | `seek_range` 6, `freeze_ticks` 160, `cooldown_ticks` 200, `puddle_radius` 2.5, `puddle_ticks` 160 |
| `dungeon_defenders:amber_boss` | Scarabée-Reliquaire | `calls` (obligatoire, id d'ennemi appelé), `call_count` 2, `call_interval_ticks` 300, `spit_interval_ticks` 160, `slow_ticks` 200, `leap_interval_ticks` 120 |

- **Éclosion** : à `hatch_ticks` de vie, elle s'arrête, joue `eclosion`, et une seconde plus tard laisse `count`
  ennemis `into` ; la vague les attend (elle disparaît sans compter comme tuée).
- **Résinier** : une tour non figée à `seek_range` blocs le détourne ; il la touche (rôle `attack`, dégâts à l'impact)
  et la fige : elle n'agit plus et porte la coque d'ambre (bloc `coque_ambre`, modèle de Modèles). À sa mort, une
  flaque ralentit les monstres, jamais les joueurs.
- **Boss** : barre de boss pour tous les joueurs. Phase 1 : `crachat` sur la tour la plus proche à 12 blocs (les tours
  à 3 blocs de l'impact tirent deux fois moins vite pendant `slow_ticks`) et `invocation` des ennemis `calls`. Sous la
  moitié de ses PV : `transition` (2 s invulnérable), puis `saut` toutes les `leap_interval_ticks`, jusqu'à 8 blocs en
  avant sur son propre chemin, jamais par-dessus un mur.
- Les monstres nés en combat (éclosion, appel) s'ajoutent au total de la vague (`WAVE_EXTRA_ENEMIES`).

Les tours de la Résinière (fiches `atelier_tours/<id>.json`, livrées le 2026-12-08 ; tout rôle ponctuel d'une fiche de tour est désormais jouable) : `bleeding_gutter`, `firefly_lantern`, `trunk_hive`,
`resin_press`, `root_trap`, `cutting` (rôle en plus : `repousse`, joué quand elle sauve une tour). Son arme :
`resiniere_gouge` ; la carapace de la Mue : `molt_shell` (bloc). Les deux ont leur modèle de Modèles (2026-12-08), sources dans `art/models/armes_heros/` et `art/models/molt_shell/`.

**Textes d'introduction** : une ligne `dungeon_defenders.map_intro.<namespace>.<map>` par map dans `lang/fr_fr.json` et
`lang/en_us.json` (ex. `dungeon_defenders.map_intro.dungeon_defenders_ambreval.ambreval_01`). À l'arrivée sur la map,
chaque joueur voit son nom puis ce texte dans le chat. Sans la ligne, rien.

Le liquide d'Ambreval est le bloc `dungeon_defenders:amber_flow` (textures `liquide/ambre_coulant_*`), sans danger comme
les potions ; dans une structure, poser ce bloc directement.

## Ignoré (pour l'instant)

Présent dans une fiche, sans erreur (un avertissement au démarrage) : l'ancien `tir`, `apparition` (les ennemis
viennent des vagues), `butin` (les vagues ont leur propre économie : mana, butin de héros), `fuite`/`commerce` (la monnaie
vivante), `oeuf`, `cibles`, `destinations`.


**Les blocs de la taverne** (2026-11-27) : 39 fiches `taverne_*` (murs, sols, charpente, fenêtres, mobilier, décor,
éclairage, menuiseries), premier lot de blocs destiné à Dungeon Defenders. Leur format (`orientation`, `type`) est celui
du prompt v2 de l'Atelier, qui a repris la proposition [DEMANDE_ATELIER_BLOCS.md](DEMANDE_ATELIER_BLOCS.md) en la
simplifiant. Les 39 fiches réelles ont été chargées ici à l'essai (copiées puis retirées, jamais commitées) : toutes
acceptées, `atelier_items_and_blocks` passe. Déployés le 2026-11-27 (commit `fd116ae`, « 96 bloc(s) depuis
l'atelier », taverne + puits), sur `atelier/modeles` puis fusionnés en avance rapide dans `feature/atelier`.

**Les blocs de la première map** (« puits », 2026-11-27) : 8 demandes `dungeon_defenders-puits_*` déposées chez le
concepteur (`~/homelab/modeles/a-faire/`), 57 blocs livrés dans `modeles/blocs/puits_*/` de l'Atelier : sols, murs,
arches, piliers, grand portail des monstres, le puits (margelle, treuil, seau, eau), l'estrade du cristal, menuiseries de
donjon, échafaudages et passerelles, éclairage, araignées, ossements et décor. Tout rentre dans le format v2 (cubes,
`modele`, `orientation`, `type`) : rien à coder ici. Pas demandés, faute de sorte de bloc : une **échelle** (il faudrait un
`type: echelle`, `LadderBlock`) et une toile qui ralentit (`type: toile`, `WebBlock`) : les toiles demandées sont du
décor.

**Les blocs de la deuxième map** (« fonderie », les forges du château, 2026-11-28) : 8 demandes
`dungeon_defenders-fonderie_*` déposées chez le concepteur (`~/homelab/modeles/a-faire/`), 68 blocs prévus dans
`modeles/blocs/fonderie_*/` de l'Atelier. Elles reprennent les leçons des séries précédentes : variantes d'aspect
(`_2`, `_3`) dès la première livraison pour les murs et les sols, UV en tuiles pleines pour l'escalier et la dalle
(`uvlock`), aucune boîte de forme plate. Le métal fondu, les flammes et les braises sont sur trois textures animées
partagées (`fonderie_fusion`, `fonderie_flamme`, `fonderie_braises`, `.mcmeta`) avec `light_emission`, comme
`taverne_flamme`. Le bain et les chenaux de métal fondu sont du **décor** : ils ne brûlent pas (il faudrait une sorte de
bloc qui inflige des dégâts, qui n'existe pas dans le format).

**La taverne** (2026-11-27) : construite en jeu par l'Atelier à partir de
[DEMANDE_ATELIER_TAVERNE.md](DEMANDE_ATELIER_TAVERNE.md), avec les seuls blocs `taverne_*`, puis déployée (commit
`1d8f795`, « map: taverne depuis l'atelier @9f1731a ») et fusionnée dans `feature/atelier`. 35 × 28 × 30, plan original :
salle commune, estrade du cristal au nord, cheminée à l'ouest, forge au nord-ouest, aire d'entraînement 8 × 8 au
sud-ouest, comptoir sous une mezzanine à l'est. Un cristal, un point d'arrivée, une forge, un mannequin, aucun bloc
`atelier:` ni vanilla (vérifié en lisant le `.nbt`). Elle remplace le premier jet de Corentin (2026-09-11, dans
l'historique git). Comme tout fichier déployé, `tavern.nbt` ne se retouche plus ici : la taverne se modifie dans
l'Atelier (`maps/taverne/` : `construire.py` écrit le plan, avec la fiche et neuf captures), puis se redéploie.

**Taverne mise à jour et blocs du jeu** (2026-11-27) : 101 blocs (commit `2a2e2dd` : flammes animées en
`.mcmeta`, `taverne_chaine`, colombages refaits, `taverne_mur_colombage_inverse`, escalier et dalle corrigés) et la
nouvelle taverne (`3deee55`). Trois blocs de décor sont les modèles des blocs du jeu : `dd_cristal_v2`, `dd_forge_v2`,
`dd_dummy`. `tavern_crystal`, `forge` et `training_dummy` pointent vers ces modèles (états de bloc et objets), prennent
leur forme dans `atelier_formes_bloc/` (`block/FormeAtelier`), et la forge et le mannequin ont maintenant `facing`
(sud par défaut). Dans la taverne déployée, l'Atelier les avait posés tournés (forge au sud, mannequin à l'est) mais le
remplacement a perdu l'orientation, puisque nos blocs n'en avaient pas : **à redéployer en gardant `facing`**. Les blocs
de décor restent enregistrés aussi, sous leur propre id.

**Les deux maps du puits et les blocs animés** (2026-11-28) : `puits_a` « La Salle du Puits » (commit `919e264`) et
`puits_b` « La Citerne engloutie » (`3ae3e1e`), construites par l'Atelier d'après
[DEMANDE_ATELIER_PUITS.md](DEMANDE_ATELIER_PUITS.md), puis les trois blocs animés (`d769cc0`), fusionnés dans
`feature/atelier`. Chaque map fait 47 × 17 × 47 : un cristal, une arrivée, deux coffres de mana, un `map_config`
(`MapOrder` 1 et 2, 5 vagues), et **trois entrées** de trois spawners chacune (un par composition : vagues 1 à 5, 2 à 5,
brute en 5). Aucun bloc `atelier:` (vérifié en lisant les `.nbt`). Leurs chemins sont joués par les gametests
`map_paths_puits_a` et `map_paths_puits_b` (voir plus bas).

**Les deux maps de la fonderie, les 70 blocs `fonderie_*` et les 9 monstres** (2026-11-28, déploiement de l'Atelier
@f6af63b, dernier commit `e0fc1a9`), d'après [DEMANDE_ATELIER_FONDERIE.md](DEMANDE_ATELIER_FONDERIE.md) et
[DEMANDE_ATELIER_MONSTRES_TOURS.md](DEMANDE_ATELIER_MONSTRES_TOURS.md) :
- `fonderie_a` « Le Cœur de la Fonderie » (47 × 21 × 47) et `fonderie_b` « La Halle de Coulée » (47 × 19 × 31), neuf
  spawners chacune ; gametests `map_paths_fonderie_a` et `map_paths_fonderie_b` : tout arrive au cristal, en 9 à 35 s.
- Les quatre maps ont été redéployées avec le cristal **posé sur l'estrade** (avant, il remplaçait la dalle du
  milieu : un bloc trop bas, d'après Corentin). Les chemins passent toujours.
- Les 9 monstres (`gobelin`, `orc`, `ogre`, `skeleton` « Squelette colosse », `kobold`, `dark_elf_warrior`,
  `dark_elf_archer`, `dark_elf_mage`, `wyvern`) sont chargés et ont leur œuf dans l'onglet « Monstres ». Depuis le même jour, ce sont **les ennemis des vagues** (correspondance confirmée par Corentin, voir
  [data-driven/ennemis.md](data-driven/ennemis.md#les-monstres-de-latelier-2026-11-28)), avec leurs capacités.

**Les maps « à voies »** (2026-11-29, `7388b86`, `5fc2ff7`, `4c1920a`) : `puits_a2`, `puits_b2` et `fonderie_a2`,
variantes des maps 1, 2 et 3, **en plus** des originales (Corentin choisira après essai). Les monstres marchent dans
des voies de 3 de large (tranchées 2 blocs sous les terrasses, chaussées à garde-corps, rampes), les tours se posent
sur les terrasses, et les joueurs y montent par de petits escaliers fermés d'un portillon (les monstres n'ouvrent pas
les portes). Rien à déclarer : toute structure `map/` est une map jouable. Chacune se range juste après son original (même
ordre, l'identifiant départage), sous son propre nom depuis `0fcc07d`/`a736753`/`aa94eb0` : « … (voies) »,
« … (chaussées) ». Les spawners y sont depuis au milieu des voies, loin des murs. Gametests `map_paths_puits_a2`, `_puits_b2`, `_fonderie_a2`.
- Premier essai : les zombies (1,2 de large) et les brutes (1,5) apparus contre le mur d'une voie y restaient coincés,
  sans chemin (case de départ bloquée). Depuis, `EnemyDefinition#clearOfWalls` décale tout monstre qui apparaît
  dans un mur vers la position libre la plus proche (au plus 1 bloc), sur toutes les maps.

## Tester

- `./gradlew runGameTestServer`, **maps** : `map_paths_<map>` pose la map comme structure de son test et fait partir de
  chaque spawner un monstre de chaque sorte qu'il fait venir, avec sa vraie IA ; chacun doit arriver au cristal (au
  contact, ou à portée de tir pour un tireur) en une minute de jeu. En cas d'échec, le message donne pour chaque monstre
  resté en route sa position et le chemin que son pathfinding trouve. Un monstre arrivé est retiré aussitôt (depuis le
  2026-11-30), pour ne pas encombrer l'estrade : sinon le dernier monstre large restait à 3-4 blocs, d'où des échecs
  intermittents sans défaut de map. Une map par environnement : les monstres visent le
  cristal du monde, deux maps côte à côte se le disputeraient. Pour une nouvelle map de l'Atelier, ajouter son id à la
  liste de `onRegisterGameTests`.

- `./gradlew runGameTestServer` : le test `atelier_monsters` fait apparaître **chaque** monstre chargé et vérifie sa
  fiche (PV, dégâts), l'IA de vague, l'apparition par son `enemy/<id>.json`, et que son coup ne tombe qu'à l'impact ;
  `atelier_items_and_blocks` vérifie chaque objet (pile, rareté, nourriture) et chaque bloc (dureté, lumière, outil,
  forme d'un bloc `modele`). Sans rien de déployé, ils n'ont rien à vérifier. Ils tournent dans leur propre
  environnement (`dungeon_defenders:atelier`), donc dans un lot à part : les tests des tours et des armes visent le
  monstre le plus proche, et un monstre d'un test voisin du même lot pourrait les fausser.
- En jeu : l'œuf dans l'onglet « Monstres », les objets dans « Dungeon Defenders », les blocs dans leur onglet de série, ou `/summon dungeon_defenders:<id>` ; voir
  [06-a-tester.md](06-a-tester.md#monstres-de-latelier).

**La suite de la campagne** (2026-11-30) : dix séries de blocs (`mage`, `alchimie`, `communs`, `armurerie`, `cour`,
`trone`, `jardins`, `remparts`, `fleches`, `sommet`) demandées à Modèles, puis deux maps par série à l'Atelier, d'après
[DEMANDE_CAMPAGNE_DD1.md](DEMANDE_CAMPAGNE_DD1.md). Leurs onglets « Blocs : … » sont déjà déclarés dans
`AtelierObjets.SERIES` (icône et ordre) et dans les fichiers de langue ; un onglet n'apparaît qu'une fois sa série
déployée.

## Cartes vues de dessus et minimaps (2026-12-11)

L'Atelier génère pour chaque map (`python3 maps/outils/carte.py <id>`, dans son dépôt) trois fichiers, déployés sous
`assets/<namespace>/textures/gui/` :

- `maps/<id>.png` : carte 256 × 256, terrain plus routes des monstres (jaune), apparitions (rouge), coffres (blanc),
  arrivée (vert), cristal (cyan). C'est l'aperçu de l'écran de choix (`MapDefinition.previewTexture`). Carrée, elle est
  posée au centre du cadre 16:9 sur un fond sombre (`MapSelectionScreen`) ; une capture faite en jeu (`/dd_save_map`)
  garde son plein cadre.
- `minimaps/<id>.png` : la même image, terrain seul. Utilisée par la minimap en jeu (`client/MapMiniatures`, `client/gui/MiniMapOverlay`, coin haut gauche, option `showMinimap`) et par le plan plein écran (touche maintenue), qui y place un point par joueur grâce au `.json`.
- `maps/<id>.json` : le repère pour y placer un joueur. Les coordonnées sont celles de la structure depuis son coin
  minimum ; nord en haut, est à droite ; 1 bloc = `echelle` pixels (256 / plus grand côté) ; le bloc (x, z) commence au
  pixel `decalage[0] + x × echelle`, `decalage[1] + z × echelle`. Pour un joueur : x = joueur.x − origine de pose.
  Contient aussi `reperes` (apparitions, cristal, arrivée, coffres) et `routes` (un point sur trois).

Limites : les routes sont recalculées depuis le `.nbt` (plus court chemin), pas le tracé exact du jeu ; couleurs
moyennes des textures, sans teinte de biome.

## Sons des fiches (2026-12-15)

Un rôle de la section `sons` d'une fiche joue l'événement `dungeon_defenders:entity.<id>.<nom>` (enregistré tout seul depuis `sounds.json`, `AtelierSounds`). Monstre : `ambient`, `hurt`, `death` automatiques ; tout autre rôle joue son son en même temps que son animation (`AtelierMonster#playAnimation`). Tour : le son du rôle joue avec `playRole` (attack, hurt, upgrade, repousse…), `build` à la pose (`ModNetworking`) et `destroy` à la chute (`AbstractTowerBlockEntity#playSon`). Aujourd'hui ce sont des renvois vers des sons vanilla ; il suffira de déposer un `.ogg` du même nom.
