# Demande : refonte graphique de l'écran de choix des maps (plusieurs versions au choix)

- **type** : interface (textures d'écran, aucun modèle 3D)
- **mod** : atelier (passe par l'Atelier, déployé ensuite dans dungeon_defenders)
- **nom** : interface_choix_maps
- **description** :
  L'écran qui s'ouvre au clic droit sur le cristal de la taverne (`client/gui/screen/MapSelectionScreen.java`) est
  aujourd'hui fait de boutons Minecraft gris sur fond assombri. Corentin veut une **vraie interface de jeu**, dans
  l'esprit des menus de Dungeon Defenders : du fantasy « cartoon » chaleureux, avec des cadres épais en bois, en métal
  ou en pierre, des rivets, des gemmes, un parchemin ou un panneau, une grande lisibilité. Il faut **dessiner une
  interface originale** : on s'inspire de l'ambiance, on ne recopie aucun élément, logo, ornement ni texture du jeu.

  **Étape 1 : 3 ou 4 versions en maquette.** Chaque version est une image de l'écran complet, avec le texte écrit
  dedans, pour qu'on voie le résultat. Corentin en choisit une, éventuellement avec des retouches.
  Pistes, à ajuster si tu as mieux :
  1. **Table de guerre** : un grand panneau de bois sombre cerclé de fer, l'aperçu de la map épinglé comme une carte
     sur un parchemin, et des boutons de difficulté en écussons.
  2. **Grimoire du cristal** : un livre ouvert, la liste des packs sur la page de gauche, la map et la difficulté sur
     celle de droite, des coins en laiton et une gemme bleue de cristal Eternia sur le fermoir.
  3. **Portail de pierre** : un cadre de pierre taillée aux runes luisantes autour de l'aperçu, et des boutons comme
     des dalles gravées qui s'allument quand on les choisit.
  4. *(libre)* une version à ton idée, plus audacieuse.

  **Étape 2, après le choix** : les textures définitives de la version retenue, découpées comme indiqué plus bas, et
  une **fiche de direction artistique** (palette, matières, épaisseur des cadres, ombres, style des boutons et de leurs
  états), pour faire les prochaines interfaces dans le même style : Forge, roue des tours, spawner, fin de partie,
  choix du héros.

  **Ce que l'écran contient aujourd'hui** (à garder, la disposition peut changer) :
  - le **titre** « Choisir une map » ;
  - la colonne **Packs** : « Campagne », « Maps de test », des packs tiers. Le pack choisi est marqué. La liste défile
    à la molette s'il y en a plus de 6 ;
  - le **carrousel** : flèches gauche et droite, l'**aperçu de la map** (image 128 × 72, en 16:9, qui change selon la
    map), son **nom** dessous et sa **position** (« 2 / 5 ») ;
  - la **difficulté** : Facile, Normal, Difficile, une seule choisie à la fois ;
  - le bouton **Jouer**, grisé s'il n'y a aucune map ;
  - en créatif seulement, deux boutons en plus : **Supprimer cette map** (action dangereuse, en rouge) et **Prendre
    l'aperçu**. Chacun peut être grisé.

- **dimensions / contraintes** :
  - Les mesures sont en **pixels d'interface Minecraft**. L'écran doit tenir dans **400 × 225** au plus, c'est-à-dire
    1080p à l'échelle d'interface 3 (le jeu agrandit chaque texel). Prévoir aussi un affichage correct sur un écran
    plus petit.
  - **Pas de texte dans les textures définitives** : le jeu écrit les libellés avec sa police, pour les traductions.
    Les maquettes, elles, montrent le texte.
  - **Les boutons** ont 4 états : normal, survolé, choisi, grisé. Le bouton Supprimer a en plus une variante
    « danger ».
  - **Le découpage en 9 parties** : chaque cadre et chaque bouton qui doit s'étirer a des coins fixes et des bords qui
    se répètent. Donner la taille des coins dans la fiche.
  - L'aperçu de la map est **affiché par le jeu** (128 × 72, ou 192 × 108 s'il est agrandi) : il faut seulement son
    cadre.
  - Pour les textures définitives : 1 texel par pixel d'interface, en PNG avec transparence. Atlas en côtés puissance
    de deux, ou une image par élément, au choix.
  - Le rendu est peint, dans le même style que les séries de blocs taverne, puits et fonderie. Pas de bruit photo.

- **chemin cible dans le mod** :
  - Étape 1, les maquettes :
    ~/MC_DungeonDefenders_Neoforge/art/ui/choix_maps/maquettes/v1_<nom>.png (v2, v3…), en taille réelle 400 × 225 et
    agrandies × 3, avec une ligne de description par version dans
    ~/MC_DungeonDefenders_Neoforge/art/ui/choix_maps/maquettes/README.md
  - Étape 2, les textures définitives :
    ~/MC_DungeonDefenders_Neoforge/src/main/resources/assets/dungeon_defenders/textures/gui/choix_maps/*.png
    (fond, panneaux, cadre de l'aperçu, boutons et flèches dans leurs 4 états, marqueur de pack)
    avec le plan de découpe (nom de chaque texture, taille, marges de découpe en 9 parties, position dans l'écran) dans
    ~/MC_DungeonDefenders_Neoforge/art/ui/choix_maps/decoupe.md
  - La fiche de direction artistique :
    ~/MC_DungeonDefenders_Neoforge/art/ui/DIRECTION_ARTISTIQUE.md
    Je la reprendrai dans la doc du mod, et elle servira de référence aux prochaines demandes d'interface.
  Livraison sur la branche `atelier/modeles` comme d'habitude. Merci de **prévenir après l'étape 1** : Corentin choisit
  avant que tu peignes les textures définitives.
- **intégration de mon côté** : je redessine `MapSelectionScreen` avec ces textures (boutons dessinés à la main, mêmes
  actions, mêmes paquets réseau).
- **statut** : traitée — v6 « table de guerre en chêne » (boutons en bois plus foncé), textures 0fcb2e3 / fdaa74a, intégrée le 2026-11-29
