# Demande : deux défauts d'affichage des blocs

> **Ouverte** (2026-12-03). Retours de Corentin en jeu : « certains blocs ont des textures qui s'overlap et font des
> bugs parce que le jeu ne sait pas laquelle afficher » et « certains escaliers ont des faces invisibles que lorsqu'ils
> sont posés dans un certain sens ».

Diagnostic reproductible : `python3 tools/verifier-faces.py` (dans le dépôt Dungeon Defenders, bibliothèque standard
seule). Il sort en erreur tant qu'un des deux défauts reste. Rien n'a été retouché côté Dungeon Defenders.

## 1. Faces superposées (scintillement)

194 modèles ont au moins deux éléments dont des faces sont dans le **même plan, tournées du même côté**, se recouvrent,
ne sont pas cachées par un troisième élément, et n'ont **pas les mêmes pixels**. Les cas les plus nombreux viennent des
formes rondes faites de boîtes croisées (cuves, tonneaux, vasques : `cuve_0` et `cuve_1`, même dessus et même dessous),
puis des cadres posés au ras d'une caisse, d'une platine ou d'une terre.

Correction attendue **à la source** (générateur ou convertisseur, pas modèle par modèle à la main) : pour chaque paire,
supprimer ou rogner la partie recouverte d'une des deux faces, ou la rentrer d'au moins 0,01. La forme de collision
n'a pas à changer.

## 2. `uvlock` sur des modèles à atlas (faces invisibles selon le sens)

`uvlock: true` fait tourner les UV autour du centre de la texture. C'est juste pour un modèle vanilla en tuiles
pleines, faux pour un modèle dessiné sur un atlas 32 × 32 en partie transparent : après rotation, les UV tombent dans le
vide et la face disparaît.

- **`puits_escalier`** (le seul escalier à géométrie propre) : orientations sud, ouest, nord et toutes les versions
  retournées. C'est le défaut vu par Corentin.
- Même cause sur les `*_garde_corps` et `*_portillon` des douze séries et sur `taverne_barriere` : liste exacte donnée
  par le script (27 états de bloc).

Correction attendue : pas d'`uvlock` dans les états de bloc qui pointent un modèle à atlas (la rotation emporte alors
les UV avec le modèle). Les douze autres escaliers (modèles vanilla, texture 16 × 16 opaque) ont des états de bloc
identiques à ceux de `oak_stairs` : si Corentin voit le défaut sur l'un d'eux, ce sera une autre cause.

## Modèles par ordre de gêne

```
194 modèle(s) avec des faces superposées qui scintillent (paires, px² visibles) :
  communs_baquet_lessive : 6 paire(s), 600 px²
  puits_treuil : 30 paire(s), 464 px²
  jardins_massif_blanc : 12 paire(s), 444 px²
  jardins_massif_jaune : 12 paire(s), 444 px²
  jardins_massif_mauve : 12 paire(s), 444 px²
  jardins_massif_rouge : 12 paire(s), 444 px²
  jardins_fontaine_centre : 6 paire(s), 406 px²
  remparts_caisse : 2 paire(s), 392 px²
  armurerie_tonneau_fleches : 22 paire(s), 376 px²
  alchimie_cuve_verre : 11 paire(s), 366 px²
  fonderie_creuset : 21 paire(s), 331 px²
  fonderie_creuset_verse : 15 paire(s), 329 px²
  fonderie_conduit_coude : 28 paire(s), 328 px²
  alchimie_tonneau_reactifs : 8 paire(s), 322 px²
  communs_tonneau : 8 paire(s), 322 px²
  fleches_tonneau : 8 paire(s), 322 px²
  remparts_tonneau : 8 paire(s), 322 px²
  taverne_cheminee : 23 paire(s), 306 px²
  armurerie_meule : 8 paire(s), 297 px²
  remparts_toit_tour : 5 paire(s), 288 px²
  remparts_baliste : 15 paire(s), 238 px²
  jardins_topiaire_boule : 13 paire(s), 184 px²
  trone_tas_pieces : 26 paire(s), 173 px²
  sommet_colonne_tronc : 7 paire(s), 168 px²
  jardins_vasque_fleurie : 8 paire(s), 166 px²
  fonderie_baquet : 10 paire(s), 164 px²
  communs_panier_legumes : 4 paire(s), 162 px²
  fonderie_fourneau_cuve : 2 paire(s), 157 px²
  jardins_fontaine_angle : 7 paire(s), 151 px²
  communs_billot : 6 paire(s), 145 px²
  jardins_haie_dessus : 5 paire(s), 142 px²
  alchimie_bonbonne : 6 paire(s), 141 px²
  armurerie_cible : 6 paire(s), 138 px²
  fleches_caisse_poulie : 1 paire(s), 128 px²
  armurerie_enclume : 6 paire(s), 120 px²
  fonderie_conduit : 10 paire(s), 114 px²
  fonderie_wagonnet : 32 paire(s), 107 px²
  alchimie_tuyau_coude : 15 paire(s), 105 px²
  communs_balai_seaux : 13 paire(s), 103 px²
  alchimie_chaudron : 9 paire(s), 102 px²
  puits_brasero : 11 paire(s), 96 px²
  sommet_crane_dragon : 14 paire(s), 92 px²
  sommet_brasero_antique : 7 paire(s), 91 px²
  cour_vase : 17 paire(s), 90 px²
  jardins_topiaire_spirale : 6 paire(s), 88 px²
  jardins_fontaine_bord : 4 paire(s), 81 px²
  alchimie_mortier : 10 paire(s), 80 px²
  communs_marmite : 8 paire(s), 74 px²
  communs_four_pain : 10 paire(s), 72 px²
  taverne_tonneau_couche_2 : 9 paire(s), 72 px²
  fonderie_seaux_scories : 16 paire(s), 68 px²
  communs_etagere_vaisselle : 30 paire(s), 65 px²
  alchimie_cornue : 22 paire(s), 64 px²
  trone_statue_roi_haut : 13 paire(s), 63 px²
  trone_armure_garde : 11 paire(s), 62 px²
  remparts_hourd : 11 paire(s), 61 px²
  fonderie_enclume : 3 paire(s), 59 px²
  puits_cocon : 12 paire(s), 59 px²
  taverne_tabouret : 3 paire(s), 59 px²
  trone_vase_or : 14 paire(s), 58 px²
  armurerie_brasero : 7 paire(s), 57 px²
  jardins_brasero : 7 paire(s), 57 px²
  remparts_brasero : 7 paire(s), 57 px²
  trone_brasero_or : 7 paire(s), 57 px²
  alchimie_tuyau : 6 paire(s), 56 px²
  dd_coffre_mana : 8 paire(s), 56 px²
  sommet_baliste : 13 paire(s), 54 px²
  fleches_vasque_vent : 7 paire(s), 50 px²
  fonderie_brasero : 7 paire(s), 49 px²
  puits_etai : 6 paire(s), 45 px²
  taverne_bougies : 7 paire(s), 43 px²
  remparts_chaudron_huile : 4 paire(s), 42 px²
  alchimie_bec_flamme : 13 paire(s), 40 px²
  armurerie_coffre_armes : 4 paire(s), 39 px²
  taverne_tonneau_couche : 7 paire(s), 38 px²
  taverne_tonneau_couche_3 : 7 paire(s), 38 px²
  alchimie_alambic : 7 paire(s), 36 px²
  trone_trone : 8 paire(s), 34 px²
  armurerie_ratelier_lances : 12 paire(s), 28 px²
  jardins_pergola_toit : 17 paire(s), 26 px²
  fonderie_engrenage : 19 paire(s), 24 px²
  puits_corde_seau : 7 paire(s), 24 px²
  puits_etai_tete : 3 paire(s), 23 px²
  cour_garde_corps_inventaire : 2 paire(s), 22 px²
  cour_rideau : 4 paire(s), 22 px²
  fleches_garde_corps_inventaire : 2 paire(s), 22 px²
  jardins_garde_corps_inventaire : 2 paire(s), 22 px²
  sommet_garde_corps_inventaire : 2 paire(s), 22 px²
  trone_vitrail : 4 paire(s), 22 px²
  taverne_volets : 10 paire(s), 21 px²
  communs_coffre_bois : 2 paire(s), 20 px²
  mage_coffre_ferre : 2 paire(s), 20 px²
  remparts_cloche_alarme : 6 paire(s), 20 px²
  taverne_fenetre : 6 paire(s), 20 px²
  trone_coffre_tresor : 4 paire(s), 20 px²
  jardins_pergola_poteau : 2 paire(s), 17 px²
  taverne_lustre : 14 paire(s), 17 px²
  alchimie_bobine_base : 3 paire(s), 16 px²
  alchimie_bobine_haut : 3 paire(s), 16 px²
  armurerie_ratelier_epees : 6 paire(s), 16 px²
  puits_portillon_ouvert : 16 paire(s), 16 px²
  puits_portillon_ouvert_mur : 16 paire(s), 16 px²
  fonderie_chenal_fin : 4 paire(s), 15 px²
  communs_herse : 7 paire(s), 14 px²
  jardins_herse : 7 paire(s), 14 px²
  jardins_rosier_grimpant : 19 paire(s), 14 px²
  mage_carte_ciel : 2 paire(s), 14 px²
  puits_tonneau_brise : 4 paire(s), 14 px²
  sommet_carreaux_baliste : 9 paire(s), 14 px²
  alchimie_poutre : 1 paire(s), 12 px²
  armurerie_poutre : 1 paire(s), 12 px²
  communs_poutre : 1 paire(s), 12 px²
  cour_poutre : 1 paire(s), 12 px²
  fleches_poutre : 1 paire(s), 12 px²
  fonderie_garde_corps_inventaire : 5 paire(s), 12 px²
  fonderie_grille_sol : 12 paire(s), 12 px²
  jardins_poutre : 1 paire(s), 12 px²
  mage_poutre : 1 paire(s), 12 px²
  remparts_poutre : 1 paire(s), 12 px²
  sommet_poutre : 1 paire(s), 12 px²
  trone_poutre : 1 paire(s), 12 px²
  sommet_statue_gardien_haut : 4 paire(s), 11 px²
  trone_statue_roi : 3 paire(s), 11 px²
  communs_braises_foyer : 3 paire(s), 10 px²
  cour_chaise_haute : 2 paire(s), 10 px²
  fonderie_lustre : 4 paire(s), 10 px²
  puits_lustre : 42 paire(s), 10 px²
  communs_sacs_farine : 1 paire(s), 9 px²
  fleches_mur_fenetre : 6 paire(s), 9 px²
  fonderie_garde_corps_poteau : 3 paire(s), 9 px²
  remparts_lanterne_poteau : 1 paire(s), 9 px²
  sommet_lanterne_runique : 4 paire(s), 9 px²
  armurerie_support_armure : 7 paire(s), 8 px²
  puits_portillon : 8 paire(s), 8 px²
  puits_portillon_mur : 8 paire(s), 8 px²
  puits_chaines_mur : 20 paire(s), 7 px²
  sommet_os_geant : 1 paire(s), 7 px²
  armurerie_caisse_fleches : 25 paire(s), 6 px²
  communs_table_cuisine : 2 paire(s), 6 px²
  fonderie_fourneau_bas : 2 paire(s), 6 px²
  fonderie_ratelier_outils : 5 paire(s), 6 px²
  sommet_tas_gravats : 1 paire(s), 6 px²
  cour_ecusson : 1 paire(s), 5 px²
  fonderie_ratelier_armes : 3 paire(s), 5 px²
  jardins_statue_haut : 2 paire(s), 5 px²
  puits_squelette_assis : 9 paire(s), 5 px²
  sommet_nid_angle : 5 paire(s), 5 px²
  communs_evier_pierre : 3 paire(s), 4 px²
  remparts_ratelier_carreaux : 2 paire(s), 4 px²
  remparts_tente_garde : 4 paire(s), 4 px²
  taverne_table_ronde : 4 paire(s), 4 px²
  taverne_torche_murale : 2 paire(s), 4 px²
  trone_etendard : 3 paire(s), 4 px²
  alchimie_console : 1 paire(s), 3 px²
  alchimie_passerelle_rambarde : 2 paire(s), 3 px²
  armurerie_console : 1 paire(s), 3 px²
  armurerie_passerelle_rambarde : 2 paire(s), 3 px²
  communs_casseroles : 4 paire(s), 3 px²
  communs_console : 1 paire(s), 3 px²
  communs_passerelle_rambarde : 2 paire(s), 3 px²
  cour_console : 1 paire(s), 3 px²
  cour_passerelle_rambarde : 2 paire(s), 3 px²
  fleches_console : 1 paire(s), 3 px²
  fleches_passerelle_rambarde : 2 paire(s), 3 px²
  fonderie_console : 8 paire(s), 3 px²
  fonderie_tas_charbon : 4 paire(s), 3 px²
  jardins_console : 1 paire(s), 3 px²
  jardins_passerelle_rambarde : 2 paire(s), 3 px²
  mage_console : 1 paire(s), 3 px²
  mage_passerelle_rambarde : 2 paire(s), 3 px²
  remparts_console : 1 paire(s), 3 px²
  remparts_passerelle_rambarde : 2 paire(s), 3 px²
  sommet_console : 1 paire(s), 3 px²
  sommet_passerelle_rambarde : 2 paire(s), 3 px²
  trone_console : 1 paire(s), 3 px²
  trone_passerelle_rambarde : 2 paire(s), 3 px²
  alchimie_table_travail : 2 paire(s), 2 px²
  cour_lustre_cristal : 4 paire(s), 2 px²
  cour_rideau_bas : 2 paire(s), 2 px²
  fleches_banniere_vent_bas : 1 paire(s), 2 px²
  fleches_cloche : 1 paire(s), 2 px²
  fonderie_lanterne_cage : 2 paire(s), 2 px²
  fonderie_palan : 4 paire(s), 2 px²
  fonderie_soufflet : 1 paire(s), 2 px²
  mage_bougies : 1 paire(s), 2 px²
  mage_globe_celeste : 1 paire(s), 2 px²
  puits_ossements : 2 paire(s), 2 px²
  remparts_etendard : 3 paire(s), 2 px²
  taverne_etagere_3 : 1 paire(s), 2 px²
  taverne_foyer : 2 paire(s), 2 px²
  fleches_cage_oiseaux : 1 paire(s), 1 px²
  fleches_nuage_2 : 1 paire(s), 1 px²
  fonderie_banniere : 2 paire(s), 1 px²
  trone_couronne_coussin : 2 paire(s), 1 px²

27 état(s) de bloc avec uvlock sur un modèle à atlas (faces invisibles selon l'orientation) :
  alchimie_garde_corps, alchimie_portillon, armurerie_garde_corps, armurerie_portillon, communs_garde_corps, communs_portillon, cour_garde_corps, cour_portillon, fleches_garde_corps, fleches_portillon, fonderie_garde_corps, fonderie_portillon, jardins_garde_corps, jardins_portillon, mage_garde_corps, mage_portillon, puits_escalier, puits_garde_corps, puits_portillon, remparts_garde_corps, remparts_portillon, sommet_garde_corps, sommet_portillon, taverne_barriere, taverne_portillon, trone_garde_corps, trone_portillon
```
