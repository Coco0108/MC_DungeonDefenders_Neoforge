# Roue des tours : plan de découpe v6

Les textures sont dans `assets/dungeon_defenders/textures/gui/roue_tours/`. Elles se dessinent **telles quelles** (pas de découpe en 9 parties), sauf `pastille_cout`.
Il n'y a pas de panneau : le monde reste visible derrière.

Rendus de contrôle sur deux décors de jeu factices, l'un clair (prairie) et l'autre sombre (caverne à lave) :
- `controle_roue_{clair,sombre}_{survol,repos}` (× 1 et × 3) ;
- `controle_roue_9_tours` : 9 médaillons, sans chevauchement à un rayon de 64.

| Texture | Taille | 9 parties (g, h, d, b) | Usage |
|---|---|---|---|
| `medaillon_normal` | 30 × 30 | — | Médaillon au repos (rayon 15), centré sur sa position. |
| `medaillon_survol` | 34 × 34 | — | Survolé (rayon 17 avec le cercle d'or). |
| `medaillon_grise` | 30 × 30 | — | Trop cher : voilé de sombre ; voiler aussi l'icône (fill noir 50 %). |
| `medaillon_centre` | 48 × 48 | — | Centre (rayon 24), gemme d'Eternia en haut. |
| `pastille_numero` | 9 × 9 | — | Numéro de touche, en haut à gauche du médaillon ; chiffre à l'encre. |
| `pastille_cout` | 16 × 10 | 3, 2, 3, 3 | Plaque du coût sous le médaillon (sombre, lisible sur tout décor) ; chiffre bleu mana ou rouge. |
| `anneau_fond` | 140 × 140 | — | Anneau discret (rayon 64), semi-transparent, centré à l'écran, à dessiner avant les médaillons. |

## Disposition (centre de l'anneau = centre de l'écran ; sur les rendus, il est décalé à x = 140 pour laisser la place à la fiche)

| Élément | Position | Remarque |
|---|---|---|
| `anneau_fond` | coin en (cx − 70, cy − 70) | À dessiner en premier. |
| Médaillon i (sur n) | centre en (cx + 64 cos a, cy + 64 sin a), avec a = −90° + i·360°/n | `medaillon_normal` ou `_grise` (30 × 30) en (x − 15, y − 15) ; `medaillon_survol` (34 × 34) en (x − 17, y − 17). |
| Icône de la tour | (x − 8, y − 8) | Pour « trop cher », assombrir l'icône aussi (fill noir 50 % sur 16 × 16). |
| `pastille_numero` | (x − r − 1, y − r − 1), r = 15 ou 17 | Chiffre à l'encre `#3B2412`, sans ombre, en (x − r + 1, y − r). |
| `pastille_cout` | largeur = largeur du texte + 6, en (x − l/2, y + r − 1, l, 10) | Coût centré à y + r, bleu mana `#6FB8FF` s'il est payable, `#FF5A4A` sinon (avec ombre). |
| `medaillon_centre` | (cx − 24, cy − 24) | Sans survol : mana disponible en `#6FB8FF` à cy − 6, « mana » en crème à cy + 4. Avec survol : icône × 2 en (cx − 16, cy − 16). |
| Titre | « Choisir une tour », centré à cy − 98, blanc avec ombre | |
| Indice | centré à cy + 95, crème avec ombre | Sans survol seulement. |
| Fiche de la tour survolée | `parchemin` de 172 × 104 (110 de large sur un écran étroit), à droite de l'anneau (x = cx + 82), ombre de 3 px | Contenu ci-dessous. |

**Contenu de la fiche**, à l'encre et sans ombre :
- nom en (x + 10, y + 7), en `#3B2412` ;
- coût en (x + 10, y + 18), en `#1A4A8A` (« Gratuite à la Taverne » en `#2E6A1E`) ;
- description de 1 à 3 lignes à partir de y + 30, tous les 9 px, en `#5A4030` ;
- `filet_encre` sous la description ;
- chiffres sur 2 colonnes de 80 px, tous les 10 px.
La hauteur de la fiche suit le contenu : le parchemin est en 9 parties, avec un minimum de 24 px.

**Lisibilité.** Tous les textes posés sur le monde ont une ombre. Les coûts sont posés sur `pastille_cout`, une plaque sombre à 85 %, ce qui les rend lisibles sur la neige comme sur la lave.
