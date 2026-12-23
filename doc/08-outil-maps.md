# Outil de maps : faire apparaître, modifier, échanger

Pour les créateurs et les joueurs. Les commandes demandent les droits d'opérateur (en solo : triche activée).
Une map est un seul fichier `.nbt`, de n'importe quelle taille jusqu'à **384 × 255 × 384**.

## L'éditeur de maps (menu de départ)

À la connexion, quand on peut modéliser (opérateur, ou monde solo), un menu propose **Jouer** (on reste à la taverne) ou
**Modéliser des maps**. Ce second choix envoie dans le vide, à l'emplacement habituel des maps (x = 10000), en créatif,
avec un seul bloc : la **table du cartographe**. Clic droit sur la table, ou la touche **M**, ouvre l'atelier :

- **Prendre comme base** : pose la map choisie dans la liste, sans lancer de partie (phase Taverne : ni vague, ni monstre).
  Les maps de campagne (marquées ❖, packs `dungeon_defenders` et `dungeon_defenders_ambreval`) se reprennent comme base
  comme les autres.
- **Nouvelle map vide** : efface la map posée et ce qui est bâti dans 64 blocs autour de la table.
- **Enregistrer** : met à jour la map en cours. Refusé pour une map de campagne, aussi par `/dd_save_map`.
- **Enregistrer sous** : un nom libre devient `mes_maps:map/<nom>` (minuscules, chiffres, `_`). Un nom déjà pris demande
  confirmation et met l'ancienne version de côté (dossier `anciennes` du monde). Depuis le vide, tout ce qui est bâti dans
  64 blocs autour de la table devient la map ; elle est ensuite replacée, centrée, et « Enregistrer » la met à jour.
- **Retour à la taverne** : efface la map posée.

Une map a besoin d'un marqueur d'arrivée (`player_spawn`) et d'un bloc de configuration ; l'atelier prévient s'il manque
le marqueur. Pour une map plus grande que 64 blocs de rayon, partir d'une base ou de `/dd_map creer`.

## Faire apparaître une map

- Par le cristal (écran de choix), ou `/dd_map charger <pack:map/id>` (Tab propose les noms).
- La map est toujours posée au même endroit du monde ; la précédente est effacée. Les grandes maps figent le jeu
  quelques secondes.

## Modifier puis envoyer une map

1. La faire apparaître, la modifier en créatif.
2. `/dd_save_map` pour la garder dans son monde (facultatif pour exporter).
3. `/dd_map exporter` : écrit `dungeon_defenders_export/<pack>__<id>.nbt` dans le dossier du jeu. Cliquer sur le
   chemin affiché le copie. C'est ce fichier qu'on envoie.

L'export prend la map telle qu'elle est à l'écran, jusqu'à 10 blocs autour de sa boîte. Pas pendant un combat. Les
monstres et objets au sol ne sont pas gardés (tableaux, cadres, porte-armures et affichages, oui).

## Recevoir une map

1. Déposer le `.nbt` dans `dungeon_defenders_import/` (dossier du jeu ; créé par `/dd_map importer`).
2. `/dd_map importer` (tous les fichiers) ou `/dd_map importer <fichier>`.
3. Elle apparaît dans le choix des maps. Le nom du fichier donne son identifiant : `monpack__chateau.nbt` devient
   `monpack:map/chateau` ; sans `__`, le pack est `mes_maps`.

Importer sous le nom d'une map livrée avec le mod la remplace dans ce monde ; « Supprimer cette map » (bloc de
configuration) revient à la version livrée. Avant d'écraser une map du monde, son ancienne version est copiée dans
`<monde>/dungeon_defenders/anciennes/`.

Par sécurité, un fichier importé perd ses blocs de commande, de structure et de puzzle, ses générateurs de monstres
vanilla, ses entités hors décoration et les actions au clic de ses textes. Les spawners du mod sont gardés.

## Créer une nouvelle map

- **Depuis une construction faite n'importe où** : `/dd_map creer <pack:nom> <coin1> <coin2>`, les deux coins opposés
  de la boîte, inclus (`~ ~ ~` = là où l'on se trouve ; Tab propose le bloc visé).
- **Depuis une map posée** (par exemple un chemin vide de « À décorer ») : `/dd_map enregistrer_sous <pack:nom>`.
  Ensuite `/dd_save_map` met à jour cette nouvelle map.

Dans la boîte, prévoir un marqueur d'arrivée (`player_spawn`) et un bloc de configuration de map (nom affiché, ordre,
vagues, heure) ; pour une map à défendre, un cristal d'Eternia et des spawners. Ne pas construire à l'endroit où les
maps sont posées (autour de x = 10000, z = 0) : le chargement suivant l'efface.

Pour publier un lot de maps sous forme de mod : `/dd_export <pack>` (voir [04](04-guide-ajout-contenu.md)).

## Outils de construction : menus et manuel

Tout se fait sans commande :

- **B**, un clic droit en l'air avec la baguette, ou Maj + clic droit avec le pinceau : le menu des outils (onglets Sélection, Formes,
  Pinceau, Copier, Map). Les blocs se choisissent à l'image (quatre au plus, la molette règle les proportions).
- **Manuel du cartographe** (dans la trousse, ou bouton « Manuel ») : douze pages illustrées et animées.
- L'atelier des maps (**M**) a deux boutons sous son panneau : les outils et le manuel.
- Onglet Map : vérifier, tester, exporter, importer, et « Sélection → map » (ce que faisait `/dd_map creer`, aussi en solo sans triche).

Les boutons lancent les commandes ci-dessous, qui restent utilisables.

## Bibliothèque de morceaux

Onglet **Morceaux** du menu : « Enregistrer la sélection » garde une construction (`mes_maps:morceau/<nom>`, coffres et spawners
compris) ; « Poser où je vise » la remet dans n'importe quelle map, tournée ou en miroir, sans son air (Ctrl+Z l'annule, et la
sélection l'entoure ensuite). Commandes : `/dd_build morceau liste|enregistrer|poser|supprimer|exporter`.

**Morceaux de campagne** : bâtir, enregistrer, puis « Exporter » ; le fichier `dungeon_defenders_export/mes_maps__morceau_<nom>.nbt`
se copie dans `src/main/resources/data/dungeon_defenders/structure/morceau/<nom>.nbt`. Ils apparaissent alors avec ❖, non modifiables.

## Outils de construction (`/dd_build`)

Disponibles dans l'éditeur seulement (taverne, zone de l'éditeur, opérateur ou solo), jamais pendant une partie. Code : `build/`
(`BuildTools`, `BuildSession`, `BuildCommands`, `BuildWandItem`, `MapChecker`).

- **Sélection** : la *baguette du bâtisseur* (onglet de créatif de la taverne) : clic gauche = premier coin, clic droit = second ; ou
  `/dd_build pos1` et `pos2` (à ta position). Elle ne casse ni ne pose rien.
- **Blocs** : un nom (`stone`, `oak_stairs[facing=north]`) ou un mélange pondéré `70%grass_block,20%dirt,10%gravel`.
- `remplir <blocs>`, `vider`, `remplacer <bloc> <blocs>` : sur la sélection.
- `copier` puis `coller [90|180|270|miroir_x|miroir_z]` : le point de collage est ta position au moment de copier et de coller (l'air n'est pas collé).
- `symetrie x|z` : recopie la sélection retournée juste à côté d'elle (bâtir une moitié, obtenir l'autre).
- `sphere`, `sphere_creuse <rayon> <blocs>` et `cylindre`, `cylindre_creuse <rayon> <hauteur> <blocs>` : centrés sur toi, rayon 64 au plus.
- `annuler [n]`, `refaire [n]` : 30 opérations gardées par joueur, en mémoire (perdues à l'arrêt du serveur). Les contenus de coffres et autres
  données de blocs ne sont pas rétablis, seul l'état du bloc l'est.
- `verifier` : cherche le Cristal d'Eternia et les spawners, et un chemin **à pied** (une case de dénivelé vers le haut, trois vers le bas) de chaque
  spawner au cristal. Le chemin trouvé est tracé en particules. C'est un modèle simplifié : les tests de chemins des maps restent la référence.
- Plafond : un million de blocs par opération.

### Autres outils et test (2026-12-17)

- En entrant dans l'éditeur, les blocs utiles arrivent dans l'inventaire : baguette, pinceau, arrivée, spawner, cristal d'Eternia, configuration de map, coffre à mana, zone interdite.
- Le contour de la sélection s'affiche tant qu'on tient la baguette ou le pinceau ; **Ctrl+Z** / **Ctrl+Y** annulent et refont.
- `murs <blocs>` ; `ligne <blocs>` (d'un coin à l'autre) ; `chemin <largeur> <blocs>` (ligne épaisse de `2×largeur+1`).
- `empiler <n>` et `deplacer <n>` : dans la direction regardée (haut et bas compris) ; la sélection suit un déplacement.
- `habiller` : herbe, terre, pierre sur le relief de la sélection ; `lisser [passes]` : adoucit ce relief.
- `pinceau <rayon> <blocs>` puis clic droit avec le pinceau : une boule à l'endroit visé, jusqu'à 160 blocs (`air` pour creuser).
- **Tester** (bouton de l'atelier ou `/dd_build tester`) : enregistre la map et lance une partie dessus, en survie ; **M** ramène à la construction.
  Une base de campagne doit d'abord être enregistrée sous un autre nom.
- `verifier` signale aussi l'arrivée et le bloc de configuration manquants.
- `empiler`/`deplacer <n> [haut|bas|nord|sud|est|ouest]`, `enregistrer <nom>`, `exporter`, `importer`.
- `/dd_build aide` rappelle la liste.

**Limites de l'enregistrement** (2026-12-23) : « Enregistrer » prend la boîte de la map posée plus **64 blocs** tout autour (`MapInstance.EDIT_MARGIN`) ;
bâtie dans le vide, la zone fait 64 blocs de rayon autour de la table. Ce qui dépasse n'est pas gardé. Le bouton « Limites » de l'onglet Map affiche les deux
boîtes en jeu : la map posée (vert) et la zone d'enregistrement (orange). Le nettoyage (changer de base, nouvelle map, partie) vide la même zone, pour que les
restes d'une construction ne s'enregistrent pas dans la suivante. Les balayages sautent les sections vides (`AreaScan`), donc 64 blocs de marge ne coûtent presque rien.
Au-delà : `/dd_map creer <pack:nom> <coin1> <coin2>`.

## Versions de la map

Onglet Map → « Versions » (ou `/dd_build version liste|garder|restaurer <fichier>`). Une copie de la construction est gardée toutes les 5 minutes tant que
l'éditeur est ouvert avec un modélisateur connecté, à l'arrêt du serveur, avant tout ce qui l'efface (autre base, nouvelle map vide, quitter, lancer une partie, restaurer),
et à la demande. Rangées dans `<monde>/dungeon_defenders/versions/<map>/` (`_vide` pour une construction sans map), 30 au plus, jamais dans les maps :
une sauvegarde automatique n'écrase rien, et une base de campagne se sauvegarde aussi. Une copie identique à la précédente n'est pas gardée.
« Restaurer » garde d'abord l'état actuel (« avant un effacement »), puis réécrit la map. Une base de campagne, ou un travail fait dans le vide, est
restaurée dans une nouvelle map `mes_maps:map/<nom>_restauree` : la campagne n'est jamais touchée. Code : `MapVersions`, `MapEditor#restore`, `VersionsScreen`.

## Tableau des vagues

Onglet Map → « Tableau des vagues » (ou `/dd_build vagues`). Deux vues sur les spawners de la map (toute la zone d'enregistrement) :

- **Tableau** : une ligne par spawner, une colonne par vague ; chaque case donne le nombre d'ennemis réglé (« · » : inactif à cette vague). Deux totaux en bas : le
  total réglé, et celui « avec la difficulté » (celle de la partie : multiplicateur de difficulté et montée par vague, comme `resetForWave`). Un total à 0 est en rouge :
  une vague sans ennemi. Molette : lignes ; Maj + molette ou flèches : vagues. Infobulle sur une case : le détail par ennemi.
- **Plan** : la map vue de dessus (couleurs de carte du bloc le plus haut), les spawners numérotés en rouge, les cristaux en bleu. Les flèches du haut choisissent une
  vague : les spawners inactifs à cette vague passent en gris.

Un clic sur un spawner (ligne, case ou plan) ouvre sa configuration, où que soit le bloc : l'écran reçoit ses réglages du serveur, le client n'a pas besoin d'avoir le
bloc chargé. Le serveur accepte cette modification à distance pour un modélisateur en créatif dans la zone de l'éditeur (`MapEditor.canBuild`) ; sinon il faut être à portée du bloc.
**Nom du spawner** (24 caractères, champ `SpawnerName` du bloc, donc enregistré avec la map) : affiché dans le tableau, l'infobulle du plan et au-dessus du bloc en phase Construction.
Code : `WaveBoard` (serveur, lecture seule), `WaveBoardPayload`, `WaveBoardScreen`, `SpawnerConfigScreen`.

