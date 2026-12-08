# Écran de choix des maps : plan de découpe (v6 « table de guerre en chêne »)

Les textures sont dans `assets/dungeon_defenders/textures/gui/choix_maps/`.

- 1 texel = 1 pixel d'interface. Les PNG sont en RGBA et ne contiennent aucun texte.
- **9 parties** : les marges sont données dans l'ordre gauche, haut, droite, bas. Les coins sont fixes ; les bords et le centre se **répètent** (ils ne s'étirent pas).
  - Avec `GuiGraphics.blitSprite`, déclarer chaque texture comme sprite `nine_slice` avec ces bordures et `stretch_inner: false`.
  - On peut aussi découper à la main.
- La recomposition de contrôle `controle_ecran.png` est faite uniquement à partir de ces textures, avec le texte du jeu ; `controle_ecran_x3.png` est la même agrandie × 3. `controle_planche.png` montre tous les éléments.

## Textures

| Texture | Taille | 9 parties (g, h, d, b) | Usage |
|---|---|---|---|
| `fond_bois` | 64 × 48 | tuile | Fond du panneau, à répéter sur toute sa surface, sous le cadre. |
| `cadre_laiton` | 48 × 48 | 8, 8, 8, 8 | Cadre du panneau (7 px de laiton, un rivet tous les 32 px). Centre transparent. |
| `creux` | 16 × 16 | 2, 2, 2, 2 | Planche creusée sous la liste des packs. |
| `parchemin` | 48 × 48 | 12, 12, 12, 12 | Feuille de la carte. Bords déchirés, raccord tous les 24 px. |
| `cadre_apercu` | 16 × 16 | 6, 6, 6, 6 | À dessiner **après** l'aperçu, en (x − 4, y − 4, l + 8, h + 8). Ses coins de laiton recouvrent 2 px de l'image. |
| `bouton_{normal,survol,choisi,grise}` | 50 × 18 | 5, 5, 7, 7 | Bouton de 16 px de haut, **plus 2 px d'ombre** à droite et en bas. |
| `bouton_grand_{…}` | 50 × 24 | 5, 5, 7, 7 | Bouton Jouer, 22 px de haut plus l'ombre. |
| `bouton_danger_{normal,survol,grise}` | 50 × 18 | 5, 5, 7, 7 | Supprimer cette map, en rouge. Grisé, il est identique au bouton grisé ordinaire. |
| `ruban_{vert,bleu,rouge}_{normal,survol,choisi,grise}` | 50 × 19 | 10, 0, 8, 0 | Difficulté : Facile en vert, Normal en bleu, Difficile en rouge. 17 px de haut plus l'ombre. S'étire **en largeur seulement**. À l'état choisi, une rosette dorée occupe le bout gauche. |
| `ruban_titre` | 50 × 18 | 10, 0, 10, 0 | Bandeau rouge du titre, avec une rosette à chaque bout. |
| `fleche_{gauche,droite}_{normal,survol,choisi,grise}` | 10 × 18 | — | Flèches du carrousel. À l'état choisi (appuyé), elles sont décalées d'1 px vers le bas et n'ont plus d'ombre. |
| `marqueur_pack` | 6 × 12 | — | Fanion rouge du pack choisi, contre le bord gauche de son bouton. |
| `defilement_rail` | 4 × 16 | 0, 2, 0, 2 | Rail de la liste des packs, à n'afficher que s'il y a plus de 6 packs. |
| `defilement_curseur` | 4 × 12 | 0, 3, 0, 3 | Curseur du rail. Sa hauteur est proportionnelle à la part visible de la liste. |
| `rose_des_vents` | 15 × 15 | — | Ornement dans le coin bas droit du parchemin. |

**Ombres.** Les boutons et les rubans ont leur ombre portée (2 px, noir à 40–45 %) peinte dans la texture. Leur rectangle à l'écran fait donc la taille utile + 2 en largeur et en hauteur. L'ombre du panneau et celle du parchemin (3–4 px, noir à 45–50 % en dégradé) sont à dessiner par le code avec des `fill` semi-transparents, décalés à droite et en bas.

**États.**
- normal ;
- survol : bois éclairci et liseré d'or ;
- choisi : enfoncé d'1 px vers le bas, sans ombre, cerclé d'or ;
- grisé : bois gris, sans rivets.
L'écran choisit la texture de l'état. Pour un bouton choisi, il décale aussi le libellé d'1 px vers le bas.

## Disposition (écran de 400 × 225, origine en haut à gauche du rectangle centré)

| Élément | Rectangle (x, y, l, h) | Remarque |
|---|---|---|
| Panneau : `fond_bois` répété + `cadre_laiton` | 4, 4, 392, 217 | Ombre de 4 px. |
| Titre : `ruban_titre` | 128, 3, 146, 18 | « Choisir une map » centré, blanc, y = 7. |
| Creux des packs | 15, 28, 110, 164 | « Packs » centré en or, y = 33. |
| Boutons de pack | 20, 49 + 20 i, 96, 16 (+2) | 6 visibles au plus. `marqueur_pack` en (16, y + 2). |
| Rail de défilement | 118, 49, 4, 138 | |
| Parchemin | 144, 24, 226, 142 | Ombre de 3 px. |
| Aperçu de la map | 161, 30, 192, 108 | Cadre en (157, 26, 200, 116). En 128 × 72, centrer dans la même zone. |
| Flèches | gauche (128, 77), droite (378, 77) | |
| Nom de la map | centré x = 257, y = 144 | Encre `#3B2412`, sans ombre. |
| Position « 2 / 5 » | centré x = 257, y = 154 | `#7A5634`, sans ombre. |
| `rose_des_vents` | 345, 145 | |
| Rubans de difficulté | 160 + 68 i, 172, 64, 17 (+2) | Choisi : libellé décalé de 5 px vers la droite (rosette). |
| Supprimer cette map | 15, 198, 110, 16 (+2) | Créatif seulement, en `bouton_danger`. |
| Prendre l'aperçu | 131, 198, 100, 16 (+2) | Créatif seulement. |
| Jouer | 296, 195, 88, 22 (+2) | `bouton_grand`. |

**Couleurs de texte** (police du jeu, avec ombre sur le bois, sans ombre sur le parchemin et l'encre) :
- normal `#F0E4C8` ;
- survol `#FFFFFF` ;
- choisi `#FFD86B` ;
- grisé `#8C8478` ;
- titres de bloc (« Packs ») `#FFD86B` ;
- sur un ruban choisi `#FFFFFF`.

**Petit écran.** En dessous de 400 × 225, passer l'aperçu en 128 × 72. Garder la colonne des packs, puis réduire le parchemin de 64 px de large et de 36 px de haut, et remonter les rubans et la barre du bas d'autant. Comme tous les cadres sont en 9 parties, rien d'autre ne change.
