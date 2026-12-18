# Demande : les 4 nouveaux ennemis dans les vagues des maps puits et fonderie

- **type** : map (réglage des spawners, aucun modèle à faire)
- **mod** : atelier (passe par l'Atelier, déployé ensuite dans dungeon_defenders)
- **nom** : vagues_nouveaux_ennemis
- **description** :
  Dungeon Defenders a maintenant 4 ennemis de plus, chacun branché sur un monstre de l'Atelier. Ils ont leurs œufs,
  mais **aucun spawner des maps ne les fait venir**. Les maps `puits_a`, `puits_b`, `fonderie_a` et `fonderie_b` sont
  déployées par l'Atelier, donc je ne touche pas à leurs `.nbt` : il faut régler leurs spawners de ton côté (les
  `Entries` des blocs `dungeon_defenders:spawner`), puis redéployer.

  Les ids à mettre dans `Entries[].Enemy` :

  | Ennemi (`Enemy`) | Monstre de l'Atelier | Dégâts | Rôle |
  |---|---|---|---|
  | `dungeon_defenders:orc` | orc (hitbox 1,6 × 2,9) | coup de 7 | costaud de mêlée, plus lent |
  | `dungeon_defenders:dark_elf_warrior` | dark_elf_warrior (1,0 × 2,0) | coup de 8 | mêlée rapide |
  | `dungeon_defenders:skeleton_warrior` | skeleton (1,1 × 2,7) | coup de 6 | mêlée, en nombre |
  | `dungeon_defenders:wyvern` | wyvern (1,4 × 1,4) | coup de 5 | mêlée (marche au sol pour les vagues) |

  Rappel des ids déjà en place : `zombie` (gobelin), `skeleton` (archer elfe noir), `runner` (kobold kamikaze),
  `marksman` (mage elfe noir), `brute` (ogre).

  **Proposition** (à ajuster si un passage ne s'y prête pas) :
  - **Puits (A et B), map 1** : orcs à partir de la **vague 3** (2 par vague, sur une seule entrée) ; guerriers
    squelettes en **vague 4–5** (3 à 4, mélangés aux zombies d'une entrée). Pas de wyverne ni de guerrier elfe noir.
  - **Fonderie (A et B), map 2, un cran au-dessus** : guerriers elfes noirs dès la **vague 2** (2 à 3) ; orcs dès la
    **vague 3** (2 à 3) ; guerriers squelettes en **vague 4–5** (4 à 5) ; **wyvernes en vague 5** (2, par une entrée
    latérale), en plus de la brute.
  - Garder les totaux par vague à peu près comme aujourd'hui : remplacer une partie des zombies plutôt qu'en ajouter.
  - Une ligne de plus dans un spawner existant (`Entries` en a déjà parfois deux) ou un spawner de plus, au choix.

- **dimensions / hitbox** :
  L'orc fait **1,6 de large** (l'ogre, 1,9, a dû être réduit à 0,8 côté jeu pour passer partout dans `puits_a`). Si un
  passage de 1 bloc ou un escalier étroit le bloque, le mettre sur une autre entrée, ou me le dire : je peux lui donner
  un `scale` plus petit dans son JSON d'ennemi.
- **chemin cible dans le mod** :
  ~/MC_DungeonDefenders_Neoforge/src/main/resources/data/dungeon_defenders/structure/map/puits_a.nbt
  ~/MC_DungeonDefenders_Neoforge/src/main/resources/data/dungeon_defenders/structure/map/puits_b.nbt
  ~/MC_DungeonDefenders_Neoforge/src/main/resources/data/dungeon_defenders/structure/map/fonderie_a.nbt
  ~/MC_DungeonDefenders_Neoforge/src/main/resources/data/dungeon_defenders/structure/map/fonderie_b.nbt
  (déployés comme d'habitude sur la branche `atelier/modeles`, que je fusionne).
- **vérification de mon côté** : les gametests `map_paths_*` (chaque monstre de chaque spawner arrive au cristal) tournent
  avec les nouveaux ennemis dès la fusion.
- **statut** : traitée (Atelier 3de91e2, 9fb4943, 0a27f99, c2276c2 ; map_paths OK le 2026-11-29)
