# Pièces communes v6 : plan de découpe

Les textures sont dans `assets/dungeon_defenders/textures/gui/commun/`. Elles sont à 1 texel par pixel d'interface, sans texte.
Les marges des 9 parties sont dans l'ordre gauche, haut, droite, bas. Les bords et le centre se répètent (`nine_slice`, `stretch_inner: false`).
Les pièces du choix des maps (`textures/gui/choix_maps/`) restent valables et ne sont pas relivrées.
`controle_commun_x3.png` montre chaque pièce dans tous ses états.

| Texture | Taille | 9 parties (g, h, d, b) | Usage |
|---|---|---|---|
| `case_objet_normal` | 18 × 18 | — | Case d'objet 18 × 18, icône 16 × 16 à (1, 1). |
| `case_objet_survol` | 18 × 18 | — | Case d'objet 18 × 18, icône 16 × 16 à (1, 1). |
| `case_objet_choisi` | 18 × 18 | — | Case d'objet 18 × 18, icône 16 × 16 à (1, 1). |
| `case_objet_voile` | 18 × 18 | — | Case d'objet 18 × 18, icône 16 × 16 à (1, 1). |
| `case_objet_rarete_peu_commun` | 18 × 18 | — | Liseré de rareté, à poser par-dessus la case et l'icône. Commun : aucun. |
| `case_objet_rarete_rare` | 18 × 18 | — | Liseré de rareté, à poser par-dessus la case et l'icône. Commun : aucun. |
| `case_objet_rarete_epique` | 18 × 18 | — | Liseré de rareté, à poser par-dessus la case et l'icône. Commun : aucun. |
| `case_objet_rarete_legendaire` | 18 × 18 | — | Liseré de rareté, à poser par-dessus la case et l'icône. Commun : aucun. |
| `champ_saisie_normal` | 32 × 16 | 3, 3, 3, 3 | Champ de saisie, 16 de haut ; texte à l'encre #3B2412 à (4, 4). |
| `champ_saisie_focus` | 32 × 16 | 3, 3, 3, 3 | Champ de saisie, 16 de haut ; texte à l'encre #3B2412 à (4, 4). |
| `champ_saisie_grise` | 32 × 16 | 3, 3, 3, 3 | Champ de saisie, 16 de haut ; texte à l'encre #3B2412 à (4, 4). |
| `jauge_fond` | 32 × 10 | 3, 3, 3, 3 | Fond de jauge, 10 de haut. |
| `jauge_vie` | 32 × 10 | 3, 3, 3, 3 | Remplissage, même rectangle que le fond, coupé à droite par le code. |
| `jauge_vie_basse` | 32 × 10 | 3, 3, 3, 3 | Remplissage, même rectangle que le fond, coupé à droite par le code. |
| `jauge_points` | 32 × 10 | 3, 3, 3, 3 | Remplissage, même rectangle que le fond, coupé à droite par le code. |
| `jauge_xp` | 32 × 10 | 3, 3, 3, 3 | Remplissage, même rectangle que le fond, coupé à droite par le code. |
| `pastille_vide` | 6 × 6 | — | Niveau de tour, case vide. |
| `pastille_pleine` | 6 × 6 | — | Niveau de tour atteint. |
| `touche` | 16 × 12 | 4, 3, 4, 4 | Plaque de touche 12 de haut (dont 1 px d'ombre) ; lettre à l'encre ou en or. |
| `onglet_actif` | 84 × 18 | 6, 4, 6, 2 | Onglet 18 de haut. |
| `onglet_inactif` | 84 × 18 | 6, 4, 6, 2 | Onglet 18 de haut. |
| `onglet_grise` | 84 × 18 | 6, 4, 6, 2 | Onglet 18 de haut. |
| `filet_encre` | 16 × 2 | 0, 0, 0, 0 | Séparateur sur parchemin, répété en largeur. |
| `filet_bois` | 16 × 2 | 0, 0, 0, 0 | Rainure sur bois, répétée en largeur. |
| `infobulle` | 24 × 24 | 6, 6, 6, 6 | Fond d'infobulle en petit parchemin cerclé de laiton. |
| `bouton_danger_confirmer` | 50 × 18 | 5, 5, 7, 7 | Bouton danger, 2e clic (« Confirmer ? ») : rouge vif, cerclé d'or, hachures d'alerte. |

## Utilisation

- **Case d'objet**
  - Dessiner d'abord `case_objet_<état>`, puis l'icône en (x + 1, y + 1), puis le liseré `case_objet_rarete_<rareté>` par-dessus.
  - Un objet commun n'a pas de liseré.
  - Pour `voile`, assombrir aussi l'icône, par exemple avec un `fill` noir à 55 % sur 16 × 16.
- **Jauge**
  - Dessiner `jauge_fond` sur toute la largeur, puis `jauge_<couleur>` sur le même rectangle, coupé à la largeur `ceil(l × part)`.
  - Le texte est en `#F0E4C8` avec ombre.
  - Utiliser `jauge_vie_basse` sous le tiers.
- **Pastilles** : une pastille de 6 × 6 tous les 7 px, pleine jusqu'au niveau de la tour.
- **Touche** : 12 de haut, dont 1 px d'ombre en bas. La lettre est centrée à y + 2, en encre `#3B2412` sans ombre, ou en or.
- **Onglets**
  - L'actif est dessiné après le cadre du panneau, en y = (haut du panneau) − 11, pour que ses 7 px du bas recouvrent le cadre de laiton : il fait alors corps avec le panneau.
  - Les inactifs sont dessinés avant le panneau, en y = (haut du panneau) − 13.
  - Libellé : or pour l'actif, crème pour un inactif, `#8C8478` pour un grisé.
- **Filets** : répéter en largeur. `filet_encre` sur parchemin, `filet_bois` sur bois.
- **Champ de saisie** : texte à l'encre `#3B2412` sans ombre, curseur en encre.
- **Bouton danger, 2e clic** (`bouton_danger_confirmer`) : même découpe que `bouton_danger`. Libellé blanc.
- **Infobulle** : texte à l'encre (nom de la couleur de rareté foncée, bonus en `#3B2412`, écarts en vert `#2E6A1E` et rouge `#9A2020`).
