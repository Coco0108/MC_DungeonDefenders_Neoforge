# Fiches en jeu : plan de découpe v6

Les textures sont dans `assets/dungeon_defenders/textures/gui/fiches/`. J'ai choisi le **parchemin** : il est opaque, cerclé de laiton, et reste lisible sur tout décor.
Rendus de contrôle : `controle_fiches_{clair,sombre}` (× 1 et × 3), sur des décors factices.
Sur le rendu clair, les deux fiches sont montrées ensemble pour la revue ; en jeu, elles apparaissent séparément.

| Texture | Taille | 9 parties (g, h, d, b) | Usage |
|---|---|---|---|
| `fiche` | 24 × 24 | 6, 6, 6, 6 | Petit parchemin cerclé de laiton, opaque. |
| `fiche_titre` | 24 × 40 | 6, 17, 6, 6 | Même fiche avec un bandeau de chêne sombre de 12 px (titre en or, avec ombre, à y + 4). |
| `lisere_rarete` | 16 × 16 | 4, 4, 4, 4 | Liseré blanc à teinter par le code (couleur de rareté), posé sur la fiche, 2 px à l'extérieur. |

## Fiche de la tour regardée

C'est un rectangle de 170 × (70 à 110) en (viseur x + 14, viseur y − 60), en `fiche_titre`, avec une ombre de 2 px (fill noir à 45 %).

| Élément | Position (relative à la fiche) | Détail |
|---|---|---|
| Nom | (7, 4) | Or `#FFD86B`, avec ombre, sur le bandeau de chêne. |
| « Niv. 2 » | (7, 20) | Encre `#3B2412`, sans ombre. |
| Pastilles | `pastille_pleine` ou `_vide` (commun), en (42 + 7 k, 21) | Jusqu'à 5. |
| Jauge de PV | `jauge_fond` (7, 31, l − 14, 10), puis `jauge_vie` ou `jauge_vie_basse` coupée | « PV : 140 / 200 » centré, crème avec ombre, y + 32. |
| Chiffres | 2 colonnes, à x = 7 et x = 87, à partir de y = 46, tous les 10 px | Encre, sans ombre. |
| Filet | `filet_encre` en (7, hauteur − 36) | Seulement si une amélioration est possible. |
| Amélioration | `touche` (commun) de 11 × 12, puis « Améliorer : 60 mana » en `#1A4A8A` (« gratuit » en `#2E6A1E`) | |

## Butin au sol

C'est un rectangle de largeur max(150, largeur du nom + 40) et de hauteur 50 à 84, centré sous le viseur (y + 18), en `fiche`.

- **Liseré de rareté** : `lisere_rarete` en (x − 2, y − 2, l + 4, h + 4), teinté par le code avec la couleur de rareté du jeu (`setColor`) ; le blanc est pour un objet commun. Il entoure toute la fiche et reste visible.
- Case de l'arme en (7, 7) : `case_objet_normal` + icône + `case_objet_rarete_*` (commun).
- Nom en (30, 8), dans la couleur de rareté foncée (voir `interface_forge/decoupe.md`), et « Réservée à : … » en (30, 17), en `#9A2020`.
- Bonus à partir de y = 30, tous les 10 px. L'écart suit le bonus, en `#2E6A1E` ou `#9A2020`.
- `filet_encre`, puis les touches E et F (`touche` de 11 × 12), avec « Ranger » et « Équiper » à l'encre, tous les 70 px.
