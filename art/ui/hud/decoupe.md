# HUD : plan de découpe v6 (compact et ajouré)

Les textures sont dans `assets/dungeon_defenders/textures/gui/hud/`. Il n'y a pas de grand panneau : seulement du laiton fin et des fonds sombres semi-transparents (60–75 %), sous un texte toujours ombré.

Rendus de contrôle sur des décors factices clair et sombre :
- `controle_hud_320x180_{clair,sombre}_{combat,construction}` (× 1 et × 3) : le cas le plus serré, à l'échelle 4 en 720p ;
- `controle_hud_480x270_*` : le même HUD sur un écran plus grand.

| Texture | Taille | 9 parties (g, h, d, b) | Usage |
|---|---|---|---|
| `losange_cadre` | 48 × 48 | — | Cadre de laiton des losanges (rayon 24), dessiné en dernier. |
| `losange_fond` | 48 × 48 | — | Fond vide, sombre à 70 %. |
| `losange_vie` | 48 × 48 | — | Remplissage de vie, coupé par le code depuis le bas. |
| `losange_mana` | 48 × 48 | — | Remplissage de mana (cristal taillé), coupé depuis le bas. |
| `emplacement_competence_normal` | 28 × 28 | — | Emplacement de compétence 28 × 28 ; icône 16 × 16 en (6, 6). |
| `emplacement_competence_canalisation` | 28 × 28 | — | Emplacement de compétence 28 × 28 ; icône 16 × 16 en (6, 6). |
| `emplacement_competence_grise` | 28 × 28 | — | Emplacement de compétence 28 × 28 ; icône 16 × 16 en (6, 6). |
| `barre_xp_cadre` | 16 × 10 | 3, 3, 3, 3 | Cadre de la barre d'XP : 104 × 10 pour une barre de 100 × 6 (bord de 2 px). |
| `barre_xp_plein` | 100 × 6 | — | Barre d'XP 100 × 6, coupée à droite. |
| `barre_vague_cadre` | 32 × 18 | 4, 4, 4, 4 | Cadre de la barre des ennemis : (l + 6) × 18 pour une barre de l × 12. |
| `barre_vague_embout_gauche` | 8 × 18 | — | Pointe de laiton à gauche du cadre (collée, x − 7). |
| `barre_vague_embout_droite` | 8 × 18 | — | Pointe de laiton à droite du cadre (x + l − 1). |
| `barre_vague_plein` | 32 × 12 | 0, 0, 0, 0 | Remplissage orange, répété en largeur puis coupé. |
| `plaque_hud` | 24 × 16 | 4, 4, 4, 4 | Plaque ajourée (sombre à 60 %, coins de laiton) derrière les lignes de texte. |
| `ruban_compte_a_rebours` | 50 × 17 | 10, 0, 10, 0 | Petit ruban brun pour « Combat dans 3… » (texte jaune #FFD24A). |
| `ruban_niveau` | 50 × 28 | 10, 0, 10, 0 | Ruban vert de la bannière « Niveau 5 ! » (texte × 2, blanc ou or). |

## Disposition (w × h = taille de l'écran en pixels d'interface)

| Élément | Position | Détail |
|---|---|---|
| Losange de vie | (4, h − 60), 48 × 48 | Dessiner dans cet ordre : `losange_fond`, puis `losange_vie` coupé depuis le bas, puis `losange_cadre`. Coupe : garder les lignes y ≥ 45 − 42·part. |
| Losange de mana | (58, h − 60) | Même principe, avec `losange_mana`. |
| Valeurs | au centre du losange : « 80 » blanc à y + 15, « /100 » crème à y + 25 | **Proposition** : en 320 de large, « Vie : 80/100 » et « Mana : 120/500 » ne tiennent pas côte à côte au-dessus de losanges espacés de 54 px. Le nombre passe donc dans le losange. |
| Compétences | (114 + 31 k, h − 46), 28 × 28 | `emplacement_competence_<état>`, icône en (x + 6, y + 6). En recharge, le code dessine un voile noir à 55 % sur le disque intérieur (x + 4 … x + 24) et les secondes en blanc. |
| Touche de compétence | `touche` (commun), en (x − 2, y − 3), largeur = texte + 7 | Lettre à l'encre, sans ombre : A (soin), 1, 2, R. |
| Barre d'XP | cadre `barre_xp_cadre` en (4, h − 10, 104, 10), `barre_xp_plein` en (6, h − 8) coupé à 100·part | |
| « Expérience : 40/100 » | (112, h − 10), crème | « +12 XP » juste à droite, en `#9AF07A`, qui monte et s'efface. |
| Barre des ennemis | largeur l = min(240, w − 120), centrée, y = 2 | `barre_vague_cadre` en (x − 3, 2, l + 6, 18) ; embouts en (x − 10, 2) et (x + l + 3, 2) ; remplissage `barre_vague_plein` répété sur (x, 5, l, 12) puis coupé. « Ennemis : 12/30 » centré, blanc, y = 7. |
| Plaque du joueur | `plaque_hud` en (3, 23, 132, 22) | « <nom> (<héros>) - niv 4 » crème en (8, 26), « Score : 1250 » or en (8, 35). **Proposition** : en haut à gauche plutôt qu'en bas au centre, où elle chevaucherait les compétences en 320 de large. |
| Plaque de la vague | `plaque_hud` en (w − 107, 23, 104, 22) | `touche` (commun) en (w − 102, 25, 30, 12) avec « 3/10 » à l'encre ; « Vague » crème en (w − 69, 27). La phase en (w − 102, 36) : Combat en `#FF8A5A`, Construction en `#9AF07A`, Taverne en crème. |
| Gains de score | (w − 92, h − 64), or | Montent et s'effacent. |
| « Combat dans 3... » | `ruban_compte_a_rebours`, largeur = texte + 26, centré, y = h/2 − 44 | Texte `#FFD24A` à y + 4. |
| « Niveau 5 ! » | `ruban_niveau`, largeur = texte × 2 + 30, centré, y = max(h/4, 62) − 13 | Texte × 2 en or, à y + 5. Le code fait le fondu (alpha) sur le ruban et le texte. |
| Plan plein écran (optionnel) | `parchemin` (choix_maps) en 9 parties, aux proportions de la map, sur un voile noir à 60 % | Points des joueurs en couleur, cristal en `gem` doré ; non livré à part. |

À partir de 480 × 270, les positions restent les mêmes et les marges s'élargissent toutes seules. Seule la barre des ennemis grandit, jusqu'à 240 px.
