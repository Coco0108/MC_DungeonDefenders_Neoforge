# Fin de partie : plan de découpe v6

Les textures sont dans `assets/dungeon_defenders/textures/gui/fin_de_partie/`.
Rendus de contrôle : `controle_fin_{victoire,defaite}` (× 1, × 3, et en 320 × 180).

| Texture | Taille | 9 parties (g, h, d, b) | Usage |
|---|---|---|---|
| `ruban_titre_vert` | 50 × 18 | 10, 0, 10, 0 | Ruban de titre vert (victoire), même découpe que ruban_titre. |
| `ornement_victoire` | 56 × 34 | — | Cristal intact entre deux branches de laurier, sur le parchemin. |
| `ornement_defaite` | 56 × 34 | — | Cristal fendu et éclats, sur le parchemin. |

**Proposition retenue dans la maquette** : le titre est coupé en deux. « Victoire ! » ou « Défaite ! » va sur le ruban, et la phrase est écrite à l'encre sur le parchemin.

## Disposition

Panneau de 260 × 164, centré (y décalé de 4 px vers le bas), sur un voile noir à 50 %. Il est fait de `fond_bois` et `cadre_laiton`, avec une ombre de 4 px. Les positions sont relatives au panneau (x, y).

| Élément | Position | Détail |
|---|---|---|
| Ruban | centré, y − 8, largeur = texte + 40, 18 de haut | `ruban_titre_vert` (victoire) ou `ruban_titre` (rouge, défaite). Texte blanc à y − 4. |
| Parchemin | (12, 14, 236, 112) | Ombre de 3 px. |
| Phrase | centrée, y + 22 | Encre `#3B2412`, sans ombre. |
| Ornement | `ornement_victoire` ou `ornement_defaite` (56 × 34), centré, y + 32 | |
| Score | centré, y + 70 | Or bruni `#8A5A00` (victoire) ou encre (défaite). |
| Filet | `filet_encre` en (40, 81, 180) | |
| Lignes futures | centrées, à y + 86, + 96 et + 106 | Place pour 3 lignes. Sur la maquette, elles sont en pâle (`#9A8462`) ; une fois réelles, les écrire à l'encre. |
| Retour à la taverne | `bouton` en (12, 136, 120, 16) | |
| Rejouer | `bouton_grand` en (160, 133, 88, 22) | |

Le panneau tient en 320 × 180 tel quel.
