# Demande : un lieu à visiter par lot de décoration

> **Ouverte** (2026-12-03). Demande de Corentin : des maps « pour autre chose » que la défense, dans le principe de
> la taverne. « Pas de spawn, pas d'ennemis cette fois, simplement une map dans le principe de la taverne, un lieu
> avec pas mal de décorations, pas forcément une map carrée, des différences de hauteur ou étages, dehors ou
> intérieur etc. En reprenant chaque style de décoration qu'on a fait. En gros pour chaque lot de décoration je veux
> une map sympa. Fait des formes et tailles différentes. »

## Les douze lieux

Une map par série de blocs ; la taverne existe déjà et sert de référence. Les noms affichés sont au choix de
l'Atelier, en français et originaux.

| Id | Série dominante |
|---|---|
| `lieu_puits` | `puits` |
| `lieu_fonderie` | `fonderie` |
| `lieu_mage` | `mage` |
| `lieu_alchimie` | `alchimie` |
| `lieu_communs` | `communs` |
| `lieu_armurerie` | `armurerie` |
| `lieu_cour` | `cour` |
| `lieu_trone` | `trone` |
| `lieu_jardins` | `jardins` |
| `lieu_remparts` | `remparts` |
| `lieu_fleches` | `fleches` |
| `lieu_sommet` | `sommet` |

Les blocs `taverne_*` et ceux d'une autre série peuvent compléter, si la série dominante reste évidente.

## Un onglet à part

Demande de Corentin (2026-12-03) : « Tu les mettras dans le crystal de choix dans un nouvel onglet, pas dans la
campagne ni les maps de test. » L'écran de choix groupe les maps par namespace. Les lieux se déploient donc sous
`dungeon_defenders_lieux` :

- structure : `src/main/resources/data/dungeon_defenders_lieux/structure/map/lieu_<série>.nbt` ;
- aperçu éventuel : `src/main/resources/assets/dungeon_defenders_lieux/textures/gui/maps/lieu_<série>.png`.

Les blocs restent ceux du mod (`dungeon_defenders:…`). Le nom de l'onglet (« Lieux ») est déjà dans les fichiers de
langue. L'ordre dans l'onglet vient du champ `order` du bloc de configuration (1 à 12, ordre du tableau).

## Contenu d'une map

- **Aucun spawner, aucun monstre, pas de cristal d'Eternia.** Il n'y a ni chemin de vague ni zone de tours à prévoir.
- **Un marqueur `player_spawn`** (le point d'arrivée du joueur, sans salle dédiée) et le bloc de configuration de map
  (nom affiché, heure figée selon l'ambiance).
- Un lieu qu'on a envie d'explorer : plusieurs pièces ou espaces, chacun avec un usage lisible, comme à la taverne.
- Tout ce qui se voit est accessible à pied (escaliers, rampes, passerelles), sans impasse dont on ne ressort pas.
- Pour une map en extérieur ou en hauteur : le joueur ne doit pas pouvoir tomber dans le vide sans retour.

## Formes et tailles

- Douze silhouettes différentes : pas de série de carrés. Par exemple en L, en arc, en terrasses, tour à étages,
  cour avec ailes, galerie souterraine, îlots reliés.
- Tailles variées : petits, moyens, grands. La limite de 48 du bloc de structure ne s'applique pas. Au-delà d'environ
  80 blocs de côté, le chargement (nettoyage bloc par bloc) risque de se sentir.
- Mélange d'intérieurs et d'extérieurs, avec différences de hauteur ou étages.

## Décoration (retours de Corentin sur les essais)

- La décoration fait partie de la forme des pièces (niches, alcôves, estrades, renfoncements) plutôt qu'être posée
  après coup contre les murs.
- Pas de symétrie systématique.
- Aucune pile absurde (4 chaudrons, 5 lumières les uns sur les autres).
- Aucune clôture vanilla ni portillon ajouté.
- Les blocs en plusieurs parties sont posés entiers, et le `.nbt` ne contient aucun objet au sol.
- L'eau : poser `puits_eau` ou `jardins_eau`, remplacés par de la vraie eau à la pose. L'eau coule : les bassins
  doivent être fermés.

## Côté Dungeon Defenders, à la livraison

Fusion de `origin/atelier/modeles`, ajout à `ATELIER_MAPS` (chargement, aucun objet au sol), **pas** de `map_paths`,
vérification qu'un lieu sans spawner se comporte bien, puis note dans [06-a-tester.md](06-a-tester.md).

## Suite : cinq grands lieux pour chercher les limites

> **Close** (2026-12-03) : livrés, testés (« le test est pas mal »), puis supprimés à la demande de Corentin. Corentin : « demande lui d'autres maps de l'onglet place, mais demande lui d'en faire des
> plus grandes pour voir les limites, il peut en faire par exemple 5 de plus en plus grand, que ce soit en hauteur ou
> longueur ou largeur ou profondeur ».

Mêmes règles que les douze premiers (onglet « Lieux », namespace `dungeon_defenders_lieux`, un `player_spawn`, ni
spawner ni cristal, liquides enfermés, décoration intégrée, pas de symétrie). Ids `lieu_grand_01` à `lieu_grand_05`,
`order` 13 à 17, de plus en plus grands. Le nom affiché doit donner les dimensions (ex. « Le Gouffre (192 × 96 × 160) »)
pour que Corentin dise à partir duquel ça bloque. Tailles visées (X × Y × Z), thèmes et silhouettes au choix :

| Id | Taille visée | Ce qu'on éprouve |
|---|---|---|
| `lieu_grand_01` | 112 × 40 × 96 | un cran au-dessus des plus grands actuels |
| `lieu_grand_02` | 160 × 64 × 112 | longueur et hauteur |
| `lieu_grand_03` | 192 × 96 × 160 | profondeur : plusieurs niveaux souterrains sous l'arrivée |
| `lieu_grand_04` | 256 × 128 × 192 | largeur et longueur |
| `lieu_grand_05` | 320 × 192 × 256 | tout à la fois, dont une grande hauteur |

Contraintes du jeu :

- La couche la plus basse de la structure est posée à y = 64, le monde s'arrête à y = 319 : **Y ≤ 255**. La
  « profondeur » se fait donc en plaçant l'arrivée en haut des couches basses.
- Ne pas enregistrer l'air dans le `.nbt` (positions omises, comme `structure_void`) : la zone est vidée avant la pose,
  et le fichier comme la mémoire restent raisonnables. Signaler la taille de chaque fichier (GitHub refuse 100 Mo).
- Le chargement vide puis charge toute la boîte d'un seul coup : le jeu peut figer longtemps sur les derniers. C'est
  ce qu'on cherche à mesurer, ne pas réduire d'avance.

À la livraison côté Dungeon Defenders : ajout à `LIEUX`, mesure du temps de pose dans un gametest ou les logs.

## Suite : un grand lieu par lot de décoration

> **Close** (2026-12-04) : livrés puis supprimés à la demande de Corentin (« supprime les grandes maps (avec comme nom
> les tailles), c'était surtout des tests ; je vais essayer de passer par la save pour modifier les anciennes et en
> créer d'autres »). À retirer aussi de la source et des déploiements de l'Atelier.
>
> Demandée le 2026-12-03. Corentin : « okay le test est pas mal, maintenant je veux que tu supprimes ces nouvelles
> maps, et je veux que tu fasses une grande map par lot de décoration, pas forcément la plus grande, tout dépend du lot,
> mais par exemple le château serait probablement énorme comparé au lot 1, ce n'est qu'un exemple. »

**D'abord** : retirer `lieu_grand_01` à `05` de la source et des déploiements de l'Atelier (déjà supprimés de
`feature/atelier`), pour qu'une fusion ne les ramène pas.

Ensuite douze maps, une par série (tableau du haut), en visite seule dans l'onglet « Lieux » : ids
`lieu_vaste_<série>`, `order` 13 à 24 dans l'ordre du tableau. Les douze premiers lieux restent.

- **La taille suit le sujet du lot** : un lieu modeste par nature (le puits, au début) reste bien plus petit qu'un
  ensemble monumental. L'écart entre les lots doit se voir. Borne éprouvée : jusqu'à 320 × 192 × 256 (Y ≤ 255).
- Choisir d'abord ce qu'est le lieu (hameau, fonderie, tour, château…), puis la taille et la silhouette qu'il demande.
  Remplir l'espace : une grande map n'est pas une petite avec du vide autour.
- Mêmes règles que les premiers lieux : un `player_spawn`, ni spawner ni cristal, décoration intégrée aux volumes, pas
  de symétrie, différences de hauteur ou étages, tout accessible à pied, pas de chute sans retour.
- Leçons des cinq essais : eau du mod uniquement (`jardins_eau`, `puits_eau`) et enfermée ; murs pleins jusqu'en haut
  (pas de rangée à claire-voie) ; portes dégagées ; air non enregistré dans le `.nbt`.
- Livraison lieu par lieu.

À la livraison : ajout à `LIEUX`, contrôle, note dans 06-a-tester.md.
