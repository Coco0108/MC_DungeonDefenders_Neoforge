# Forge (inventaire du butin) : plan de découpe v6

Rendus de contrôle (× 1 et × 3) :
- `controle_forge_choisi` : un objet choisi, avec Équiper survolé ;
- `controle_forge_confirmer` : Détruire en second clic ;
- `controle_forge_combat` : actions grisées.

La Forge n'a qu'une texture propre : `forge/ornement_enclume.png` (22 × 13, coin haut droit de l'encart « Objet choisi »). Le reste vient de `choix_maps/` et de `commun/`.

## Disposition (écran de 400 × 225)

| Élément | Rectangle (x, y, l, h) | Pièce |
|---|---|---|
| Panneau | 4, 15, 392, 206 | `fond_bois` répété + `cadre_laiton`, ombre de 4 px |
| Onglets | actif (12, 4, 84, 18), inactifs tous les 86 px : (98, 2), (184, 2)… | `onglet_*`. Il reste de la place pour 3 onglets avant le titre. |
| Titre | 236, 3, 150, 18 | `ruban_titre`, « Forge — <héros> » centré en blanc, y = 7 |
| « Inventaire » | texte en (16, 27), or | |
| Compteur | 78, 26, 42, 12 | `touche`, « 37/100 » à l'encre, centré |
| Creux de la grille | 14, 39, 106, 86 | `creux` |
| Cases | (18 + 20 k, 43 + 20 r), 18 × 18, 5 × 4 | `case_objet_*` + liseré de rareté |
| Grille vide | 2 lignes d'aide centrées dans le creux, crème | |
| Flèches de page | (16, 128) et (108, 128) | `fleche_*` |
| « Page 1 / 5 » | centré x = 67, y = 133, crème | |
| Tri | 16, 149, 102, 16 | `bouton` |
| Filtre | 16, 169, 102, 16 | `bouton` |
| Encart « Arme équipée » | 128, 26, 256, 70 | `parchemin`, ombre de 3 px |
| Encart « Objet choisi » | 128, 100, 256, 70 | `parchemin` + `ornement_enclume` en (354, 106) |
| Dans un encart | titre (x + 10, y + 6), `filet_encre` (x + 10, y + 16, 236), case (x + 12, y + 22), nom (x + 36, y + 22), bonus sur 2 colonnes (x + 36 et x + 146, y + 33 et y + 43) | |
| Déséquiper | 300, 30, 72, 12 | `bouton` (petit) |
| « Réservée à : … » | (132, 174), `#E0604A` avec ombre | |
| Terminé | 16, 196, 102, 16 | `bouton` |
| Détruire | 204, 196, 88, 16 | `bouton_danger_*`, puis `bouton_danger_confirmer` pour « Confirmer ? » |
| Équiper | 298, 192, 86, 22 | `bouton_grand_*` |

**Couleurs sur le parchemin** (à l'encre, sans ombre) :
- texte `#3B2412` ;
- écart positif `#2E6A1E`, négatif `#9A2020` ;
- nom de l'objet dans une version foncée de sa rareté : rare `#1A6A8A`, légendaire `#8A5A00`, épique `#7A2A8A`, peu commun `#2E6A1E`, commun `#3B2412`.

**Noms longs** : jusqu'à 30 caractères (≈ 150 px), cela tient sur la ligne du nom (220 px utiles).

**Échelle d'interface 3** : l'écran tient tel quel, car 400 × 225 est la taille de référence de la v6.
