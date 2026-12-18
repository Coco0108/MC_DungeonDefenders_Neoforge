# Demande : des maps à décorer (les chemins seuls)

> **Livrée** (2026-12-03) ; suite ouverte plus bas (2026-12-08).
>
> Ouverte le 2026-12-03, à faire après [les lieux](DEMANDE_ATELIER_LIEUX.md). Demande de Corentin : « Ensuite je veux
> la même chose mais à l'inverse, cette fois j'ai besoin de maps vides, il y aura simplement le chemin des monstres et
> je ferai la décoration de mon côté. De la même manière tu fais des formes et tailles différentes en gérant la
> difficulté si c'est trop proche du cristal, tu peux faire des fois des jointures de chemins et tout ce qu'on a dit
> précédemment. »

## Les maps

Douze maps, `chemin_01` à `chemin_12`, de la plus facile à la plus dure (champ `order` du bloc de configuration, 1 à 12).
Onglet à part, « À décorer » (nom déjà dans les fichiers de langue) :
`src/main/resources/data/dungeon_defenders_chemins/structure/map/chemin_NN.nbt`.

## Vide, mais jouable

- **Aucune décoration** : le sol, les chemins, et seulement ce qu'il faut pour que les monstres les suivent (hauteurs,
  murs pleins et nus). Quelques blocs vanilla neutres, avec un bloc de chemin bien visible. Pas d'estrade ouvragée,
  de lampe ou de meuble (de quoi voir clair : heure de jour dans le bloc de configuration).
- De la place pour les tours le long des chemins, et de la place libre autour pour décorer.
- Au moins **10 blocs d'air** dans la structure au-dessus du point le plus haut.
- Complet côté jeu : cristal, spawners réglés par vague, coffres de mana dispersés, marqueur `player_spawn` dans la
  map (pas de salle dédiée), bloc de configuration.

## Ce qui a été dit sur les maps précédentes

- Douze formes et tailles différentes (petites, moyennes, grandes ; la limite de 48 ne s'applique pas), pas de symétrie.
- Chemins de longueurs et de tracés différents d'une map à l'autre ; certaines avec des jonctions de chemins.
- **Difficulté selon la distance au cristal** : une entrée proche envoie moins de monstres (ou plus faibles, ou plus
  tard), une entrée lointaine peut en envoyer davantage.
- Chaque entrée a ses monstres. Un raccourci bas (2×2) pour les petits les trie par taille.
- Hauteurs données par l'architecture, aucune clôture ni portillon.
- Cristal sur un bloc plein, hors du centre.

## Côté Dungeon Defenders, à la livraison

Fusion, ajout à `ATELIER_MAPS` et `map_paths`, note dans [06-a-tester.md](06-a-tester.md). La décoration s'enregistre
avec `/dd_save_map` (voir [02-gameplay.md](02-gameplay.md)).

## Suite : cinq chemins de plus et cinq décors sans chemin

> **Ouverte** (2026-12-08). Corentin : « j'aimerais avoir plus d'échantillons, possible de refaire 5 maps sans
> décorations (que le chemin) et 5 autres avec seulement la décoration sans les chemins ».

### Cinq chemins nus : `chemin_13` à `chemin_17`

> **Livrés** (2026-12-08).

Mêmes règles que les douze premiers (tout ce qui précède), même onglet « À décorer », `order` 13 à 17. Des tracés et
silhouettes qui ne répètent pas les douze premiers.

### Cinq décors sans chemin : `decor_01` à `decor_05`

L'inverse : Corentin trace les chemins et pose le jeu lui-même.

- Onglet à part, « À tracer » (nom déjà dans les fichiers de langue) :
  `src/main/resources/data/dungeon_defenders_decors/structure/map/decor_NN.nbt`, aperçu éventuel dans
  `src/main/resources/assets/dungeon_defenders_decors/textures/gui/maps/decor_NN.png`, `order` 1 à 5.
- Un lieu décoré et fini d'aspect (une série dominante par map, cinq séries différentes), avec les règles de décor
  connues : décoration intégrée aux volumes, pas de symétrie, pas de piles, ni clôture ni portillon, blocs en plusieurs
  parties entiers, eau du mod enfermée, pas d'objet au sol, air non enregistré.
- **Aucun chemin** : pas de bloc de chemin, ni cristal, ni spawner, ni coffre de mana. Seulement le marqueur
  `player_spawn` et le bloc de configuration (nom, heure).
- Pensé pour recevoir une défense : des sols praticables et assez larges (3 blocs ou plus) qui relient plusieurs
  entrées possibles à un endroit où un cristal irait, de la place pour les tours, des différences de hauteur. Rien
  n'est imposé : Corentin choisit où passent les monstres.
- Formes et tailles variées (de petites à grandes), au moins 10 blocs d'air au-dessus du point le plus haut.

À la livraison côté Dungeon Defenders : chemins dans `ATELIER_MAPS`, `map_paths` et la liste `CHEMINS` des tests ;
décors dans `ATELIER_MAPS` seulement, contrôlés comme les lieux (un `player_spawn`, ni spawner ni cristal).
