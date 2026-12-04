# Héros : plan de découpe v6 (choix du héros et caractéristiques)

Les textures sont dans `assets/dungeon_defenders/textures/gui/heros/`.
Rendus de contrôle : `controle_heros_choix` et `controle_heros_caracteristiques` (× 1 et × 3).

| Texture | Taille | 9 parties (g, h, d, b) | Usage |
|---|---|---|---|
| `carte_heros_normal` | 106 × 28 | 5, 5, 7, 7 | Carte de héros 104 × 26 (+2 d'ombre) ; icône en (5, 5), nom en (26, 5), « actuel » en (26, 15). |
| `carte_heros_survol` | 106 × 28 | 5, 5, 7, 7 | Carte de héros 104 × 26 (+2 d'ombre) ; icône en (5, 5), nom en (26, 5), « actuel » en (26, 15). |
| `carte_heros_choisi` | 106 × 28 | 5, 5, 7, 7 | Carte de héros 104 × 26 (+2 d'ombre) ; icône en (5, 5), nom en (26, 5), « actuel » en (26, 15). |
| `portrait` | 36 × 36 | — | Portrait épinglé : icône × 2 (32 × 32) en (2, 2). |
| `fanion_classe_bleu` | 7 × 16 | — | Fanion de classe (bleu), pendu au bord droit de la carte du héros. |
| `fanion_classe_vert` | 7 × 16 | — | Fanion de classe (vert), pendu au bord droit de la carte du héros. |
| `fanion_classe_orange` | 7 × 16 | — | Fanion de classe (orange), pendu au bord droit de la carte du héros. |
| `fanion_classe_violet` | 7 × 16 | — | Fanion de classe (violet), pendu au bord droit de la carte du héros. |
| `fanion_classe_cyan` | 7 × 16 | — | Fanion de classe (cyan), pendu au bord droit de la carte du héros. |
| `fanion_classe_brun` | 7 × 16 | — | Fanion de classe (brun), pendu au bord droit de la carte du héros. |
| `bouton_plus_normal` | 20 × 20 | — | Bouton « + » 18 × 18 (+2 d'ombre) ; le + de laiton est peint. |
| `bouton_plus_survol` | 20 × 20 | — | Bouton « + » 18 × 18 (+2 d'ombre) ; le + de laiton est peint. |
| `bouton_plus_choisi` | 20 × 20 | — | Bouton « + » 18 × 18 (+2 d'ombre) ; le + de laiton est peint. |
| `bouton_plus_grise` | 20 × 20 | — | Bouton « + » 18 × 18 (+2 d'ombre) ; le + de laiton est peint. |
| `puce` | 5 × 5 | — | Puce de laiton 5 × 5, pour les listes à puces. |

**Couleurs de classe proposées** (fanions) :
- Écuyer : bleu ;
- Alchimiste : vert ;
- Ingénieur : orange ;
- Géomancien : violet.
Le cyan et le brun sont en réserve pour les héros 5 et 6.

## A. Choix du héros (400 × 225)

Le panneau en (4, 4, 392, 217) est fait de `fond_bois` et `cadre_laiton`. Le titre est sur `ruban_titre`, centré (140 de large), avec « Choisir un héros » en blanc.

| Élément | Position | Détail |
|---|---|---|
| Creux de la liste | `creux` en (14, 26, 126, 166) | « Héros » en or, centré à y = 30. |
| Carte i | `carte_heros_<état>` en (20, 42 + 30 i, 106, 28) | Jusqu'à 5 cartes visibles ; au-delà, faire défiler avec le rail de choix_maps. Icône en (x + 5, y + 5), nom en (x + 26, y + 5) (or si la carte est choisie, blanc au survol, crème sinon), « actuel » en `#9AF07A` en (x + 26, y + 15). Les états choisis sont décalés de 1 px vers le bas. |
| Fanion de classe | `fanion_classe_<couleur>` en (x + 97, y + 2) | |
| Carte choisie | en plus, `marqueur_pack` (choix_maps) en (16, y + 4) | |
| Fiche | `parchemin` en (148, 26, 238, 166), ombre de 3 px | Les positions ci-dessous sont relatives à la fiche. |
| Portrait | `portrait` en (12, 10), icône × 2 en (14, 12) | |
| Nom | (54, 12), encre ; fanion juste après le nom | |
| Arme | « Arme : … » en (54, 23), `#7A5634` | |
| Description | 3 lignes à partir de (12, 50), tous les 9 px, `#5A4030` | |
| Filet | `filet_encre` en (12, 79, l − 24) | |
| Tours | « Tours : » en (12, 86), puis 6 `case_objet` en (54 + 20 k, 83) | |
| Sorts | « Sorts : » en (12, 108) ; chaque sort : `puce` en (54, 110 + 10 k), texte en (62, 108 + 10 k) | |
| Annuler | `bouton` en (14, 198, 100, 16) | |
| Choisir | `bouton_grand` en (296, 195, 88, 22) | |

## B. Caractéristiques (panneau de 280 × 216, centré)

Les positions sont relatives au panneau.

| Élément | Position | Détail |
|---|---|---|
| En-tête | « Écuyer — niveau 4 » en (12, 12), crème ; « Points à répartir : 3 » aligné à droite (l − 12), en or (crème s'il n'en reste pas) | |
| Filet | `filet_bois` en (10, 24, l − 20) | |
| Rangée i | y = 30 + 36 i, hauteur 34 | Les rangées paires ont un fill noir à 15 % sur (8, y, l − 16, 34). |
| Nom | (14, y + 5), crème | |
| Effet | (14, y + 18), `#B8AC98` | |
| Jauge | `jauge_fond` puis `jauge_points` (commun) en (130, y + 5, 110, 11) | « 3 / 10 » centré, crème avec ombre. |
| Bouton + | `bouton_plus_<état>` en (l − 32, y + 5) | Grisé quand il n'y a pas de point ou que le maximum est atteint. |
| Tout reprendre | `bouton` en (12, h − 30, 110, 16) | Grisé en combat. |
| Terminé | `bouton_grand` en (l − 100, h − 33, 88, 22) | |

**Version compacte (320 × 180)** :
- **Caractéristiques** : réduire les rangées à 30 px.
- **Choix du héros** : passer la fiche à 190 de large, avec la description sur 4 lignes plus courtes, et les cartes à 96 de large.
Toutes les pièces sont en 9 parties : rien à repeindre.
