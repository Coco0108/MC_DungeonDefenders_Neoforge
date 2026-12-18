# Direction artistique des interfaces de Dungeon Defenders

La référence est la v6, « Table de guerre en chêne et laiton », choisie par Corentin le 2026-11-29 pour l'écran de choix des maps.
Elle vaut pour toutes les prochaines interfaces : Forge, roue des tours, spawner, fin de partie, choix du héros…

## Esprit

Une **table de commandement de taverne** : du bois de chêne chaud, du laiton riveté, des parchemins épinglés et des rubans de couleur.
C'est du fantasy « cartoon » chaleureux, lisible d'abord.
- Le rendu est **peint** : des aplats en 3 ou 4 tons par matière et des veines dessinées. Il n'y a jamais de bruit photo ni de dégradé lisse.
- C'est **original** : on s'inspire de l'ambiance de Dungeon Defenders, sans en recopier de logo, d'ornement ni de texture.

## Palette (lumière, base, ombre, joint)

| Matière | Lumière | Base | Ombre | Joint / trait |
|---|---|---|---|---|
| Chêne foncé (boutons) | `#A06C3E` | `#84552C` | `#6A4222` | `#3E2614` |
| Bois moyen (panneau) | `#A46F3D` | `#8A5A2E` | `#6E4524` | `#3B2412` |
| Bois sombre (creux) | `#764B28` | `#5C3A1E` | `#4A2E17` | `#2A1A0C` |
| Laiton (cadres, rivets) | `#F6DA7E` | `#D4A63A` | `#A07A22` | `#4E3A10` |
| Parchemin | `#EFE2BF` (centre) | | `#A07A48` (bords) | |
| Danger (rouge) | `#C05040` | `#9E3028` | `#762020` | `#3A0E0E` |
| Grisé | `#8E867C` | `#746C62` | `#5C564E` | `#2E2A26` |
| Encre | `#3B2412` (texte), `#8E2A2A` (encre rouge) | | | |

- **Couleurs d'accent** (rubans, catégories) : vert `#3E9A3A`, bleu `#2F6CC0`, rouge `#C8323A`, et rouge titre `#A83A3A`. Ce sont des couleurs vives et franches. Tant qu'un élément n'est pas choisi, on le ternit en le mélangeant à 45 % avec `#5A5048`.
- **Or des états** : `#FFD86B`.
- **Cristal d'Eternia** (rare, pour ce qui touche au cristal) : `#BFF0FF`, `#3FA0E8`, `#22609E`.

## Matières

- **Bois.** Planches horizontales de 8 à 12 px. Chaque planche a sa propre teinte, avec un écart de 0 à 30 % vers la lumière ou l'ombre. Les veines ondulées font 1 px, à 55 % d'opacité, et sont sombres 7 fois sur 10. Le joint en haut de chaque planche est foncé, avec un liseré clair juste dessous ; de temps en temps, un bout de planche vertical.
- **Laiton.** Bandes de 7 px pour un cadre de panneau, de 1 px de trait pour un bouton. Le haut et la gauche sont clairs, le bas et la droite sombres, avec un trait de joint dessus et dessous.
- **Rivets.** 3 × 3 px sur les cadres, un tous les 32 px. Sur les boutons, 2 × 2 px aux 4 coins. Le point clair est en haut à gauche, l'ombre en bas à droite.
- **Parchemin.** Le bord est déchiré sur 0 à 2 px. Il s'assombrit vers les bords en 4 paliers sur 9 px, avec un trait de bord plus foncé. On y épingle des images avec des coins de laiton, et on peut y ajouter un ornement à l'encre (rose des vents, flèches, filets).
- **Rubans.** Bouts fendus en V de 4 px, deux filets de couture en pointillés (1 px sur 2), et une rosette dorée (gemme de laiton de 9 px) sur l'élément choisi.

## Cadres et épaisseurs

- **Panneau principal** : fond de bois moyen et cadre de laiton de 7 px, avec des rivets. Ombre portée de 4 px.
- **Zones de liste** : planche creusée (bois sombre), avec un biseau de 1 px sombre en haut à gauche et clair en bas à droite.
- **Zones de contenu** (carte, fiche, récapitulatif) : parchemin, avec une ombre de 3 px.
- **Images** : double filet d'encre (1 px plein à −2 px, 1 px à 35 % à −4 px) et coins de laiton de 6 × 6 px.
- **Coins des 9 parties** : 8 pour le cadre de laiton, 12 pour le parchemin, 5 à 7 pour les boutons, 10 et 8 pour les rubans.

## Ombres et lumière

- La lumière vient **toujours d'en haut à gauche**.
- Les ombres portées sont noires à 40–50 % et décalées vers le bas et la droite : 2 px pour les boutons et rubans, 3 pour les parchemins, 4 pour les panneaux.
- Sur les boutons, l'ombre est peinte dans la texture. Pour les panneaux, c'est le code qui la dessine.

## Boutons et états

| État | Rendu | Texte |
|---|---|---|
| normal | Chêne foncé (pour que le texte crème ressorte), liseré foncé, biseau de 1 px, 4 rivets de laiton, ombre de 2 px | `#F0E4C8` |
| survol | Bois éclairci (mélange de 18 % vers `#FFE2A8`), liseré d'or | `#FFFFFF` |
| choisi | Enfoncé d'1 px vers le bas, sans ombre, cerclé d'or, ligne d'ombre intérieure en haut | `#FFD86B` |
| grisé | Bois gris, sans rivets | `#8C8478` |
| danger | Bois peint en rouge, mêmes états | `#F0E4C8` |

- **Choix parmi plusieurs options** (difficulté, onglets de catégorie) : des **rubans** de couleur. Une option non choisie est ternie ; l'option choisie est vive et porte la rosette.
- **Élément choisi dans une liste** : le bouton choisi, plus le **fanion rouge** contre son bord gauche.
- **Action principale** (Jouer, Valider, Équiper…) : le **grand bouton** de 22 px de haut, en bas à droite.
- **Actions secondaires et dangereuses** : en bas à gauche. Le rouge est réservé au danger.
- **Navigation** (carrousel, pages) : des pointes de laiton de 10 × 18 px.

## Texte

- La police est celle du jeu, à l'échelle 1. **Aucun texte dans les textures.**
- Sur le bois, le texte a une ombre. Sur le parchemin, il n'en a pas et il est à l'encre : `#3B2412` pour le texte, `#7A5634` pour le secondaire, `#8E2A2A` pour l'accent.
- Les titres d'écran sont écrits en blanc sur le ruban rouge. Les titres de bloc sont en or `#FFD86B`.

## Mise en page

- L'écran tient dans 400 × 225 pixels d'interface au plus.
- Marges : 11 px entre le bord du panneau et le contenu, et 4 à 6 px entre les éléments.
- Ordre de lecture habituel :
  - le titre, sur un ruban qui chevauche le haut du cadre ;
  - la liste ou les catégories à gauche, dans un creux ;
  - le contenu principal au centre et à droite, sur un parchemin ;
  - les options en rubans sous le parchemin ;
  - la barre d'actions en bas.

## Pistes pour les prochains écrans

- **Forge** (inventaire du butin, elle ne fabrique rien) : la grille de `case_objet` dans un creux, l'arme équipée et l'objet choisi sur deux encarts de parchemin, « Équiper » comme action principale et « Détruire » en danger. Voir `textures/gui/forge/` et les pièces communes de `textures/gui/commun/`.
- **Roue des tours** : des médaillons ronds en chêne cerclés de laiton, la tour survolée cerclée d'or, son coût sur un petit parchemin.
- **Spawner** : un panneau compact, les vagues en rubans numérotés.
- **Fin de partie** : un grand parchemin de récapitulatif. Le ruban du titre est vert pour une victoire et rouge pour une défaite.
- **Choix du héros** : les portraits épinglés en coins de laiton, les classes en rubans de couleur.

Les scripts de peinture sont dans `~/homelab/modeles/sortie/dungeon_defenders/ui_choix_maps/` (`uilib.py`, `finales.py`) : ce sont eux qu'il faut reprendre.
