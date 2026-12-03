# Demande : des maps à décorer (les chemins seuls)

> **Ouverte** (2026-12-03), à faire après [les lieux](DEMANDE_ATELIER_LIEUX.md). Demande de Corentin : « Ensuite je veux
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
