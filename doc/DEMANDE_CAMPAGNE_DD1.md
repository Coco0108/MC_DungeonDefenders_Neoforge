# Demande : les dix maps restantes de la campagne (blocs, puis maps)

> **Ouverte** (2026-11-30). Demande de Corentin : une série de blocs et décorations **par map** de la campagne de base
> de Dungeon Defenders 1, un onglet créatif par série, puis **deux maps par série** construites par l'Atelier.
> Les deux premières maps de la campagne existent déjà : le puits (`puits_*`) et la fonderie (`fonderie_*`).

## La règle de toujours : l'esprit, pas la copie

Comme pour la taverne, le puits et la fonderie : chaque série reprend l'**ambiance générale** d'une map de la campagne
(un laboratoire d'alchimiste, des jardins de nuit, des remparts…) et l'**idée de jeu** (nombre d'entrées, niveaux,
nœud à défendre). On ne reproduit **ni le plan, ni les proportions, ni les compositions reconnaissables, ni les noms,
ni les emblèmes, ni les textures** du jeu d'origine. Les noms des maps sont choisis par l'Atelier, en français, et
originaux. Les blocs sont des dessins originaux, dans le style déjà livré (fantasy « cartoon » peinte à la main).

## La campagne

Ordre de la campagne de base de Dungeon Defenders 1 (12 maps, d'après [dungeondefenders.wiki.gg](https://dungeondefenders.wiki.gg/wiki/Maps)).
> **2026-12-01 : on repart de zéro pour les maps.** Le joueur a retenu `mage_essai_4` (le meilleur : chemins
> incrustés dans les murs et le décor, plan structuré) et `mage_essai_5` (en deuxième, un peu trop simple). Les 30
> maps précédentes (puits, fonderie, les 20 de la campagne, essais 1 à 3) sont **supprimées** ; les blocs et les
> onglets restent. L'Atelier refait d'abord les rangs 1 à 4 (puits, fonderie, mage, alchimie) en `_a`/`_b` dans
> l'esprit des essais 4 et 5 : aucune clôture ni portillon, hauteurs architecturales, raccourci bas pour les petits,
> une identité de monstres par porte, cristal sur bloc plein hors du centre, une vidéo 720p par map. La colonne
> « Maps » ci-dessous décrit l'ancienne production.

`MapOrder` : version A = 2k − 1, version B = 2k (k = rang dans la campagne) ; les variantes « à voies » éventuelles
prennent le même ordre que leur original.

| k | Inspiration (DD1) | Série (préfixe des blocs) | Onglet créatif | Icône de l'onglet | Spec Modèles | Maps |
|---|---|---|---|---|---|---|
| 1 | The Deeper Well | `puits` | Blocs : Puits | `puits_margelle` | faite | `puits_a`, `puits_b` (+ `_a2`, `_b2`) |
| 2 | Foundries and Forges | `fonderie` | Blocs : Fonderie | `fonderie_enclume` | faite | `fonderie_a`, `fonderie_b` (+ `_a2`) |
| 3 | Magus Quarters | `mage` | Blocs : Mage | `mage_pupitre` | `dungeon_defenders-campagne_03_mage.md` | `mage_a`, `mage_b` |
| 4 | Alchemical Laboratory | `alchimie` | Blocs : Alchimie | `alchimie_alambic` | `…_04_alchimie.md` | `alchimie_a`, `alchimie_b` |
| 5 | Servants Quarters | `communs` | Blocs : Communs | `communs_marmite` | `…_05_communs.md` | `communs_a`, `communs_b` |
| 6 | Castle Armory | `armurerie` | Blocs : Armurerie | `armurerie_support_armure` | `…_06_armurerie.md` | `armurerie_a`, `armurerie_b` |
| 7 | Hall of Court | `cour` | Blocs : Cour | `cour_candelabre` | `…_07_cour.md` | `cour_a`, `cour_b` |
| 8 | The Throne Room | `trone` | Blocs : Trône | `trone_trone` | `…_08_trone.md` | `trone_a`, `trone_b` |
| 9 | Royal Gardens | `jardins` | Blocs : Jardins | `jardins_topiaire_boule` | `…_09_jardins.md` | `jardins_a`, `jardins_b` |
| 10 | The Ramparts | `remparts` | Blocs : Remparts | `remparts_creneau` | `…_10_remparts.md` | `remparts_a`, `remparts_b` |
| 11 | Endless Spires | `fleches` | Blocs : Flèches | `fleches_girouette` | `…_11_fleches.md` | `fleches_a`, `fleches_b` |
| 12 | The Summit | `sommet` | Blocs : Sommet | `sommet_baliste` | `…_12_sommet.md` | `sommet_a`, `sommet_b` |

Les onglets créatifs sont **automatiques** : `AtelierObjets` range chaque bloc d'après le début de son id (jusqu'au
premier `_`). Les dix séries y sont déjà déclarées, dans l'ordre de la campagne, avec leur icône. Il faut donc que
**chaque bloc d'une série commence par son préfixe** (`mage_…`), et que le bloc d'icône existe sous ce nom exact.

## Le circuit

1. **Modèles** (`~/homelab/modeles`) reçoit les dix specs `a-faire/dungeon_defenders-campagne_<k>_<série>.md`. Elles
   sont **indépendantes** : il peut les mener en parallèle, dans l'ordre qu'il veut.
2. Dès qu'une série est livrée, **Modèles prévient l'Atelier** (session `MC_Atelier_Neoforge`) : « série `<série>`
   livrée, voir la section `<série>` de `/home/corentin/MC_DungeonDefenders_Neoforge/doc/DEMANDE_CAMPAGNE_DD1.md` ».
   L'Atelier n'attend pas les autres séries.
3. **L'Atelier** déploie les blocs vers Dungeon Defenders (branche `atelier/modeles`), construit **deux maps** (A et B)
   avec, les contrôle en jeu, et les déploie. S'il voit des textures qui se répètent en grille sur un grand mur ou un
   grand sol, ou un bloc qui manque, **il le demande directement à Modèles** (spec `dungeon_defenders-<série>_…`),
   comme pour `fonderie_textures_repetition`.
4. **L'Atelier prévient Dungeon Defenders** à chaque série déployée. Dungeon Defenders fusionne, ajoute les gametests
   `map_paths_<id>`, vérifie, et note tout dans [06-a-tester.md](06-a-tester.md). Corentin teste à la fin.

En cas de quota épuisé : chacun reprend là où il en était dès que possible ; les specs et ce fichier font foi.

## Règles communes des blocs (pour Modèles)

**Format, densité, livraison, orientation, formes** : exactement ceux des séries déjà faites, voir
`~/homelab/modeles/fait/dungeon_defenders-fonderie_architecture.md` (et les autres `fonderie_*`) :
1 texel par pixel, rendu peint à la main (3–4 valeurs par matière), atlas carré 32 ou 64, devant au nord, objet mural
collé à la face sud, cube « axe » comme une bûche, boîtes de forme strictement non plates, rien hors de 0–16 sauf
bloc multiple annoncé. Livraison dans `/home/corentin/MC_Atelier_Neoforge/modeles/blocs/<id>/` (`<id>.json`, `<id>.png`,
`<id>.forme.json`, `apercu.png`, textures animées et `.mcmeta` copiés dans le dossier du bloc). Ne rien toucher d'autre
dans l'Atelier, ne pas commiter. Signaler dans le résultat la lumière prévue de chaque bloc et les textures animées.

**Contre la répétition, dès le départ** (leçon de `murs_variantes` et `fonderie_textures_repetition`) : chaque mur,
sol et roche plein a une **base calme** et **deux variantes** `_2`, `_3` qui portent les détails forts (fissure,
tache, mousse, éclat), avec **exactement les mêmes bords** (rangées et colonnes de texels 0 et 15) que la base. Aucun
détail fort ne doit toucher les bords à la même place d'une image à l'autre. Contrôle : un pan de 16 × 10 tiré au
hasard, sans grille ni bande visible.

**Ce qui brûle, coule ou luit** (magma, eau, potions, flammes) : texture animée séparée de la série (16 × 128, 8 images,
`.png.mcmeta`), jamais sur l'atlas du bloc, avec `light_emission` si ça éclaire. **Aucun liquide ni feu vanilla**
dans les maps : le magma, l'eau, les potions sont des blocs de décor, non dangereux, qui ne coulent pas.

**Le socle commun de chaque série** (pour que chaque map puisse se construire, y compris en voies comme
`puits_a2`) — en plus du décor propre à chaque série, décrit dans sa spec :

| Famille | Blocs (`<s>` = préfixe de la série) |
|---|---|
| Sols | 4 à 6 sols, dont au moins un **sol de chemin** nettement plus clair ou d'une autre matière, pour que la voie des monstres se lise de loin |
| Murs | 4 à 6 murs et roches, dont une frise ou un soubassement |
| Architecture | `<s>_arche_cote`, `<s>_arche_cle`, `<s>_pilier_base`, `<s>_pilier`, `<s>_pilier_chapiteau`, `<s>_console` (mêmes formes que la fonderie, matières de la série) |
| Portail des monstres (3 × 4) | `<s>_portail_montant`, `<s>_portail_linteau`, `<s>_herse` (ou son équivalent, toujours levé ou ouvert), `<s>_herse_chaine` |
| Estrade du cristal | `<s>_estrade`, `<s>_estrade_bord`, `<s>_estrade_angle` ; la rune `#7FE0F0` est la couleur magique de toutes les maps, réservée à l'estrade |
| Menuiserie | `<s>_porte`, `<s>_portillon`, `<s>_trappe`, `<s>_escalier`, `<s>_garde_corps` (les fiches vanilla du chêne, comme pour la fonderie) |
| Charpente et passages | `<s>_poteau`, `<s>_poutre`, `<s>_passerelle`, `<s>_passerelle_rambarde` |
| Lumière | 4 à 5 sources (murale, suspendue, au sol, lustre…), assez pour une map lisible |

Le décor propre à la série : 12 à 20 blocs, voir chaque spec. Total visé : 50 à 65 blocs par série.

## Les maps (pour l'Atelier)

**Pour chaque série, deux maps** : A, qui reprend l'**idée de jeu** de la map d'origine (voir sa section), et B,
**libre**, une autre façon de défendre le même lieu. Les deux ne se ressemblent pas par le plan (ni tournées, ni en
miroir).

**Les chemins des monstres doivent se voir**, comme dans les derniers essais (`puits_a2`, `puits_b2`, `fonderie_a2`) :
- les monstres marchent dans des **voies d'au moins 3 de large, décor compris**, d'un sol de chemin qui tranche avec le
  reste (couleur ou matière), bordées (tranchée, garde-corps, haie, muret, bordure de dalles) ;
- les tours se posent sur des **terrasses ou bas-côtés** le long des voies, et les joueurs y montent par de petits
  escaliers fermés d'un portillon (les monstres n'ouvrent pas les portes) ;
- les spawners sont **au milieu de leur voie**, loin des murs, sous un portail ;
- les voies se rejoignent en un ou deux **nœuds** autour du cristal, avec du sol dégagé pour les tours.

**Contraintes du jeu** : celles de [DEMANDE_ATELIER_PUITS.md](DEMANDE_ATELIER_PUITS.md#contraintes-du-jeu) et de
[DEMANDE_ATELIER_FONDERIE.md](DEMANDE_ATELIER_FONDERIE.md#contraintes-du-jeu) : sous 64 × 40 × 64, map fermée (même en
extérieur : murs, haies, parapets, falaises, et un plafond ou des parapets partout où l'on pourrait tomber), marches
d'un bloc ou escaliers, pas de porte fermée sur un chemin, `no_build_zone` devant les spawners et sur escaliers et
passerelles, 25 à 45 blocs de marche de chaque spawner au cristal, lumière lisible, pas de redstone, décor = obstacle.

**Un seul cristal par map.** Dungeon Defenders ne sait défendre qu'un cristal pour l'instant. Là où la map d'origine en
avait plusieurs, rendre l'idée autrement (plusieurs ailes qui convergent, un cristal au centre de plusieurs voies) et le
**signaler** dans la fiche : Corentin décidera plus tard s'il veut des maps à plusieurs cristaux.

**Les vagues** : 5 vagues (la dernière map peut en avoir 6), difficulté qui monte avec la campagne : `ScoreMultiplier`
de 1.3 (k = 3) à 2.0 (k = 12), environ +0.08 par map. Les ennemis et leurs ids sont dans
[data-driven/ennemis.md](data-driven/ennemis.md) (`zombie`, `skeleton`, `runner`, `brute`, `marksman`, `orc`,
`skeleton_warrior`, `dark_elf_warrior`, `wyvern`). Chaque entrée a sa composition ; la wyverne (volante) seulement à
partir de la map 3, en dernières vagues ; une grosse vague de brutes par une entrée dédiée sur les maps qui l'indiquent.

**Livraison** : comme la fonderie (script du plan, `.nbt`, captures, fiche dans l'Atelier ; vers Dungeon Defenders :
blocs de la série, `structure/map/<id>.nbt`, aperçu `textures/gui/maps/<id>.png`). `MapName` original en français.

### `mage` (k = 3, d'après Magus Quarters)
Ambiance : les appartements d'un mage de cour, creusés dans la roche sous le château, au-dessus de fissures de
magma. Idée de jeu (A) : **un cristal au cœur des appartements, sous des arches de pierre** ; les monstres arrivent
par des **portes basses** et montent vers lui ; des **fosses de magma** bordées de garde-corps courts découpent l'espace ;
une petite forge arcanique au fond. Première map à wyvernes (vague 5).

### `alchimie` (k = 4, d'après Alchemical Laboratory)
Ambiance : le laboratoire d'un alchimiste, carrelé, encombré de cuves et d'alambics. Idée de jeu (A) : **quatre
voies**, dont deux couloirs fermés, qui finissent chacune par une **légère descente** vers un **espace central plus
ouvert** que dans les maps précédentes ; **quatre bobines arcaniques** (décor) autour de l'estrade. Dernière vague :
une poussée de brutes, la « vague du maître ».

### `communs` (k = 5, d'après Servants Quarters)
Ambiance : les communs du château : cuisines, buanderie, garde-manger, dortoirs. Idée de jeu (A) : petit, **couloirs
serrés à angles** (mais 3 de large au moins), où les monstres surgissent des recoins ; l'original défendait deux
cristaux : ici, **deux ailes** (cuisines et buanderie) qui se rejoignent devant le cristal.

### `armurerie` (k = 6, d'après Castle Armory)
Ambiance : l'armurerie et la salle d'armes. Idée de jeu (A) : **une grande salle ouverte** percée de **quatre fosses à
pics** (décor, en contrebas, bordées pour que personne n'y tombe) que les voies contournent ; deux groupes d'entrées
qui convergent.

### `cour` (k = 7, d'après Hall of Court)
Ambiance : la salle d'audience : colonnades de marbre, galeries, tapisseries. Idée de jeu (A) : une **nef à
colonnades** avec des **galeries en hauteur** de chaque côté (les tours y dominent les voies) ; les monstres entrent
aux deux bouts.

### `trone` (k = 8, d'après The Throne Room)
Ambiance : la salle du trône, or et pourpre, vitraux. Idée de jeu (A) : une grande salle autour du trône, une
**entrée dédiée à l'ouest** pour la vague de brutes finale (annoncée), une forge et deux coffres derrière le trône.

### `jardins` (k = 9, d'après Royal Gardens)
Ambiance : les jardins du château, la nuit : haies, fontaines, massifs, pergolas, un ruisseau. **Extérieur fermé** par
des haies hautes et des murs de jardin. Idée de jeu (A) : des **allées** (naturellement visibles) qui serpentent entre
les haies et franchissent le ruisseau sur de **petits ponts** ; l'original avait trois cristaux : ici, trois allées
principales qui finissent à une fontaine centrale où est le cristal.

### `remparts` (k = 10, d'après The Ramparts)
Ambiance : le sommet des murailles, de nuit : chemins de ronde, créneaux, tours, balistes. Idée de jeu (A) : des
**niveaux** reliés par des escaliers : une cour en contrebas, des chemins de ronde en hauteur, des tours où l'on
pose des défenses ; beaucoup de wyvernes. Parapets partout (map fermée).

### `fleches` (k = 11, d'après Endless Spires)
Ambiance : les hautes tours du château, au-dessus des nuages, reliées par des ponts de pierre. Idée de jeu (A) :
plusieurs **plates-formes de tours** reliées par des **ponts à parapets** ; les voies passent de tour en tour vers la
plate-forme du cristal. Nuages en décor autour, **aucun accès au vide**.

### `sommet` (k = 12, d'après The Summit, dernière map)
Ambiance : une citadelle antique en ruine au sommet de la montagne, ciel d'orage, neige et magma. Idée de jeu (A) :
un **mur du fond** et **quatre tours d'angle** avec des **balistes** (décor), des **fosses de magma** près des passages
bas, une **entrée dédiée** aux gros monstres ; la plus difficile, 6 vagues possibles.
