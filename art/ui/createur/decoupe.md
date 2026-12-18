# Écrans du créateur : plan de découpe v6

Une seule texture nouvelle, dans `assets/dungeon_defenders/textures/gui/createur/` ; le reste vient de `choix_maps/` et de `commun/`.
Rendus de contrôle : `controle_spawner`, `controle_config_map` et `controle_coffre_mana` (× 1 et × 3).

| Texture | Taille | 9 parties (g, h, d, b) | Usage |
|---|---|---|---|
| `bouton_retirer_normal` | 20 × 20 | — | Bouton carré de retrait 18 × 18 (+2 d'ombre), croix de laiton peinte. |
| `bouton_retirer_survol` | 20 × 20 | — | Bouton carré de retrait 18 × 18 (+2 d'ombre), croix de laiton peinte. |
| `bouton_retirer_choisi` | 20 × 20 | — | Bouton carré de retrait 18 × 18 (+2 d'ombre), croix de laiton peinte. |
| `bouton_retirer_grise` | 20 × 20 | — | Bouton carré de retrait 18 × 18 (+2 d'ombre), croix de laiton peinte. |

## Commun aux trois écrans

- **Panneau compact** : `fond_bois` répété + `cadre_laiton`, ombre de 4 px.
- **Titre** : `ruban_titre` (largeur du titre + 40), centré, à y − 7, qui chevauche le cadre. Titre blanc à y − 3.
- **Champ** :
  - libellé crème avec ombre en (x, y) ;
  - `champ_saisie_<état>` en (x, y + 10, l, 16) ;
  - valeur à l'encre `#3B2412`, sans ombre, en (x + 4, y + 14) ;
  - curseur : trait d'encre de 10 px.
  Il faut 28 px par rangée « libellé + champ ».

## A. Spawner : panneau de 300 × 213 (sur les rendus, en (50, 9)), positions relatives

| Élément | Position | Détail |
|---|---|---|
| Intervalle / Rayon | champs en (12, 16) et (156, 16), largeur 132 | |
| Première / Dernière vague | (12, 44) et (156, 44) | |
| Une vague sur | (12, 72) | |
| Filet | `filet_bois` en (10, 103, l − 20) | |
| « Ennemis » | (12, 108), or | |
| Liste | `creux` en (10, 118, l − 20, 70) ; lignes tous les 21 px à partir de y + 122 | 3 lignes visibles. Au-delà, défilement : `defilement_rail` et `_curseur` en (l − 16, 121, 4, 64). |
| Ligne d'ennemi | `bouton` du type en (14, y, 150, 16) ; nombre `champ_saisie` en (170, y + 1, 50, 16) ; `bouton_retirer_*` en (226, y − 1) | Le bouton de retrait est absent s'il ne reste qu'une ligne. |
| + Ajouter un ennemi | `bouton` en (12, 192, 130, 16) | |
| Valider | `bouton_grand` en (l − 100, 189, 88, 22) | |

## B. Configuration de la map : panneau de 248 × 180

| Élément | Position | |
|---|---|---|
| Nom de la map | champ en (12, 14), largeur l − 24 | |
| Ordre dans le pack / Nombre de vagues | (12, 42) et (130, 42), largeur 106 | |
| Multiplicateur de score | (12, 70), largeur 106 | |
| Heure de la map | (12, 98), largeur l − 24 | Avec 248 de large, le libellé long tient sur une ligne. |
| Filet | `filet_bois` en (10, 130) | |
| Annuler | `bouton` en (12, 152, 80, 16) | Proposition : le jeu n'a pas ce bouton aujourd'hui ; Échap suffit si on ne l'ajoute pas. |
| Valider | `bouton_grand` en (l − 100, 149, 88, 22) | |

## C. Coffre de mana : panneau de 160 × 84

- Champ « Quantité de mana » en (12, 16), largeur 136.
- `bouton_grand` « Valider » centré en (36, 50, 88, 22).
