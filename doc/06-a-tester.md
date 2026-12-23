# 6. À tester en jeu

Ce fichier liste ce qui a été écrit et compile, mais **jamais lancé en jeu** : le
développement s'est fait dans un environnement sans affichage (`./gradlew compileJava`
passe, mais `./gradlew runClient` n'a pas pu être vérifié visuellement). Coche au fur et à
mesure, et signale ici ce qui casse pour que ça reste une référence à jour.

Le monde/point de spawn, le cristal de la taverne, l'aller-retour vers une map, le vote
"prêt" et les dégâts du Cristal d'Eternia en combat, les spawners (gameplay, écran de config,
aperçu de composition), le squelette archer, le Spike Blockade, le Harpoon Turret, le système
de priorité IA, la victoire/défaite, la roue de sélection des tours, tout le HUD (positionnement
+ comportement dynamique du mana et de la vie : baguettes de test, dégâts, persistance à la
reconnexion, spawn d'un nouveau joueur) ont été **testés en jeu le 2026-08-23** (bugs trouvés
au passage listés dans
[05-etat-et-problemes-connus.md](05-etat-et-problemes-connus.md#corrections-trouvées-lors-des-tests-en-jeu-du-2026-08-23),
tous corrigés) — leurs checklists ont été retirées d'ici, voir "Une fois testé" en bas de
fichier.

Lancer le client de dev :

```bash
./gradlew runClient
```

## Ambreval, mécaniques des monstres (2026-12-08, branche `feature/campagne-ambreval`)

Les quatre monstres sont déployés (2026-12-08) avec leurs JSON d'ennemi (XP 15, 5, 25, 300 ; rangs 20 à 23), sans
sons. Le Scarabée joue `spawn` à son arrivée, puis `idle2`/`walk2` (élytres ouverts) après sa transition. Le lot
`ambre_*` (59 blocs) est arrivé avec.
Gametest `ambreval_freeze_and_extra_enemies` pas lancé.

- [ ] Chrysalide : éclot au bout de 20 s en 3 Phalènes, le compteur de vague les attend, la vague se termine.
- [ ] Résinier figé : se détourne vers une tour à 6 blocs, la fige 8 s (coque d'ambre visible, la tour ne tire plus),
      reprend sa route ; mort, sa flaque ralentit les monstres et pas les joueurs.
- [ ] Scarabée : barre de boss, crachat qui ralentit les tours, appel de Chrysalides, sous 50 % transition puis bonds
      sur son chemin sans passer les murs ; la barre disparaît à sa mort.
- [ ] Ambre coulant (`amber_flow`) : texture animée, sans danger.
- [ ] **Les cinq maps d'Ambreval** (onglet « Ambreval », livrées le 2026-12-08) : 01 La Lisière (5 vagues), 02 Les
      Saignées (5), 03 Le Pressoir (6), 04 Le Bois des Figés (6), 05 Le Cœur de l'Arbre-Mère (7, boss seul à la vague 7
      par la porte est). À voir : l'équilibre (14 à 34 monstres à la dernière vague), les éclosions comptées dans le
      total, le boss qui passe les marches de sa route (85 blocs, une marche tous les dix blocs). Gametests
      `map_paths_ambreval_0N` ajoutés, pas lancés.
- [ ] Les six tours de la Résinière avec leurs modèles de l'Atelier : geste d'attaque, visée de la tête de la Presse,
      `repousse` de la Bouture quand elle sauve une tour.
- [ ] **Tenue de héros** : en choisissant un héros, le joueur porte quatre pièces à son dessin (textures de Modèles), et un autre
      joueur les voit. Changer de héros change la couleur ; impossible de les enlever (clic dans l'inventaire, touche
      de jet) ; elles restent après la mort. Gametest `hero_weapons` étendu, pas lancé.
- [ ] **Surbrillance des zones interdites** : en mode pose, les cases « interdit de construire » (marqueur invisible)
      apparaissent en rouge sur leur face haute dans 20 blocs, et disparaissent en quittant le mode. À voir : lisibilité
      sur une grande zone, et le coût (balayage toutes les 10 ticks, 1 500 cases affichées au plus).
- [ ] **Portraits et icônes** (`client/gui/HeroArt`) : sans image, l'écran de choix et la barre de sorts montrent les objets
      d'avant ; la liste des sorts de l'écran de choix a maintenant une icône à gauche de chaque nom. Quand les images
      arriveront (portraits 32 × 32 `textures/gui/hero/<id>.png`, icônes 16 × 16 `textures/gui/ability/<id>.png`), les
      voir apparaître en rouvrant l'écran.
- [ ] **Cartes vues de dessus** dans l'écran de choix des maps (58 maps) : carré centré dans le cadre, fond sombre sur les
      côtés, lisibilité des routes jaunes ; une map enregistrée en jeu garde sa capture 16:9.
      d'avant ; la liste des sorts de l'écran de choix a maintenant une icône à gauche de chaque nom. Images livrées le
      2026-12-14 : vérifier les cinq portraits (écran de choix) et les douze icônes (écran de choix et barre de sorts).
- [ ] **Éditeur de maps** (2026-12-14, `doc/08-outil-maps.md`) : à la connexion, menu « Jouer / Modéliser des maps » (opérateur
      ou monde solo) ; « Modéliser » amène dans le vide, en créatif, à côté de la table du cartographe ; clic droit sur la
      table ou M ouvre l'atelier. À essayer : prendre une map de campagne comme base ; « Enregistrer » refusé dessus ;
      « Enregistrer sous » un nom, puis « Enregistrer » qui met à jour ; repartir du vide, bâtir, enregistrer sous (la
      map est replacée centrée) ; remplacer un nom existant (confirmation) ; retour à la taverne. Gametest
      `map_editor_rules` pas lancé. Le menu apparaît à chaque connexion (pas de « ne plus afficher » pour l'instant).
      d'avant ; la liste des sorts de l'écran de choix a maintenant une icône à gauche de chaque nom. Quand les images
      arriveront (portraits 32 × 32 `textures/gui/hero/<id>.png`, icônes 16 × 16 `textures/gui/ability/<id>.png`), les
      voir apparaître en rouvrant l'écran.
- [ ] **Cartes vues de dessus** dans l'écran de choix des maps (58 maps) : carré centré dans le cadre, fond sombre sur les
      côtés, lisibilité des routes jaunes ; une map enregistrée en jeu garde sa capture 16:9.
- [ ] Texte d'introduction dans le chat à l'arrivée sur une map d'Ambreval (et rien sur une map sans texte).
- [ ] La Résinière dans l'écran de choix (cinquième carte), sa gouge (vrai modèle de Modèles ; 3 coups figent 1 s).
- [ ] Ses tours (modèles provisoires) : Gouttière qui grandit puis se vide à la vague suivante, Lanterne (contour sur
      les Chrysalides), Ruche derrière un mur, Presse sur le monstre de tête, Racine-piège, Bouture qui sauve une tour
      une fois par vague. Gametest `resiniere_towers` pas lancé.
- [ ] Coulée d'ambre (cône figé 3 s, pas le boss) ; Mue (les monstres frappent la carapace, elle part en Vitesse II,
      la carapace se brise au relâchement ou après 5 s). La carapace a son vrai modèle, translucide : vérifier qu'elle est bien vue en transparence et non opaque.

## Décors sans chemin, onglet « À tracer » (2026-12-08)

- [ ] `decor_01` Le Hameau des Trois Chemins (72 × 47 × 64, série communs) : place sur une butte pour le cristal,
      trois rues depuis trois portes dans la falaise. Tracer les chemins, poser cristal, spawners et coffres, puis
      `/dd_save_map`. Contrôle des fichiers bon ; gametests (liste `DECORS`) pas lancés.
- [ ] `decor_02` Les Terrasses du Belvédère (88 × 47 × 80, série jardins, 4 portes, eau enfermée).
- [ ] `decor_03` Les Forges du Val-Suie (104 × 51 × 88, série fonderie, 4 portes).
- [ ] `decor_04` Le Fort de la Passe (120 × 52 × 104) et `decor_05` Le Collège des Hauts-Astres (136 × 61 × 120) ; sur la branche `feature/campagne-ambreval`.

## Cinq chemins nus de plus (2026-12-08)

- [ ] `chemin_13` Les Lacets (89 × 23 × 87), `chemin_14` La Chaussée (109 × 22 × 83), `chemin_15` Le Carrefour
      (113 × 22 × 95), `chemin_16` Le Chemin de Ronde (119 × 21 × 99), `chemin_17` Les Gorges (129 × 24 × 103, raccourci
      bas) dans « À décorer » : jouables, et effectifs (74 à 94 monstres à la dernière vague) pas trop lourds.
      Contrôle des fichiers bon ; gametests (ajoutés à `CHEMINS`) pas lancés.

## Outil de maps `/dd_map` (2026-12-04)

Mode d'emploi : [08-outil-maps.md](08-outil-maps.md). Compile ; ni le test `map_share_import` ni les commandes n'ont
été lancés.

- [ ] Charger un lieu, poser quelques blocs, `/dd_map exporter` : le fichier apparaît, le clic copie le chemin.
- [ ] Déposer ce fichier sous un autre nom dans `dungeon_defenders_import/`, `/dd_map importer` : la map est dans le
      choix des maps et se pose à l'identique (eau, décorations, arrivée, nom).
- [ ] `/dd_map creer essai:cabane` sur une construction de plus de 48 blocs, puis la charger.
- [ ] `/dd_map enregistrer_sous essai:copie` depuis un chemin vide, modifier, `/dd_save_map`.
- [ ] `/dd_save_map` : n'enregistre plus l'air (fichiers plus petits) ; la map rechargée est inchangée.
- [ ] Temps d'export des plus grands lieux.

## Les cristaux de mana (`ManaCrystalEntity`)

Premier `Entity` custom du mod (jusqu'ici, uniquement des `Block`/`BlockEntity`) — jamais
vérifié visuellement, y compris le tout premier ramassage "hors inventaire" (comme l'XP
vanilla) et la toute première fois que le mana remonte en jeu.

- [ ] Tuer un zombie ou un squelette (spawner ou `/summon`) : un petit objet flottant doit
      apparaître à l'endroit de sa mort (visuellement une orbe verte/jaune — c'est le renderer
      vanilla de l'XP réutilisé tel quel, pas encore de couleur "mana" dédiée, comportement
      attendu). Il doit **flotter/bobiner** comme une vraie orbe d'XP, pas rester figé au sol.
- [ ] S'approcher du cristal flottant : il doit se **magnétiser** vers le joueur (accélérer
      dans sa direction) à mesure qu'on s'approche, comme une orbe d'XP vanilla.
- [ ] Marcher dessus : le cristal disparaît (son + petite animation de ramassage), le mana du
      joueur augmente de **5** (HUD mana à droite + message système), sans qu'aucun item
      n'apparaisse dans l'inventaire/la hotbar — c'est le point le plus important de cette
      section : vérifie que `playerTouch` donne bien du mana et pas de l'XP vanilla.
- [ ] Vérifier que le joueur ne gagne **aucune XP/niveau vanilla** en tuant un monstre du mod
      (regarder la barre d'XP vanilla — masquée, donc regarder plutôt l'absence de son de
      "level up" et l'attribut `experience` custom du joueur qui ne doit PAS bouger avec ça) —
      vérifie que `ModEvents.onExperienceDrop` annule bien le drop d'XP vanilla.
- [ ] Ramasser un cristal alors que le mana est déjà à 100/100 : le mana doit **rester à
      100**, pas dépasser (`Math.min(MAX_MANA, ...)`), et le cristal doit quand même disparaître
      (pas de "refus" de ramassage).
- [ ] Tuer plusieurs monstres proches les uns des autres : leurs cristaux doivent **fusionner**
      en un seul (comportement hérité d'`ExperienceOrb`, `count` cumulé) — ramasser ce cristal
      fusionné doit donner le mana correspondant au nombre de monstres tués (5 × count), pas
      juste 5.
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `ManaCrystalEntity`,
      `ModEntities`, ou `ModEvents.onExperienceDrop`.

> Le remboursement de mana à la casse d'une tour se teste désormais via la **touche dédiée de
> suppression**, pas la pioche — voir la section "La suppression de tour" plus bas.
> `ModEvents.onTowerBreak` (l'ancien remboursement au clic-pioche de cette branche) a été
> retiré dans cette fusion locale de test : il serait devenu exploitable une fois combiné à
> "Casser un bloc est désactivé" (voir 05-etat-et-problemes-connus.md).

## Expérience, score et niveau (`ModEvents.awardExperienceAndScore`/`grantExperience`)

Nouveau (2026-08-27), jamais vérifié visuellement. Branché juste après le drop de cristal de
mana dans `onMonsterDeath` — même monstre tué, deux effets à vérifier en même temps.

- [ ] Tuer un zombie : le HUD **Score** (bas centre) augmente de **10**, et le HUD
      **Expérience** (barre verte bas gauche) augmente aussi de **10**.
- [ ] Tuer un squelette : les deux augmentent de **15** cette fois (zombie et squelette n'ont
      pas la même valeur, vérifie le champ `xp_value` des JSON d'ennemis).
- [ ] **En multijoueur (2 joueurs ou plus)** : tuer un monstre donne bien l'XP à **tous les
      joueurs présents** en même temps, pas seulement à celui qui a porté le coup — décidé
      volontairement, à vérifier que ce n'est pas juste un seul joueur qui progresse.
- [ ] Faire monter l'expérience jusqu'à 100 (plusieurs kills) : au palier, la barre d'XP
      revient à une valeur basse (pas juste bloquée à 100), le HUD **Nom - niv X** passe au
      niveau supérieur, et un message système "Niveau supérieur !" apparaît **au joueur
      concerné seulement**.
- [ ] Faire un très gros kill d'un coup (si possible, ou vérifier par relecture) ne devrait pas
      être nécessaire pour ce test — mais si l'XP dépasse 200 en un seul kill, vérifier que le
      niveau peut monter de 2 d'un coup (boucle `while`, pas juste un `if`).
- [ ] Aller jusqu'à la victoire ou la défaite (ou utiliser le harnais de test) : le **Score**
      revient à **0** au redémarrage de la partie (`PhaseTransitions.resetGameState`), mais le
      **Niveau** et l'**Expérience** du joueur restent inchangés (ils sont censés persister
      au-delà d'une carte).
- [ ] Se déconnecter/reconnecter après avoir gagné de l'expérience/un niveau : les deux valeurs
      sont bien conservées (persistance de l'attachment joueur).
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `awardExperienceAndScore`,
      `grantExperience` ou `EnemyRegistry.xpValueFor`.

## Gain de score flottant, avec sa source (`ScoreGainOverlay`, `ScoreGainPayload`)

Nouveau (2026-08-27), jamais vérifié visuellement. Refait une fois pour passer d'un simple
"+X" deviné côté client à un vrai paquet réseau portant la source — les deux versions sont à
vérifier ensemble ici (le mécanisme a changé, le résultat visible attendu aussi).

- [ ] Tuer un monstre : un "+10 Ennemi tué" (zombie) ou "+15 Ennemi tué" (squelette) apparaît en
      bas à **droite** de l'écran (pas au même endroit que le Score en bas centre), monte
      doucement puis s'estompe en environ 1,5 seconde.
- [ ] L'œuf d'invocation correspondant (zombie ou squelette) apparaît à gauche du texte, bien
      centré verticalement dessus, ni minuscule ni énorme (16px, comme dans la hotbar).
- [ ] L'œuf **disparaît d'un coup** avec le popup à la fin des 1,5 secondes (pas de fondu
      progressif sur l'icône, contrairement au texte qui s'estompe bien lui) — comportement
      attendu, pas un bug (voir doc/05).
- [ ] Tuer plusieurs monstres à quelques instants d'écart : chaque kill affiche son propre
      popup (pas un seul cumulé) — cette fois, ça doit être vrai **même pour des kills
      quasi simultanés** (contrairement à l'ancienne version basée sur la sync d'attachment,
      chaque `grantScore` envoie désormais son propre paquet).
- [ ] Se connecter en cours de partie (score déjà > 0, ex. rejoindre après quelques kills) :
      **aucun** popup ne doit apparaître au premier affichage du HUD (plus aucun mécanisme de
      "diff" qui pourrait en générer un par erreur).
- [ ] Aller jusqu'à la victoire/défaite : le score revient à 0 (voir section précédente) sans
      qu'un popup n'apparaisse à ce moment-là (`resetGameState` ne passe pas par `grantScore`).
- [ ] **En multijoueur** : chaque joueur présent reçoit bien son propre popup au même kill (le
      paquet est envoyé à tous les joueurs de la `Level`, comme l'XP).
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `ScoreGainOverlay`,
      `ScoreGainPayload` ou `handleScoreGain`.

## Config CLIENT — options d'affichage HUD (`ClientDisplayConfig`)

Nouveau (2026-08-27), jamais vérifié visuellement.

- [ ] Au premier lancement, un fichier `config/dungeon_defenders-client.toml` apparaît, avec
      `showScoreGainPopup=true` dedans.
- [ ] Menu Mods > Dungeon Defenders > Config : un écran distinct "HUD Display"/"Affichage
      (HUD)" apparaît (en plus de celui déjà existant pour la config de gameplay), avec une
      case à cocher "Show score gain popup"/"Afficher le popup de gain de score".
- [ ] Décocher l'option, valider : tuer un monstre n'affiche plus le popup "+X" en bas à
      droite — le reste du HUD (Score en bas centre, HUD général) continue de fonctionner
      normalement.
- [ ] Recocher l'option : le popup réapparaît au kill suivant.
- [ ] L'option ne touche que **ce client** : en multijoueur, un autre joueur qui n'a pas
      décoché la sienne continue de voir ses propres popups normalement.
- [ ] Modifier directement `showScoreGainPopup=false` dans le fichier `.toml` (jeu fermé) puis
      relancer : l'option décochée dans l'écran de config reflète bien la valeur du fichier.
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `ClientDisplayConfig`.

## Contour de sélection masqué sur les tours et cristaux (`BlockOutlineClientEvents`)

Nouveau (2026-08-30), jamais vérifié visuellement. Le risque principal n'est pas que le contour
reste affiché, c'est qu'il **emporte le ciblage avec lui** — d'où les points d'interaction
ci-dessous, à vérifier au moins autant que le rendu.

- [ ] Viser une tour posée (n'importe laquelle : Spike/Bouncer/Slice N Dice Blockade, Harpoon/
      Bowling Ball/Mortar Turret) : **aucun contour noir**, à aucune hauteur de visée.
- [ ] Viser le Cristal d'Eternia, puis le cristal de la taverne : **aucun contour noir** non
      plus (le cristal d'Eternia en avait un de 3 blocs de haut, très visible).
- [ ] Viser un bloc quelconque à côté (terrain, coffre de mana) : le contour noir **est toujours
      là** — seuls les tours et cristaux sont concernés. (Le bloc de spawn joueur n'a lui de
      contour qu'en créatif, pour une autre raison — voir sa propre section.)
- [ ] Clic droit sur le Cristal d'Eternia en Construction : le vote « prêt » fonctionne toujours
      (message de progression) — c'est la preuve que le ciblage n'a pas été cassé.
- [ ] Clic droit sur le cristal de la taverne : `MapSelectionScreen` s'ouvre toujours.
- [ ] Mode suppression de tour (`X`) : le contour **orange** apparaît toujours sur la tour visée
      (et devrait être plus lisible qu'avant, sans la boîte noire par-dessus), et le clic gauche
      retire bien la tour.
- [ ] En créatif, casser une tour/un cristal reste possible (viser + clic gauche maintenu) même
      sans contour — un peu moins confortable, à confirmer que c'est acceptable en usage réel.
- [ ] La barre de vie des tours (`TowerHealthBarRenderer`) s'affiche toujours normalement.
- [ ] Option `showTowerBlockOutline` : présente et **décochée par défaut** dans Menu Mods >
      Dungeon Defenders > Config > "Affichage (HUD)". La cocher fait **revenir** le contour noir
      sur les tours et cristaux (comportement d'avant), la décocher le fait repartir.
- [ ] Sur le serveur dédié : le comportement est le même, et un autre joueur qui n'a pas touché
      à son option voit la même chose (config purement locale, rien de synchronisé).
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `BlockOutlineClientEvents`.

## Repérage des blocs marqueurs en créatif (`MarkerOverlayClientEvents`)

Nouveau (2026-09-06), jamais vérifié en jeu — demandé pendant le premier test de la pile
maps/taverne, faute de moyen de retrouver les blocs marqueurs (spawn joueur, zone interdite,
config de map, support de mannequin, spawner) une fois posés, tous invisibles.

- [ ] En créatif, poser un exemplaire de chacun des 5 marqueurs (spawn joueur, zone interdite,
      config de map, support de mannequin, spawner), s'éloigner d'une quinzaine de blocs :
      chacun affiche un **contour coloré** (une couleur différente par type) et son **nom
      au-dessus**, sans avoir à viser précisément.
- [ ] Se cacher derrière un mur plein face à un marqueur (toujours à moins de ~16 blocs) :
      **l'étiquette de nom reste lisible à travers le mur**, seul le contour disparaît (il n'est
      pas conçu pour traverser les murs, seulement l'étiquette).
- [ ] S'éloigner de plus de 16 blocs (`SCAN_RADIUS`, valeur de test) : contour et étiquette
      disparaissent. Se rapprocher : ils réapparaissent dans la seconde qui suit (`SCAN_INTERVAL_TICKS`
      = 1 scan/seconde), pas besoin de bouger pour déclencher le rafraîchissement.
- [ ] Passer en survie (ou en mode aventure/spectateur) : **plus aucun contour ni étiquette**,
      même à côté d'un marqueur — c'est un outil d'édition, pas un élément de jeu.
- [ ] Poser plusieurs marqueurs du même type à proximité : chacun a bien son propre contour et
      sa propre étiquette, pas de fusion ni de doublon.
- [ ] **Le point le plus incertain** : coût du scan périodique. Avec plusieurs marqueurs et un
      monde chargé autour, vérifier qu'il n'y a **aucune saccade perceptible** une fois par
      seconde (le scan n'a jamais été profilé) — sinon réduire `SCAN_RADIUS` ou espacer
      `SCAN_INTERVAL_TICKS`.
- [ ] Redémarrer le serveur/recharger le monde pendant qu'un contour est affiché : pas de crash,
      pas d'étiquette "fantôme" qui reste affichée sur un marqueur qui n'existe plus.
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `MarkerOverlayClientEvents`.

**Corrigé au passage (2026-09-06)** : l'item en main de `player_spawn`, `no_build_zone`,
`map_config` et `training_dummy` affichait une texture cassée violet/noir. Cause réelle : ces
quatre blocs n'avaient qu'un modèle d'item à l'ancien format (`models/item/<nom>.json`, plus lu
par cette version du jeu), pas le nouveau (`assets/dungeon_defenders/items/<nom>.json`) déjà
utilisé par le reste du mod (spawner, tours...). Les quatre affichent maintenant leur texture
placeholder (hay block, béton rouge, table de cartographie, lodestone) en main, comme dans
l'onglet créatif.

- [ ] Prendre chacun de ces 4 items en main/inventaire : texture placeholder correcte, plus de
      violet/noir.

## Le plan plein écran de la zone actuelle (`client/MapOverlay*.java`)

Nouveau (2026-09-07), jamais vérifié en jeu — essai explicitement expérimental, demandé pendant
que le joueur reconstruit la taverne. Touche par défaut : `Tab`, maintenue.

- [ ] La liste des joueurs vanilla (normalement affichée en maintenant Tab) **n'apparaît plus du
      tout**, même en multijoueur avec plusieurs joueurs connectés — `key.playerList` a été
      libérée au démarrage du client (`DungeonDefendersModClient#onClientSetup`) puisque Tab
      n'affiche désormais que notre plan.
- [ ] Aller dans Options > Contrôles > Touches : "Liste des joueurs" apparaît **non liée**
      ("Aucune"/"Non attribuée"), pas sur Tab.

Dans la Taverne :

- [ ] Maintenir `Tab` : un fond sombre plein écran apparaît, avec un rectangle centré aux
      proportions de la taverne actuelle (repli 9x9 si aucune structure sauvegardée, ou les
      vraies dimensions une fois la structure livrée).
- [ ] Un point apparaît à ta position, dans une couleur distincte (vert par défaut).
- [ ] Le cristal de la taverne apparaît comme un marqueur carré doré, à peu près à sa vraie
      position dans le rectangle par rapport à toi.
- [ ] Relâcher `Tab` : tout disparaît immédiatement.

Dans une map (Construction ou Combat) :

- [ ] Même chose, rectangle aux proportions de la map en cours (pas de la taverne) — vérifier
      que ça change bien de forme/taille par rapport à la taverne si les deux ont des
      dimensions différentes.
- [ ] Le Cristal d'Eternia apparaît comme marqueur, pas le cristal de la taverne.
- [ ] Avec un deuxième joueur connecté : **deux points distincts**, le tien dans ta couleur
      "joueur local", l'autre dans une couleur de la palette — vérifier qu'ils bougent bien en
      temps réel quand chacun se déplace, et qu'ils restent dans les limites du rectangle même
      près des bords de la zone.
- [ ] Se reconnecter (le deuxième joueur) : sa couleur reste la **même** qu'avant (déterministe
      par UUID, pas par ordre de connexion).

Cas transverses :

- [ ] **Le point le plus incertain** : le scan périodique du cristal (une fois par seconde
      pendant que `Tab` est maintenu) ne doit provoquer **aucune saccade perceptible**, même sur
      une grande map — jamais profilé, zone potentiellement grande contrairement au scan des
      marqueurs d'édition (rayon fixe de 16, lui, déjà mesuré comme négligeable).
- [ ] Maintenir `Tab` juste après un chargement du monde/une téléportation (avant que le serveur
      ait eu le temps de synchroniser la taille) : pas de crash, l'overlay ne s'affiche
      simplement pas tant que la taille n'est pas connue (repli `sizeX/sizeZ <= 0`).
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `MapOverlay`, `MapOverlayState`
      ou `MapOverlayClientEvents`.

## Le reste du roster de l'Écuyer (Bouncer Blockade, Bowling Ball Turret)

(Bouncer/Slice N Dice Blockade, Bowling Ball/Mortar Turret) — design discuté et validé avec le
joueur avant d'être codé, voir 02-gameplay.md pour le détail. **Trois tours de test effectués
(2026-08-29)** : Slice N Dice confirmée sans souci dès le premier ; Mortar Turret confirmée
bonne au troisième, après deux passes de correction (flèche → explosion trop grosse →
explosion réduite) ; Bowling Ball corrigée en une passe (tir horizontal), pas resignalée depuis.
Sections retirées d'ici une fois confirmées. **Seul le Bouncer reste actif** : sens du
knockback corrigé, puis force ajustée deux fois (1.6F trop faible dans le mauvais sens → trop
fort une fois corrigé → 0.8F). Le Harpoon Turret et le Spike Blockade, eux, ont déjà été testés
bien avant ce roster (voir l'intro de ce fichier) : c'est en reconstruisant leur base commune
(`AbstractTurretBlockEntity`) pour ce roster que deux bugs déjà corrigés dans cette branche
(cooldown de tir, origine de la flèche) ont été retrouvés puis réappliqués sans régression —
pas la peine de re-tester le Harpoon Turret pour ça. Poser chaque tour via la roue (section
dédiée plus bas).

### Bouncer Blockade

**Troisième passe de correction (2026-08-29)** : le sens du vecteur (les monstres étaient
attirés au lieu d'être repoussés) a été corrigé au tour précédent. Une fois ce sens validé
comme correct, la force à 1.6F s'est avérée trop forte — remise à **0.8F** (sa valeur
d'origine). Le joueur a aussi demandé si le Bouncer avait une "vitesse d'attaque" : oui, déjà —
`contactDamageIntervalTicks` (10 ticks/0,5s) est le même cooldown par monstre que les dégâts,
partagé, pas une repousse à chaque tick.

- [ ] Un monstre au contact est visiblement repoussé **loin** du blockade (pas attiré vers lui).
- [ ] Avec la force revenue à 0.8F, le monstre doit être poussé de façon nette mais pas
      excessive — ni un tremblement imperceptible (le souci d'origine), ni une projection
      disproportionnée (le souci de 1.6F). Si le réglage ne convient toujours pas, la valeur
      est probablement à affiner encore (voir `KNOCKBACK_STRENGTH` dans
      `BouncerBlockadeBlockEntity`).
- [ ] Un monstre déjà repoussé et qui revient au contact n'est repoussé à nouveau qu'après le
      cooldown (10 ticks/0,5s), pas immédiatement en boucle — vérifie la "vitesse d'attaque"
      partagée avec les dégâts.
- [ ] Un monstre au contact perd aussi des PV (1 toutes les 10 ticks), en plus d'être repoussé.
- [ ] Un monstre juste hors de portée de contact (au-delà d'1 bloc) n'est ni endommagé ni
      repoussé.
- [ ] Plusieurs monstres au contact en même temps : chacun est repoussé indépendamment.

### Bowling Ball Turret

Le tir à l'horizontale (corrigé au deuxième tour, ne partait plus vers le ciel) n'a pas été
resignalé comme cassé depuis — reste à confirmer explicitement, les points suivants n'ont
jamais été spécifiquement cochés.

- [ ] Un seul zombie dans le cône : la boule (visuellement une flèche, voir limite assumée en
      02-gameplay.md) part à l'horizontale, sans monter vers le ciel, et le touche (~5 dégâts).
- [ ] **Point le plus important** : plusieurs zombies alignés les uns derrière les autres dans
      le cône — la boule doit blesser **chacun d'entre eux** en continuant sa trajectoire après
      le premier impact, pas s'arrêter au premier touché. C'est la mécanique centrale demandée
      par le joueur.
- [ ] La boule finit par disparaître (`MAX_BALL_DISTANCE`) si elle ne touche personne, pas de
      projectile qui vole indéfiniment.
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `BowlingBallEntity` (notamment
      autour de l'enchantement de Perforation appliqué à la fausse arme au moment du tir).


## HUD vanilla masqué, faim et hotbar désactivées

- [ ] La faim (icônes en bas à droite), l'expérience (barre verte + niveau) et la hotbar
      (barre d'objets tout en bas) ont **disparu** de l'écran.
- [ ] La faim ne baisse **jamais**, même en sprintant/sautant/minant en continu longtemps —
      vérifie `ModEvents.onPlayerTick`, qui la repousse au maximum à chaque tick serveur.
- [ ] Les touches 1-9 et la molette (hors inventaire/coffre) ne **changent plus rien** :
      l'objet en main reste le même, comportement inverse du point précédent (avant ce
      changement, la hotbar tournait encore en arrière-plan malgré l'affichage masqué) —
      vérifie `DungeonDefendersModClient#onClientTickPre`/`onMouseScroll`.
- [ ] Les touches 1-9/la molette fonctionnent normalement dans un écran (inventaire créatif,
      coffre...) — la neutralisation ne doit s'appliquer qu'en jeu, hors écran.
- [ ] La barre d'armure (si équipée) : vérifier si elle s'affiche seule, à une position
      bizarre, maintenant que la hotbar en dessous d'elle est vide (comportement attendu mais
      pas encore vérifié visuellement).

## Clic droit sur le Cristal d'Eternia en Combat

Le harnais de test qui infligeait 10 dégâts au clic droit en Combat a été retiré.

- [ ] Clic droit sur le cristal pendant le Combat : ne fait plus rien (pas de message, pas de
      dégâts) — seuls les monstres l'endommagent désormais.
- [ ] Le vote "prêt" (clic droit en Construction) fonctionne toujours normalement.

## Hitbox anti-escalade des tours (Spike Blockade, Harpoon Turret)

`getCollisionShape`/`getShape` passés de 1 à 1,5 bloc de haut sur les deux blocs, pour empêcher
les monstres de sauter dessus — jamais vérifié visuellement.

- [ ] Poser un Spike Blockade sur le chemin d'un monstre : il doit s'arrêter et attaquer le
      blockade au lieu de sauter dessus pour continuer vers le cristal.
- [ ] Même vérification avec un Harpoon Turret.
- [ ] Le joueur lui-même ne doit plus pouvoir sauter sur une tour d'un simple saut (nécessite
      un bloc adjacent ou un saut assisté pour y monter) — comportement attendu, pas un bug.
- [ ] Vérifier que le contour de sélection (regarder la tour) correspond bien à la nouvelle
      hauteur de 1,5 bloc, pas à l'ancien cube plein.

## Icônes du spawner (`SpawnerBlockEntityRenderer`)

Chaque ligne de détail de l'aperçu de composition affiche maintenant l'œuf d'invocation de
l'ennemi à côté du texte (`ItemStackRenderState`/`ItemModelResolver`, réutilisé tel quel côté
rendu) — première fois que ce mod dessine un item en 3D dans le monde en dehors d'une main de
joueur, jamais vérifié visuellement. Taille/écart (`ICON_SIZE`/`ICON_GAP` dans
`SpawnerBlockEntityRenderer`) sont une première estimation à l'aveugle, sans doute à retoucher.

- [ ] En phase Construction, regarder un spawner configuré : chaque ligne de détail affiche
      bien un œuf (zombie ou squelette selon l'entrée) à gauche du texte, ni minuscule ni
      énorme, sans chevaucher le texte.
- [ ] L'icône est correctement centrée verticalement sur sa ligne de texte.
- [ ] Contrairement au texte (visible à travers les murs), l'icône est bloquée par les murs —
      comportement attendu (limite connue, voir doc/05), à confirmer que ça ne rend pas
      illisible (texte visible sans son icône à travers un mur).
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `ItemModelResolver`/
      `ItemStackRenderState` dans `SpawnerBlockEntityRenderer`.

## Barre de vie du cristal animée (`EterniaCrystalBlockEntityRenderer`)

Avant : la barre sautait instantanément d'un palier de PV à l'autre. Maintenant : glisse vers
la nouvelle valeur en 300 ms (comme les barres de boss vanilla) — jamais vu en jeu.

- [ ] Endommager le cristal (monstre ou spawner) : la barre glisse visiblement vers la
      nouvelle valeur au lieu de sauter d'un coup.
- [ ] Enchaîner deux coups rapprochés (avant la fin de l'animation du premier) : la barre se
      redirige en douceur vers la nouvelle cible, sans à-coup ni saut en arrière.
- [ ] Rejoindre/quitter la zone du cristal (le sortir puis le rentrer dans le champ de la
      caméra) : pas d'erreur, pas de comportement bizarre au premier affichage.

## Barre de vie des tours (`TowerHealthBarRenderer`)

Générique à toute catégorie de tour (Spike Blockade, Harpoon Turret), cachée à PV pleins et
au-delà de 16 blocs de la caméra — jamais vue en jeu.

- [ ] Une tour à PV pleins n'affiche **aucune** barre.
- [ ] Endommager une tour (monstre) : une barre apparaît au-dessus, glisse vers la nouvelle
      valeur (comme le cristal), et disparaît si on s'éloigne à plus de 16 blocs environ.
- [ ] Plusieurs tours endommagées en même temps : chacune affiche sa propre barre
      indépendamment (pas de confusion entre tours proches l'une de l'autre).
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `TowerHealthBarRenderer`.

## Barre de vie des monstres (`MobHealthBarRenderer`)

Même principe que la barre des tours (endommagé + à portée de 16 blocs). **Corrigée le
2026-08-26** : la première version (un `RenderLayer` branché via `EntityRenderersEvent.
AddLayers`) soumettait bien la géométrie, mais dans le mauvais repère de pose (celui, local, du
modèle de l'entité) — invisible en pratique, sans aucune exception dans les logs. Remplacée par
un handler sur `RenderLivingEvent.Post` (bus de jeu), le même repère que le nametag vanilla —
voir [02-gameplay.md](02-gameplay.md#la-barre-de-vie-des-monstres--entitymobhealthbarrendererjava)
pour le détail. Le mécanisme de transit de la vie (`RegisterRenderStateModifiersEvent`/
`ContextKey`) n'a pas changé, il n'a jamais été le problème.

- [ ] Un zombie/squelette à PV pleins n'affiche **aucune** barre.
- [ ] Endommager un zombie/squelette (sans le tuer) : une barre apparaît au-dessus de sa tête,
      le suit quand il bouge, glisse vers la nouvelle valeur, disparaît à plus de 16 blocs.
- [ ] Plusieurs monstres endommagés proches les uns des autres : chacun garde sa propre barre
      (pas de confusion/écrasement entre eux).
- [ ] Aucun crash/erreur au chargement du mod ni à l'apparition d'un premier monstre.
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `MobHealthBarRenderer`,
      `RegisterRenderStateModifiersEvent` ou `RenderLivingEvent`.

## Config (`Config.java`, `config/dungeon_defenders-common.toml`)

Config réellement enregistrée pour la première fois ce mod (avant : spec d'exemple jamais
branchée) — jamais vérifié visuellement.

- [ ] Le fichier `config/dungeon_defenders-common.toml` apparaît après un premier lancement,
      avec `defaultHealth`, `damagePerHit`, `searchRange` dedans (valeurs par défaut 100/5/16).
- [ ] Modifier une valeur (ex. `defaultHealth=50`) puis relancer : le Cristal d'Eternia
      démarre bien avec ce nouveau maximum (barre de vie pleine dès la pose).
- [ ] L'écran de config du mod (menu Mods > Dungeon Defenders > Config) s'ouvre sans erreur et
      affiche bien les 3 options (au lieu de l'ancien contenu d'exemple du template).

## Le coffre de mana (`ManaChestBlock`, `ManaChestBlockEntity`)

Nouveau meuble de map (comme le Cristal d'Eternia/le Spawner) : donne du mana au clic droit en
survie, une fois par vague, configurable en créatif — jamais vérifié visuellement.

- [ ] Prendre `mana_chest` dans l'onglet créatif, le poser en Construction.
- [ ] **En créatif**, clic droit dessus : ouvre l'écran de configuration (un seul champ,
      "Quantité de mana", pré-rempli à 25). Changer la valeur, valider, refermer et
      recliquer : la nouvelle valeur doit être là (bien appliquée et resynchronisée), pas
      revenue à 25.
- [ ] **En survie**, clic droit : donne bien la quantité configurée de mana (message + HUD),
      une seule fois — dans **n'importe quelle phase** (2026-08-26 : la restriction
      "Construction uniquement" a été retirée, tester Construction **et** Combat).
- [ ] Les blocs collés au coffre (murs, sol) gardent **toutes leurs faces visibles** (plus de trou/transparence autour du coffre).
- [ ] **Après ouverture, le coffre doit disparaître** (invisible) et devenir traversable — le
      point le plus important de cette section : vérifie `OPENED`/`getRenderShape`/`getShape`/
      `getCollisionShape` dans `ManaChestBlock`. Essayer de re-cliquer à l'endroit où il était :
      ne doit plus rien cibler (le clic doit traverser, pas afficher "coffre vide").
- [ ] **Priorité (signalé cassé le 2026-08-26, cause non trouvée en relisant le code)** : passer
      en Combat puis revenir en Construction (nouvelle vague) : le coffre doit **réapparaître**
      (visible, solide) et s'ouvrir à nouveau une fois — vérifie `ManaChestBlock#respawnAll`
      appelé par `PhaseTransitions#enterBuild`. Si ça casse encore, tester séparément : via le
      harnais de test du spawner (shift + clic droit, changement de phase manuel) **et** via la
      fin de vague automatique (tuer tous les monstres) — noter lequel des deux (ou les deux)
      ne fait pas réapparaître le coffre, ça aiderait à resserrer le diagnostic.
- [ ] Plusieurs coffres sur la même map : ouvrir l'un ne doit pas faire disparaître les autres,
      et tous doivent réapparaître à la vague suivante (pas seulement le premier du registre).
- [ ] Mana déjà à 100/100 : le coffre s'ouvre quand même (marqué comme utilisé pour la vague),
      mais le mana ne dépasse pas 100 — l'excédent est pour l'instant simplement perdu (pas de
      drop au sol, voir 05-etat-et-problemes-connus.md, en attente de PR #12).
- [ ] Un son de coffre qui s'ouvre doit se faire entendre à l'ouverture réussie.
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `ManaChestBlock`,
      `ManaChestBlockEntity`, `ManaChestConfigScreen`/`Menu`/`Payload`.

## Le spawner n'est plus jamais un obstacle physique (`SpawnerBlock`)

Nouveau (2026-08-25), par-dessus le gameplay du spawner déjà testé et confirmé le 2026-08-23 —
voir [02-gameplay.md](02-gameplay.md#jamais-un-obstacle-physique--getshapegetcollisionshapegetrendershape).
Jamais vérifié visuellement dans ce nouvel état.

- [ ] **En créatif**, le spawner reste **invisible** (pas de modèle de bloc affiché), mais en
      visant précisément l'endroit où il est posé, un **contour de sélection** doit apparaître
      (comme n'importe quel bloc ciblé) — c'est ce contour qui permet de le retrouver/cliquer.
- [ ] **En créatif**, marcher à travers l'endroit où il est posé : **aucune collision**, on
      traverse comme si rien n'était là.
- [ ] **En survie**, viser précisément l'endroit où il est posé : **aucun contour**
      n'apparaît, le clic droit ne fait strictement rien (ni message, ni interaction) — le bloc
      doit être **totalement introuvable** en survie, contrairement à avant où un message
      "créatif uniquement" s'affichait encore.
- [ ] Faire spawn un monstre par-dessus/à côté d'un spawner (créatif ou survie) : le monstre ne
      doit **jamais rester coincé/bloqué** par le bloc du spawner en essayant de se déplacer.
- [ ] Poser un spawner **sans configurer de rayon** (0 par défaut), passer en Combat : les
      monstres doivent apparaître normalement, **debout sur le vrai sol de la map**, pas en
      train de tomber dans le vide — c'est le point le plus important de cette section
      (`findSafeSpawnPos` spawn maintenant à `pos` directement, plus au-dessus du bloc du
      spawner, qui n'est plus solide). Si des monstres disparaissent ou tombent indéfiniment
      juste après leur apparition, c'est ce changement qui est en cause.
- [ ] Aucune erreur/exception dans les logs liée à `SpawnerBlock`/`findSafeSpawnPos` au premier
      spawn d'un monstre.

## La suppression de tour (`TowerRemovalState`, `TowerRemovalClientEvents`, `RemoveTowerPayload`)

Deux corrections le 2026-08-26 suite à un premier passage de test — le mode reste actif d'une
suppression à l'autre a été retiré, et l'exclusion mutuelle avec la roue de pose (qui ne
bloquait que dans un sens) a été rendue symétrique. Les deux restent à reconfirmer.

- [ ] Poser une tour (Spike Blockade ou Harpoon Turret) via la roue, en phase Construction.
      Appuyer sur `X` (touche par défaut, "Basculer le mode suppression de tour") : un message
      système "Mode suppression de tour : ACTIVÉ..." doit apparaître.
- [ ] Viser la tour posée pendant que le mode est actif : un **contour orange** doit apparaître
      autour d'elle (distinct du vert/rouge de la roue de pose). Viser autre chose (sol, mur,
      Cristal d'Eternia, un monstre...) : **aucun** contour ne doit apparaître.
- [ ] Clic gauche en visant la tour (contour orange visible) : la tour doit **disparaître
      instantanément**, sans jeter d'item au sol, et un message "+X mana remboursé (Y/100)"
      doit s'afficher (X = la moitié du coût de pose arrondi : 15 pour Spike Blockade coût 30,
      25 pour Harpoon Turret coût 50) — vérifier aussi que le HUD mana (losange bas-gauche)
      reflète bien le nouveau total.
- [ ] Clic gauche en visant autre chose qu'une tour pendant le mode actif (sol, mur, un
      monstre à proximité) : **rien** ne doit se passer (pas de dégât au monstre, pas de bloc
      cassé) — le clic gauche doit être totalement neutralisé pendant ce mode, cible valide ou
      non.
- [ ] **Changé (2026-08-26)** : après avoir supprimé une tour (clic gauche réussi), le mode
      doit se **désactiver automatiquement** — message "Mode suppression de tour : DÉSACTIVÉ.",
      contour orange disparaît, clic gauche redevient normal. Poser deux tours proches, activer
      le mode, en supprimer une : viser la seconde immédiatement après ne doit **plus** afficher
      de contour orange (il faut rappuyer sur `X` pour la retirer aussi).
- [ ] Rappuyer sur `X` (bascule manuelle, sans avoir rien supprimé) pendant que le mode est
      actif : mêmes effets que ci-dessus (désactivation, message, contour disparaît).
- [ ] Activer le mode en phase Construction, puis faire basculer en Combat (harnais de test du
      spawner) pendant que le mode est actif : doit se désactiver **automatiquement**, avec le
      message "Les tours ne peuvent être posées qu'en phase de Construction !" (message
      réutilisé, un peu trompeur ici puisqu'il ne parle que de pose — à surveiller si ça prête
      à confusion en jeu).
- [ ] **Corrigé (2026-08-26)** : essayer d'ouvrir la roue de pose (`R`) pendant que le mode
      suppression est actif : ne doit **rien** faire (auparavant, ça ouvrait la roue quand
      même — bug signalé en jeu : les deux modes restaient actifs en même temps, un clic gauche
      déclenchait alors à la fois l'annulation de la pose et la suppression de la tour visée).
      Vérifier aussi le sens inverse : activer le mode suppression (`X`) pendant que le mode
      pose est actif (hologramme affiché) ne doit rien faire non plus (déjà correct avant).
- [ ] Essayer de casser une tour à la **pioche**, en survie, hors du mode suppression : ne doit
      **plus rien** faire (voir la section dédiée juste en dessous, "Casser un bloc est
      désactivé") — la touche dédiée est désormais la seule vraie façon de les retirer.
- [ ] Vérifier `run/logs/latest.log` après la session : aucune exception liée à
      `TowerRemovalState`, `TowerRemovalClientEvents`, `RemoveTowerPayload`, ou
      `ModNetworking.handleRemoveTower`.

## Casser un bloc est désactivé (`ModEvents.onBlockBreakAttempt`)

Jamais testé en jeu. Changement global, à vérifier sur plusieurs types de blocs différents, pas
seulement les tours.

- [ ] En **survie**, essayer de casser un bloc de terrain quelconque (sol/mur de la taverne ou
      d'une map) à la main ou avec un outil : le bloc ne doit **jamais se casser**, un message
      "Impossible de casser des blocs dans ce monde." doit apparaître (une seule fois par
      tentative, pas en double).
- [ ] Comparer visuellement les **fissures de minage** (cracks) pendant que la touche est
      maintenue : elles peuvent apparaître le temps de l'appui (comportement vanilla normal),
      mais le bloc ne doit **jamais** finir par disparaître, quel que soit le temps maintenu.
- [ ] Refaire le test sur une **tour posée** (Spike Blockade/Harpoon Turret), le **Cristal
      d'Eternia**, un **coffre de mana**, et le **spawner** (si ciblable, voir sa propre
      section) : aucun de ces blocs ne doit se casser en survie non plus — le handler est
      générique, pas de cas particulier attendu par type de bloc.
- [ ] Repasser en **créatif** : casser un bloc quelconque (terrain, tour...) doit fonctionner
      **normalement**, comme avant ce changement (instantané, sans item — comportement vanilla
      standard du créatif) — le créatif ne doit jamais être affecté par cette restriction.
- [ ] Vérifier qu'aucun message en double n'apparaît dans le chat pour une seule tentative de
      casse ratée (le message ne doit venir que du serveur, pas aussi du client).
- [ ] Vérifier `run/logs/latest.log` après la session : aucune exception liée à
      `ModEvents.onBlockBreakAttempt` ou `BreakBlockEvent`.

## L'export d'un pack de maps (`/dd_export`)

Nouveau (2026-09-02). Le TOML et le JSON generes ont ete valides hors jeu (analyse syntaxique),
et `lowcodefml` existe bien dans le loader de cette version — mais **le jar produit n'a jamais
ete charge par Minecraft**, c'est tout l'objet de ce test.

- [ ] Creer deux maps sous un meme namespace personnalise (ex. `test_pack:map/a` et
      `test_pack:map/b`), puis lancer `/dd_export test_pack`.
- [ ] Un message de succes indique le nombre de maps, d'apercus (0 pour l'instant) et le chemin.
- [ ] Le fichier existe dans `<dossier du serveur>/dungeon_defenders_export/test_pack.jar`.
      L'ouvrir avec un gestionnaire d'archives : il doit contenir `META-INF/neoforge.mods.toml`,
      deux `.nbt` sous `data/test_pack/structure/map/`, et deux fichiers de langue.
- [ ] **Le test qui compte** : deposer ce jar dans le dossier `mods` d'une installation
      **propre** (un autre monde, ou apres avoir supprime les maps de la sauvegarde), demarrer,
      et verifier que les deux maps apparaissent dans le carrousel sous un pack nomme
      "Test Pack" — sans erreur au demarrage.
- [ ] Verifier que les maps du jar sont bien **non supprimables** (bouton grise) : ce sont des
      ressources en lecture seule.
- [ ] `/dd_export` sur un namespace inexistant, ou avec des majuscules : message d'erreur clair,
      pas de plantage, pas de jar vide cree.
- [ ] `/dd_export dungeon_defenders` alors que la campagne vient du jar du mod : doit refuser
      (aucune map creee en jeu sous ce namespace), sauf si tu as toi-meme cree des maps dedans.
- [ ] La commande refuse bien en dessous du niveau de permission gamemaster.

## Le force-chargement de la zone de map (`ModChunkTickets`)

Nouveau (2026-09-02), jamais verifie en jeu. Difficile a observer directement : le test consiste
surtout a verifier qu'un spawner **loin** du groupe fonctionne quand meme.

- [ ] Construire une map assez large pour que deux spawners soient a plus de ~150 blocs l'un de
      l'autre (au-dela de la distance de rendu/simulation par defaut).
- [ ] Lancer la partie, rester pres d'un seul spawner pendant toute une vague : les ennemis du
      spawner **eloigne** doivent quand meme apparaitre et arriver. C'est le test central.
- [ ] `/forceload query` dans la zone de map pendant une partie : des chunks doivent etre
      signales comme forces.
- [ ] Retourner a la taverne (`/dd_leave` ou bouton Abandonner) puis refaire `/forceload query` :
      **plus aucun** chunk force dans la zone de map.
- [ ] Quitter le serveur **en pleine partie**, le relancer, puis `/forceload query` : plus aucun
      chunk force non plus — c'est le rappel de validation qui doit avoir fait le menage.
- [ ] Enchainer deux parties de tailles de map differentes : aucun chunk de la premiere ne doit
      rester force pendant la seconde.
- [ ] Sur une tres grande map, verifier l'avertissement dans les logs au-dela de 1024 chunks (et
      surveiller le TPS du serveur).
- [ ] Aucune exception liee a `ModChunkTickets` ou au systeme de tickets.

## La creation de map en jeu (`MapRegistry`, `MapConfigBlock`, ecran a trois colonnes)

Nouveau (2026-09-02), jamais verifie en jeu. **La plus grosse modification a ce jour** : l'enum
GameMap disparait, le carrousel devient dynamique, StartGamePayload change de forme, et le
nombre de vagues n'est plus une constante. Beaucoup de regressions possibles sur l'existant.

> Une **map de test est desormais livree** dans le mod (`dungeon_defenders_test:map/test_arena`) :
> l'essentiel de cette section se teste donc sans rien construire. Elle s'appelle "Arene de
> test", tient en 3 vagues, et contient deja cristal, spawner, coffre de mana, marqueur de spawn
> et zones interdites.

- [ ] Clic droit sur le cristal de la taverne : "Arene de test" apparait dans le pack **"Maps de
      test"**, separe de "Campagne" (namespace `dungeon_defenders_test`, pas `dungeon_defenders`
      — voir 05-etat-et-problemes-connus.md). L'apercu affiche la texture manquante (aucun PNG)
      — attendu.
- [ ] Cliquer "Jouer" : l'arene se pose a (10000, 65, 0), murs compris. On arrive devant le
      cristal, pas au milieu du vide.
- [ ] Le HUD affiche **Vague 1/3**, pas 1/5 — la preuve que le nombre de vagues vient de la map.
- [ ] **Corrige (2026-09-12)** : le compteur d'ennemis de la vague (ennemis tues/total, HUD) doit
      afficher le vrai total (12 = 8 zombies + 4 squelettes) des l'arrivee sur la map, pas 0 —
      sinon la vague ne se termine jamais meme une fois tous les ennemis tues (voir
      05-etat-et-problemes-connus.md).
- [ ] Le spawner fait bien apparaitre 8 zombies et 4 squelettes en combat.
- [ ] Le coffre de mana s'ouvre et donne 50 mana.
- [ ] Poser une tour pres du spawner (dans la zone rouge) est refuse avec le message ; quelques
      blocs plus loin, ca passe.
- [ ] Enchainer les 3 vagues jusqu'a la victoire, puis "Rejouer" : l'arene est reposee a neuf,
      cristal a 100 PV, tours effacees.

Sans aucune map (retirer temporairement test_arena du jar, ou tester avant de l'ajouter) :

- [ ] Clic droit sur le cristal de la taverne : l'ecran s'ouvre, colonne des packs vide, message
      "Aucune map disponible" a la place de l'apercu, bouton "Jouer" **grise**.
- [ ] Aucune exception dans les logs.

## La deuxieme map de test, plus travaillee (`map/ruins_sanctuary.nbt`)

Nouveau (2026-09-08), jamais chargee par Minecraft ni vue en jeu — seulement verifiee
programmatiquement (rampes continues, aucun marqueur flottant, murs pleins, positions dans les
bornes). "Sanctuaire en Ruines" : trois couloirs de monstres convergeant vers une plateforme
centrale surelevee. C'est le test le plus significatif a ce jour de `generer-map-de-test.py` et
consorts : une geometrie bien plus complexe (denivele, rampes, plusieurs spawners) que l'arene
plate de `test_arena`.

- [ ] Clic droit sur le cristal de la taverne : "Sanctuaire en Ruines" apparait dans le pack
      "Campagne", a cote de "Arene de test".
- [ ] Cliquer "Jouer" : toute la structure se pose sans trou ni bloc manquant visible — sol,
      quatre murs d'enceinte, plateforme centrale, les trois couloirs et leurs rampes, la cour
      sud.
- [ ] **Le point le plus incertain** : les rampes (4 marches d'1 bloc chacune, pas de blocstate
      d'escalier) sont bien praticables — marcher dessus a pied, puis verifier qu'un monstre
      spawne peut les monter tout seul jusqu'a la plateforme sans rester bloque.
- [ ] Le cristal est bien au centre de la plateforme, PV pleins, joignable depuis les trois
      couloirs.
- [ ] Le HUD affiche **Vague 1/5**.
- [ ] Les trois spawners fonctionnent independamment : nord = que des zombies, est = surtout des
      squelettes, ouest = melange des deux. Verifier que chacun apparait bien dans son propre
      couloir, pas dans un autre.
- [ ] Le marqueur de spawn joueur et le coffre de mana sont sur la plateforme, pres du cristal ;
      le coffre donne bien 50 mana.
- [ ] Zone interdite autour de chaque spawner : poser une tour juste a cote d'un spawner est
      refuse, quelques blocs plus loin dans le couloir ca passe.
- [ ] Les piliers en ruine le long des couloirs sont visibles, poses sur le sol (pas flottants),
      certains plus courts/fissures que d'autres. Les torches donnent assez de lumiere pour
      qu'aucun monstre ne spawne naturellement dans les couloirs la nuit.
- [ ] La cour sud (arrivee joueur) est accessible en descendant la quatrieme rampe depuis la
      plateforme — **aucun spawner** ne doit s'y trouver.
- [ ] Aucune exception dans les logs liee au chargement de cette structure.

Creer une map de bout en bout :

- [ ] En creatif, construire une petite arene **loin de (0,65,0) et de (10000,65,0)**, avec un
      `eternia_crystal`, un `spawner` configure, un `player_spawn`, et un bloc
      **Configuration de map**.
- [ ] **Corrige (2026-09-06, meme incident que la taverne)** : si jamais tu construis a
      `(10000, 65, 0)` (MAP_POS) plutot qu'ailleurs, cliquer "Jouer" sur n'importe quelle map
      sans structure sauvegardee (y compris la tienne en cours) ne doit **plus rien effacer** a
      cet endroit — avant ce correctif, chaque tentative de "Jouer" sans structure trouvee
      nettoyait toute la zone avant de poser le placeholder.
- [ ] Clic droit sur le bloc de config : l'ecran s'ouvre (creatif seulement — verifier qu'en
      survie il est introuvable et que le message apparait si on force). Renseigner nom, ordre,
      nombre de vagues (mettre **3**, pas 5, pour verifier que ce n'est plus une constante) et
      multiplicateur. Valider.
- [ ] Rouvrir l'ecran : les valeurs saisies sont bien la (persistance + synchro du block entity).
- [ ] Sauvegarder la zone avec un bloc de structure vanilla, nommee
      `dungeon_defenders:map/ma_map`.
- [ ] **Sans redemarrer**, retourner a la taverne, clic droit sur le cristal : la map apparait,
      dans le pack "Campagne", avec le nom saisi. C'est le point central de toute la
      fonctionnalite.
- [ ] L'apercu affiche la texture "manquante" (aucun PNG fourni) — comportement attendu, pas un
      bug.
- [ ] Cliquer "Jouer" : la **vraie structure** est posee a (10000,65,0), pas la plateforme de
      pierre lisse. On arrive sur le `player_spawn`, qui a disparu.
- [ ] Le HUD affiche **Vague 1/3**, pas 1/5 — c'est ce qui verifie que le nombre de vagues vient
      bien de la map.
- [ ] Enchainer les 3 vagues jusqu'a la victoire : l'ecran de fin s'ouvre bien a la 3e.
- [ ] Bouton "Rejouer" de l'ecran de fin : relance **la meme map** (et pas la plateforme
      placeholder) — c'est ce que verifie l'attachment CURRENT_MAP.

Les packs et le regroupement :

- [ ] Creer une deuxieme map dans le meme namespace : les deux apparaissent sous "Campagne", et
      les fleches du carrousel passent de l'une a l'autre avec le compteur "1 / 2".
- [ ] Donner des ordres differents dans leurs blocs de config, resauvegarder : l'ordre du
      carrousel suit.
- [ ] Sauvegarder une map sous un **autre namespace** (ex. `test_pack:map/essai`) : un deuxieme
      pack apparait dans la colonne de gauche, sous "Campagne", et son carrousel ne contient que
      ses maps. Son nom affiche est `test_pack` (pas de traduction fournie).
- [ ] Selectionner un pack puis l'autre : le carrousel repart bien a la premiere map du pack.

La suppression :

- [ ] **En survie**, ouvrir l'ecran de choix : **aucun** bouton "Supprimer cette map".
- [ ] **En creatif**, le bouton apparait sous "Jouer", en rouge.
- [ ] Sur une map creee en jeu : le bouton est **actif**. Cliquer -> confirmation.
- [ ] Repondre Non : rien n'est supprime, retour a l'ecran de choix.
- [ ] Repondre Oui : message en chat, et la map disparait **immediatement** du carrousel (pas
      besoin de rouvrir l'ecran).
- [ ] Supprimer la derniere map d'un pack : le pack disparait aussi de la colonne de gauche, et
      la selection retombe sur un pack valide sans planter.
- [ ] Sur une map livree dans le jar du mod (quand la campagne existera) : le bouton est
      **grise** — c'est une ressource en lecture seule.

Regressions a surveiller :

- [ ] Les spawners fonctionnent toujours : leur ecran de config s'ouvre, la borne "derniere
      vague active" propose par defaut le nombre de vagues de la map en cours (et non plus 5).
- [ ] `/dd_leave` et le bouton "Abandonner le niveau" ramenent toujours a la taverne, et le HUD
      repasse en phase Taverne.
- [ ] Le HUD Vague reaffiche bien la bonne borne apres un retour a la taverne puis une nouvelle
      partie sur une map a nombre de vagues different.
- [ ] Aucune exception liee a `MapRegistry`, `MapConfigBlockEntity`, `StartGamePayload` ou
      `OpenMapSelectionPayload` — ce dernier a change de forme (il portait zero champ, il porte
      maintenant une liste), donc un client et un serveur de versions differentes ne peuvent pas
      se parler : verifier que les deux sont bien a jour.

## Le bouton "Abandonner le niveau" (menu pause)

Nouveau (2026-09-02), jamais verifie en jeu. Premier ajout du mod a un ecran **vanilla** : le
risque principal est un bouton mal place ou superpose a ceux de Minecraft.

- [ ] **A la taverne**, ouvrir le menu pause (Echap) : **aucun** bouton "Abandonner le niveau".
- [ ] **Dans une map** (apres avoir clique "Jouer"), ouvrir le menu pause : le bouton apparait,
      en **rouge**, **sous** le bouton "Sauvegarder et quitter" — pas superpose, pas hors ecran.
- [ ] Verifier a plusieurs tailles de fenetre et plusieurs valeurs de "GUI Scale" (surtout la
      plus grande) : le bouton doit rester visible et ne jamais chevaucher un bouton vanilla.
- [ ] Cliquer dessus : un ecran de confirmation s'ouvre, avec le titre et un message qui precise
      que **tous les joueurs** sont ramenes.
- [ ] Repondre **Non** : retour au **menu pause** (pas au jeu), la partie continue.
- [ ] Repondre **Oui** : l'ecran se ferme, retour a la taverne, la souris est rendue au jeu (pas
      de curseur bloque), et le HUD repasse en "Phase : Taverne" sans compteurs de vague.
- [ ] Abandonner **en pleine phase de Combat** avec des monstres vivants : ca doit marcher aussi,
      et les monstres de la map disparaitre avec la zone nettoyee.
- [ ] **En multijoueur** : un joueur qui abandonne ramene **tout le monde** a la taverne. C'est
      voulu (une seule partie active a la fois), a confirmer que ce n'est pas vecu comme un bug.
- [ ] Relancer une partie juste apres un abandon : elle repart bien **vague 1**.
- [ ] `/dd_leave` fonctionne toujours en parallele.
- [ ] Aucune exception dans les logs liee a `PauseMenuClientEvents` ou `LeaveMapPayload`.

## Les zones interdites a la pose (`NoBuildZoneBlock`)

Nouveau (2026-09-02), jamais verifie en jeu.

- [ ] En creatif, l'item "Marqueur de zone interdite" apparait dans l'onglet du mod et se pose
      sans crash. Le bloc pose est **invisible** ; en creatif on le retrouve au contour de
      visee, en survie il est traversable et introuvable.
- [ ] Marcher a travers : aucune collision, ni pour le joueur ni pour un monstre (a verifier en
      combat, un monstre doit traverser la zone normalement).
- [ ] Poser un marqueur, ouvrir la roue des tours, viser la case du marqueur : l'hologramme doit
      etre **rouge** (position refusee).
- [ ] Clic droit pour confirmer quand meme : rien ne se pose, et le message "Impossible de poser
      une tour ici." apparait. C'est le point important — sans ce message le refus serait
      inexplicable.
- [ ] Viser une case **voisine** libre : hologramme vert, la tour se pose normalement. Le
      marqueur ne doit interdire que sa propre case.
- [ ] `/fill` une zone de marqueurs (ex. un couloir 5x1x10) : toute la zone refuse la pose,
      d'un bout a l'autre.
- [ ] Le marqueur ne fait **ni ombre ni trou noir** : poser un bloc plein a cote, sa face
      tournee vers le marqueur s'affiche normalement ; une torche d'un cote eclaire bien de
      l'autre.
- [ ] Sauvegarder une structure contenant des marqueurs avec un bloc de structure, la recharger
      ailleurs : les marqueurs sont bien presents et interdisent toujours la pose.
- [ ] A la Taverne (ou la pose est gratuite) : un marqueur interdit quand meme la pose — la
      gratuite ne doit pas contourner l'interdiction.
- [ ] Aucune exception dans les logs liee a `NoBuildZoneBlock`.

## La phase Taverne (`GamePhase.TAVERN`)

Nouveau (2026-09-01), jamais verifie en jeu. Touche 11 points de decision dans le code : le
risque n'est pas tant la taverne elle-meme que les **regressions sur une vraie partie**, la
phase par defaut ayant change.

A la taverne :

- [ ] Le HUD affiche "Phase : Taverne". Les compteurs **Vague** (haut droite) et **Ennemis**
      (barre haut centre) sont **absents**.
- [ ] La roue des tours (`R`) s'ouvre, et poser une tour marche — **sans rien couter en mana**
      (le HUD mana ne bouge pas, aucun message "-X mana").
- [ ] En poser cinq ou six d'affilee avec 0 mana : toutes doivent passer.
- [ ] Le mode suppression (`X`) fonctionne, et retirer une tour **ne rembourse rien** (pas de
      message "+X mana remboursé", HUD mana inchange).
- [ ] Poser une tourelle a portee du mannequin : elle lui tire dessus (c'est tout l'interet).

Le passage taverne -> map :

- [ ] Poser deux ou trois tours d'essai dans la taverne, puis cliquer "Jouer" : elles ont
      **disparu** de la taverne au retour (`clearTestTowers`).
- [ ] Une fois sur la map, le HUD passe en "Phase : Construction", affiche **Vague 1/5** et la
      barre d'ennemis revient.
- [ ] Sur la map, poser une tour **coute bien du mana** a nouveau, et la retirer **rembourse**
      50 %.
- [ ] Enchainer une vague complete : Construction -> Combat -> Construction, la vague avance
      normalement (verifie que `startNewGame` n'a pas casse la progression).
- [ ] Deux parties d'affilee : "Jouer", quitter avec `/dd_leave`, "Jouer" de nouveau — la
      seconde doit repartir **vague 1**, pas vague 2 (c'est le piege que `startNewGame` evite).

Le retour map -> taverne :

- [ ] `/dd_leave` depuis une map : retour a la taverne ET le HUD repasse en "Phase : Taverne",
      compteurs de vague masques.
- [ ] Meme chose via le bouton "Retour a la taverne" de l'ecran de fin de partie.
- [ ] Redemarrer le serveur alors que la sauvegarde etait en pleine partie (quitter le serveur
      en phase Combat sur une map) : au redemarrage on doit etre a la **Taverne**, pas coince en
      Combat.

Cas limites :

- [ ] En Combat, la roue des tours refuse toujours de s'ouvrir (message "phase de Construction")
      — la phase Taverne ne doit pas avoir ouvert une breche.
- [ ] Maj + clic droit sur un spawner depuis la taverne : bascule en Construction. Sans interet,
      mais ne doit rien casser.
- [ ] Aucune exception dans les logs liee a `PhaseTransitions`, `GamePhase` ou
      `TavernSpawn.clearTestTowers`.

## Le mannequin d'entrainement (`TrainingDummyEntity`, `TrainingDummyBlock`)

Nouveau (2026-08-31), jamais verifie en jeu. Deuxieme `Entity` custom du mod, et le premier a
etre un `Mob` (attributs, IA, rendu) — plusieurs points peuvent casser independamment.

Le bloc et l'invocation :

- [ ] En creatif, l'item "Support de mannequin" apparait dans l'onglet du mod et se pose sans
      crash. Le bloc pose est **invisible** ; en creatif on le retrouve au contour de visee, en
      survie il est traversable et introuvable (meme comportement que le spawner).
- [ ] Dans la seconde qui suit la pose, un mannequin apparait **a la position du bloc**
      (**corrige le 2026-09-06** : il apparaissait avant un bloc plus haut, signale en jeu).
- [ ] Le tuer n'est pas possible, mais le supprimer a la main (`/kill @e[type=dungeon_defenders:training_dummy]`)
      doit le faire **reapparaitre** en moins d'une seconde.
- [ ] Casser le bloc en creatif : le mannequin **disparait avec lui**
      (`affectNeighborsAfterRemoval`), pas d'entite orpheline laissee derriere.
- [ ] Poser deux blocs cote a cote : deux mannequins distincts, un par bloc. Poser deux blocs
      l'un sur l'autre est un cas limite (le rayon de recherche fait 1,5 bloc) : verifier qu'il
      n'en manque pas un.
- [ ] Redemarrer le serveur plusieurs fois : il ne doit **jamais** y avoir deux mannequins
      empiles au meme endroit.

Le mannequin lui-meme :

- [ ] Il ressemble a un **zombie immobile** — comportement attendu (placeholder, pas de modele
      de mannequin dedie), pas un bug.
- [ ] Il ne bouge **jamais** : pas de marche, pas de rotation vers le joueur, pas de chute meme
      sans bloc solide sous lui.
- [ ] Il ne **brule pas** au soleil (un zombie normal, lui, prend feu).
- [ ] **Aucune barre de vie** ne s'affiche au-dessus de lui, meme apres l'avoir frappe.
- [ ] Le frapper a l'epee : l'animation de degat joue, mais il ne meurt jamais et sa vie ne
      descend pas durablement.
- [ ] Poser une **Harpoon Turret** (ou n'importe quelle tourelle) a portee : elle doit **lui
      tirer dessus** — c'est le point central de toute la fonctionnalite, et ce qui verifie que
      le ciblage `Monster` fonctionne pour un type custom.
- [ ] Poser un **Bouncer Blockade** contre lui : il encaisse les coups **sans etre repousse**
      (`KNOCKBACK_RESISTANCE`).
- [ ] Il n'attaque **personne** et ne se dirige jamais vers le Cristal d'Eternia (verifie que
      `ModEvents.onMonsterSpawn` l'ignore bien).
- [ ] Le tuer etant impossible, verifier qu'il ne donne **ni cristal de mana, ni XP, ni score**,
      et qu'il ne compte **pas** dans les ennemis d'une vague (`WAVE_ENEMIES_TOTAL/KILLED`).
- [ ] Aucune exception dans les logs liee a `TrainingDummyEntity`, `TrainingDummyBlockEntity` ou
      `EntityAttributeCreationEvent` (un Mob custom sans attributs plante a l'invocation).

## Le chargement de la structure de la taverne (`TavernSpawn#placeTavern`)

Nouveau (2026-08-31), jamais vérifié en jeu. **La vraie structure est désormais livrée**
(2026-09-11, premier jet du joueur : 40×12×35, 16 800 blocs) — les points ci-dessous sous
« Une fois `tavern.nbt` livré » sont donc maintenant tous testables, plus seulement le repli.

Sans fichier de structure (état actuel du dépôt) :

- [ ] Démarrer le monde/serveur : la plateforme 9x9 de pierre lisse apparait comme avant, on
      arrive bien dessus, rien n'a changé pour le joueur.
- [ ] Les logs contiennent l'avertissement `Structure de taverne introuvable ... repli sur la
      plateforme provisoire.` (une fois par chargement du monde, pas en boucle).
- [ ] `/dd_leave` depuis une map ramene toujours au meme endroit.
- [ ] **Corrige (2026-09-06, incident en jeu)** : construire quelque chose a la main a cote de
      la plateforme de repli (par exemple les murs d'une taverne en cours de construction, pas
      encore sauvegardee en structure), redemarrer le serveur — **ca doit survivre**. Avant ce
      correctif, tout ce qui n'etait pas la plateforme 9x9 elle-meme etait efface a chaque
      redemarrage (`clearZone` tournait meme en l'absence de structure).

Une fois `data/dungeon_defenders/structure/tavern.nbt` livre :

- [ ] Au demarrage, la taverne apparait entierement, centree sur (0, 65, 0) en X/Z, son sol a
      Y=64. Aucun bloc manquant sur les bords.
- [ ] Plus aucune trace de l'ancienne plateforme de pierre lisse autour (c'est ce que doit
      effacer le nettoyage de zone) — ni d'une version precedente de la taverne, a tester en
      livrant une structure plus petite apres une plus grande.
- [ ] Le `tavern_crystal` de la structure est bien la et son clic droit ouvre l'ecran de choix
      de map (les block entities d'une structure gardent leurs donnees NBT).
- [ ] Avec un `player_spawn` pose dans la structure : on arrive **a sa position**, pas au
      centre. Sans marqueur : on arrive au centre (0, 65, 0).
- [ ] **Corrige (2026-09-11, incident en jeu)** : un joueur qui rejoint ce monde **pour la toute
      premiere fois** (jamais connecte avant, aucune donnee de joueur existante) arrive bien au
      marqueur, pas au centre par defaut. Avant ce correctif, seuls les teleports explicites
      (mort, `/dd_leave`, retour de map) respectaient le marqueur — le tout premier placement
      d'un joueur neuf, lui, ignorait `setRespawnData` (particularite vanilla non comprise en
      profondeur, contournee plutot que corrigee a la racine — voir
      `ModEvents.onPlayerLoggedIn`/`ModAttachments.FIRST_SPAWN_HANDLED`). A tester avec un compte
      qui n'a jamais rejoint ce monde precis, pas en se reconnectant avec un joueur existant.
- [ ] Le marqueur **n'est pas consomme** : quitter la taverne, y revenir (`/dd_leave`), et
      redemarrer le serveur — on doit arriver au meme endroit a chaque fois.
- [ ] Mourir dans une map fait reapparaitre a la position d'arrivee de la taverne, pas a
      (0, 65, 0) si le marqueur est ailleurs.
- [ ] Les entites de la structure (cadres, supports a armure, tableaux) **sont bien posees**.
- [ ] Le support de mannequin (`training_dummy`, present dans ce premier jet) invoque bien son
      mannequin dans la seconde qui suit le chargement — meme checklist que sa propre section
      plus haut, mais cette fois dans la vraie taverne plutot qu'un bloc pose isolement en test.
- [ ] **Le point le plus incertain** : redemarrer le serveur trois ou quatre fois d'affilee et
      recompter ces entites. Elles doivent rester au **meme nombre**, pas se dupliquer a chaque
      demarrage — c'est ce que doit empecher la suppression d'entites de `clearZone`, et c'est
      justement ce qui depend du fait que les chunks soient bien charges a ce moment-la.
- [ ] Laisser tomber un objet au sol dans la taverne, redemarrer : il a disparu (nettoyage
      volontaire).
- [ ] Se tenir dans la taverne pendant un redemarrage (multijoueur, ou juste se reconnecter) :
      le joueur n'est **jamais** supprime par le nettoyage.
- [ ] Modifier un bloc de la taverne en creatif, redemarrer : la modification est ecrasee (la
      structure est reposee a chaque chargement).
- [ ] Aucune exception dans les logs liee a `TavernSpawn`, `StructureTemplate` ou
      `StructureTemplateManager`.

## Le bloc de spawn joueur (`ModBlocks.PLAYER_SPAWN`, `MapInstance#findAndConsumeSpawnMarker`)

Jamais testé en jeu. **Le mécanisme complet n'est pas testable pour l'instant** — voir
05-etat-et-problemes-connus.md, "Système de maps/structures" : il ne peut être exercé qu'une
fois qu'une vraie structure `.nbt` de map (avec un `PLAYER_SPAWN` posé dedans) remplace
`buildPlaceholderArena()`. Seuls les points suivants sont vérifiables dès maintenant :

- [ ] En créatif, ouvrir l'onglet créatif du mod : un item "Spawn Joueur" doit apparaître,
      poser le bloc correspondant sans crash.
- [ ] **Corrigé (2026-08-26)** : l'item dans la main/l'inventaire doit maintenant afficher la
      texture de lodestone (auparavant cassée, `models/item/player_spawn.json` manquant) —
      identique à l'apparence du bloc posé, pas de texture manquante/magenta-noir.
- [ ] **Changé (2026-08-30)** : poser le bloc n'importe où (taverne, placeholder de map...) —
      il ne doit **rien** apparaître à l'écran, le bloc est désormais invisible (`PlayerSpawnBlock`,
      même traitement que le spawner). Pas de trou noir ni de face voisine qui disparaît autour
      de la position : rien du tout, comme si l'air était resté.
- [ ] **En créatif**, viser précisément l'endroit où il est posé : un **contour de sélection**
      doit apparaître — c'est le seul moyen de le retrouver, exactement comme pour le spawner.
      (Il n'est pas concerné par le masquage de contour des tours/cristaux, voir sa section.)
- [ ] **En survie**, viser précisément l'endroit où il est posé : **aucun contour**, le rayon de
      visée doit traverser comme s'il n'y avait rien.
- [ ] Marcher sur la position du bloc, en survie comme en créatif : on doit **traverser** (pas
      de collision), et ne pas rester "posé dessus" — attention à ne pas se faire piéger si le
      bloc a été posé au-dessus d'un vide.
- [ ] L'item reste bien **visible** dans l'onglet créatif et dans la main/l'inventaire (texture
      de lodestone) : c'est le bloc **posé** qui est invisible, pas l'item.
- [ ] Poser un bloc plein juste à côté d'un `PLAYER_SPAWN` : sa face tournée vers le marqueur
      doit s'afficher normalement (pas de face manquante/noire — le marqueur ne doit rien
      occlure).
- [ ] Vérifier qu'il ne fait pas d'ombre / ne bloque pas la lumière : poser une torche d'un côté
      du marqueur, l'éclairage de l'autre côté ne doit pas être coupé.
- [ ] Cliquer sur "Jouer" dans la taverne avec un `PLAYER_SPAWN` posé quelque part dans le
      placeholder de map (par exemple posé juste avant de cliquer, en restant sur place) :
      comportement attendu **inchangé** pour l'instant (téléportation à `MAP_POS` comme avant),
      puisque `clearZone` efface la zone avant que le scan n'ait lieu — **pas un bug**, la
      limite est documentée ci-dessus.

## L'écran de fin de partie (`GameOverScreen`, `GameOverPayload`)

Premier paquet **clientbound** du mod — à surveiller particulièrement (risque de
`NoClassDefFoundError` côté serveur dédié si le handler avait été enregistré au mauvais
endroit, voir doc/02-gameplay.md). **Deux corrections le 2026-08-26** suite à un premier test :
le titre ne s'affichait pas (couleurs sans octet alpha explicite, corrigé) et les messages de
chat victoire/défaite ont été retirés (redondants avec l'écran). Les points ci-dessous sont à
reconfirmer avec ces deux changements.

- [ ] À la **victoire** (voir section précédente) : un écran plein doit s'ouvrir
      automatiquement, avec le titre **"Victoire ! Toutes les vagues sont nettoyées."** bien
      **visible** en **vert** (auparavant invisible, seuls les boutons apparaissaient), avec
      deux boutons **"Rejouer"** et **"Retour à la taverne"**.
- [ ] À la **défaite** : même écran, titre **"Défaite ! Le Cristal d'Eternia est tombé."** bien
      visible en **rouge**.
- [ ] **Changé (2026-08-26)** : plus aucun message système de victoire/défaite ni lien "Retour
      à la taverne" ne doit apparaître dans le chat — seul l'écran `GameOverScreen` doit
      annoncer le résultat désormais (le message de destruction du cristal lui-même,
      `eternia_crystal.destroyed`, reste inchangé, c'est un message distinct).
- [ ] Avec **plusieurs joueurs** présents : l'écran doit s'ouvrir pour **tous**, pas seulement
      celui qui a déclenché la victoire/défaite (ex. celui qui a tué le dernier monstre, ou
      celui dont l'attaque a détruit le cristal).
- [ ] Cliquer **"Rejouer"** : l'écran se ferme, et le comportement doit être identique à un
      clic sur "Jouer" dans la taverne (zone nettoyée et reposée, téléportation) — vérifier
      aussi que si le Cristal d'Eternia avait été détruit (cas défaite), il **reste absent**
      après "Rejouer" (limite connue, voir 05-etat-et-problemes-connus.md — pas un bug si
      c'est le cas, un bug seulement si autre chose casse).
- [ ] Cliquer **"Retour à la taverne"** : l'écran se ferme, effet identique à taper `/dd_leave`
      soi-même (retour à la taverne, zone de map nettoyée).
- [ ] Ouvrir l'écran puis appuyer sur `Échap` sans cliquer aucun bouton : l'écran doit se
      fermer sans rien envoyer au serveur (pas de téléportation, pas de nettoyage de zone).
- [ ] Vérifier `run/logs/latest.log`, **côté serveur en particulier** (si testé avec un serveur
      dédié) : aucune exception liée à `GameOverPayload`, `ModNetworking`, ou un
      `NoClassDefFoundError`/`ClassNotFoundException` mentionnant `Minecraft`/`Screen` —
      signerait que le handler client a fini par se charger côté serveur malgré la séparation
      voulue.

## Le systeme de heros (`HeroDefinition`, `HeroSelectionScreen`)

Nouveau (2026-09-03), jamais verifie en jeu. Un seul heros existe, donc l'ecran de choix n'a
qu'une option — c'est attendu, pas un bug.

- [ ] Appuyer sur **H** : l'ecran "Choisir un heros" s'ouvre, avec l'Ecuyer marque d'un ✔
      (c'est deja le tien par defaut), sa description, et la liste de ses 6 tours.
- [ ] Cliquer "Choisir" : message de confirmation en chat, l'ecran se ferme.
- [ ] Le HUD en bas centre affiche maintenant **"Pseudo (Écuyer) - niv 1"** au lieu de
      "Pseudo - niv 1".
- [ ] Ouvrir la roue des tours (`R`) : elle contient bien les **6 tours de l'Ecuyer**, et rien
      d'autre. Comme il n'y a qu'un heros, c'est le meme contenu qu'avant — ce qui compte, c'est
      qu'aucune tour ne manque.
- [ ] Poser une tour depuis la roue : ca marche exactement comme avant.
- [ ] **En phase Combat**, appuyer sur H et confirmer : refuse avec le message "Impossible de
      changer de heros pendant le Combat".
- [ ] Appuyer sur H **pendant le mode pose ou le mode suppression** : l'ecran ne doit pas
      s'ouvrir (garde symetrique a celui de la roue).
- [ ] Se deconnecter/reconnecter : le heros choisi est conserve (attachment persiste).
- [ ] **En multijoueur** : deux joueurs peuvent avoir des heros differents, chacun voit sa
      propre roue. (Un seul heros existant, ce test n'aura de sens qu'avec le deuxieme.)
- [ ] Verifier dans Options > Controles que la touche H apparait sous la categorie
      "Dungeon Defenders" et se rebinde.
- [ ] Aucune exception liee a `HeroDefinition`, `HeroSelectionScreen` ou `SelectHeroPayload`.

## Les competences (`ability/`, touches 1-4)

Nouveau (2026-09-03), jamais verifie en jeu. Trois mecanismes distincts a valider separement :
soin (maintenu, self), reparation (maintenu, cible), sort 1 (salve+recharge), sort 2 (maintenu,
buff). C'est aussi le tout premier usage d'une touche *maintenue* dans le mod (pas juste un
appui) — a surveiller particulierement.

Heal Self (touche 1) :

- [ ] A PV non pleins, maintenir 1 : la vie remonte progressivement, le mana descend en meme
      temps (1 pour 1, visible au HUD).
- [ ] Relacher 1 avant PV pleins : le soin s'arrete immediatement.
- [ ] Maintenir jusqu'a PV pleins : s'arrete tout seul des que la vie plafonne, meme sans
      relacher la touche.
- [ ] Maintenir jusqu'a mana epuise : s'arrete tout seul a 0 mana.
- [ ] **Se faire toucher par un monstre pendant qu'on se soigne** : le soin s'interrompt
      immediatement, message "Soin interrompu !" en chat — c'est le point le plus important de
      cette section, verifie le comportement confirme du jeu de reference.
- [ ] Ouvrir un ecran (menu pause) en maintenant 1 : le soin s'arrete des l'ouverture.

Repair Defense (touche 4) :

- [ ] Endommager une tour (laisser un monstre la taper en combat, ou tout autre moyen), viser
      dessus et maintenir 4 : ses PV remontent, le mana descend en meme temps.
- [ ] Viser dans le vide (aucune tour) et maintenir 4 : rien ne se passe, aucune erreur.
- [ ] Commencer a maintenir 4 en visant une tour, puis bouger la camera pour viser autre chose
      **sans relacher** : la reparation continue sur la PREMIERE tour visee (cible fixee a
      l'appui, pas de re-visee en cours de canalisation — comportement attendu, pas un bug).
- [ ] Maintenir sur une tour deja a PV pleins : s'arrete tout de suite (ou ne demarre pas),
      sans message, sans consommer de mana.
- [ ] Reparer une tour jusqu'a PV pleins alors qu'elle en avait moins : s'arrete pile au
      maximum, jamais au-dela (verifie que `setHealth` est bien plafonne cote reparation).

Circular Slice (touche 2, sort 1 — salve) :

- [ ] Avec au moins 60 mana, appuyer sur 2 pres de plusieurs monstres : tous les monstres a
      environ 4 blocs autour du joueur prennent des degats et sont repousses **loin** du
      joueur (pas attires).
- [ ] Le mana descend de 60 d'un coup a l'appui, pas progressivement.
- [ ] Reappuyer immediatement sur 2 : rien ne se passe (en recharge). Attendre ~3 secondes :
      ca fonctionne de nouveau.
- [ ] Avec moins de 60 mana : message "Pas assez de mana !", rien ne se declenche, la recharge
      n'est pas non plus enclenchee (un echec par manque de mana ne doit pas bloquer le
      prochain essai une fois assez de mana regagne).
- [ ] Maintenir la touche 2 (au lieu d'un simple appui) : un seul coup part, pas une rafale —
      confirme que c'est bien une salve et pas une canalisation.

Blood Rage (touche 3, sort 2 — maintenue) :

- [ ] Maintenir 3 : le joueur devient visiblement plus rapide, et ses coups au corps a corps
      infligent plus de degats (Speed + Strength vanilla, verifiable aux icones d'effets en
      haut a droite de l'ecran).
- [ ] Le mana descend plus vite que pendant Heal Self (2/tick contre 1/tick).
- [ ] Relacher 3 : le buff disparait en une fraction de seconde (pas instantanement du fait de
      la duree courte rafraichie a chaque tick), pas de buff qui reste colle indefiniment.
- [ ] Maintenir jusqu'a mana epuise : le buff s'arrete tout seul, meme touche encore enfoncee.

HUD et cas transverses :

- [ ] Les 4 emplacements affichent chacun une icone (pomme doree, epee, poudre de blaze,
      enclume) au lieu des ronds vides d'avant.
- [ ] Deux competences a la fois : maintenir 1 (soin) puis appuyer sur 4 (reparation) sans
      relacher 1 — un joueur ne peut canaliser qu'UNE seule competence a la fois, verifier ce
      qui se passe reellement (la deuxieme devrait remplacer la premiere, a confirmer que le
      comportement observe est sain et pas un etat incoherent).
- [ ] Ouvrir la roue des tours (R) en maintenant une competence : elle s'arrete.
- [ ] Se deconnecter en pleine canalisation puis reconnecter : aucune erreur au demarrage,
      aucun effet fantome qui continue.
- [ ] Verifier dans Options > Controles que les 4 touches ("Compétence : Soin/Sort 1/Sort
      2/Réparer une tour") apparaissent sous "Dungeon Defenders" et se rebindent.
- [ ] En creatif, appuyer sur 1-4 : la competence se declenche ET le slot de hotbar change
      (effet de bord assume, voir doc/02-gameplay.md) — a confirmer que ce n'est pas genant en
      pratique.
- [ ] **Recharge sur le HUD** : lancer Circular Slice (2) → son emplacement se couvre d'un
      voile sombre qui descend en ~3 secondes, avec les secondes restantes (3, 2, 1) au centre.
- [ ] **Canalisation sur le HUD** : maintenir 1, 3 ou 4 (4 en visant une tour) → la bordure de
      l'emplacement passe au jaune clair, et revient au noir au relachement.
- [ ] **Mana insuffisant sur le HUD** : a 0 mana, les quatre emplacements sont grises ; avec
      moins de 60 mana, celui de Circular Slice est grise et les trois autres non.
- [ ] Se deconnecter pendant une recharge puis rejoindre : aucun voile residuel.
- [ ] Aucune exception liee a `ability.*`, `ModEvents.tickAbilityChannel`,
      `ModEvents.onPlayerDamaged`, ou aux 3 nouveaux paquets (`StartChannelAbilityPayload`,
      `StopChannelAbilityPayload`, `ActivateBurstAbilityPayload`).

## Le mod sur un serveur dédié

Le mod a été déployé pour la première fois sur le serveur dédié du joueur le 2026-08-30 : il ne
démarrait pas du tout (`NoClassDefFoundError: net/minecraft/client/gui/screens/Screen` dès
`constructMods`, à cause de `TavernCrystalBlock` — voir
[05-etat-et-problemes-connus.md](05-etat-et-problemes-connus.md#le-mod-ne-démarrait-pas-du-tout-sur-un-serveur-dédié-2026-08-30)).
Corrigé, mais **rien de ce qui suit n'a encore été rejoué sur un vrai serveur** : le solo ne
prouve rien ici, un client embarque les deux côtés.

Avant même de déployer, vérifier le jar produit (ni `build` ni `runServer` ne détectent ce type
de bug, l'environnement de dev contenant les classes des deux côtés) :

```bash
./gradlew build -x test
python3 tools/verifier-dist.py build/libs/dungeon_defenders-0.0.1.jar
```

Le script refait le raisonnement de la JVM d'un serveur dédié : il part des classes du mod
chargeables côté serveur et suit leurs références jusqu'à trouver — ou non — une classe
`net.minecraft.client.*`. Sortie attendue : `OK : aucune classe cliente nommée dans le graphe
serveur.` Sinon il affiche la chaîne fautive, à corriger avec un des deux patrons décrits dans
[01-architecture.md](01-architecture.md#la-règle-clientserveur--nommer-une-classe-cliente-suffit-à-casser-un-serveur-dédié).

- [ ] Le serveur démarre et le mod se charge (plus de `NoClassDefFoundError` dans les logs
      serveur).
- [ ] Un client peut se connecter (le protocole custom du mod négocie sans erreur : les paquets
      sont bien enregistrés des deux côtés).
- [ ] Clic droit sur le cristal de la taverne : `MapSelectionScreen` s'ouvre bien, avec le
      carrousel de maps et la difficulté courante — c'est le chemin qui a changé (paquet
      `OpenMapSelectionPayload` au lieu d'un appel direct), donc le plus à risque.
- [ ] Choisir une difficulté puis « Jouer » fonctionne toujours (aller-retour
      `SetDifficultyPayload` + `StartGamePayload`).
- [ ] Les autres écrans s'ouvrent toujours en multijoueur : config du spawner, config du coffre
      de mana, roue des tours, écran de fin de partie.
- [ ] Le HUD (mana, vie, vague, score, popup de gain) s'affiche et se met à jour pour un joueur
      connecté à distance, pas seulement en solo.
- [ ] À deux joueurs si possible : le score/l'XP sont bien partagés, et chacun voit ses propres
      popups.

## IA : convergence longue distance vers le cristal (`SeekEterniaCrystalGoal`)

Corrige un trou de fond jamais testé avant : sans ça, un monstre spawné hors du rayon local des
goals de palier (16 blocs cristal / 8 blocs tour) errait au hasard sans jamais forcément
approcher le cristal. Une map dédiée à ce test est livrée dans le mod
(`dungeon_defenders_test:map/couloir_ecart_ia`, dans le pack "Maps de test") : un couloir de 74
blocs entre le spawner et le cristal, sans autre chemin possible — voir
[05-etat-et-problemes-connus.md](05-etat-et-problemes-connus.md#convergence-longue-distance-vers-le-cristal-seeketerniacrystalgoal).

- [ ] Choisir « Couloir - ecart IA » (pack "Maps de test") dans l'écran de la taverne, jouer,
      passer en Combat : un monstre qui spawn à l'autre bout du couloir se dirige tout de suite
      vers le cristal (pas d'errance aléatoire prolongée avant de "tomber" dans son rayon de
      détection de 16 blocs).
- [ ] Poser une tour (Blockade ou Turret) au milieu du couloir, sur le chemin : le monstre
      s'arrête pour la taper dès qu'il est à portée, puis, une fois la tour détruite, reprend sa
      route vers le cristal sans avoir besoin de la retrouver par hasard.
- [ ] Un monstre bloqué (aucun chemin possible vers le cristal, si testable) ne plante pas —
      il retente périodiquement plutôt que de figer ou de spammer des calculs de chemin.
- [ ] Vérifier `run/logs/latest.log` : aucune exception liée à `SeekEterniaCrystalGoal`,
      `ModAttachments.CRYSTAL_POS`, ou `EterniaCrystalBlockEntity`.
- [ ] Aucune régression sur le comportement déjà validé : archers qui tirent sur le cristal à
      portée, monstres de mêlée qui respectent toujours l'ordre de priorité Block > Corps à
      corps > Cristal > Tourelle une fois à portée locale.

## Ennemis data-driven, étape 1 (`EnemyRegistry`, JSON d'ennemis, migration du format des spawners)

Nouveau (2026-09-29), plan complet dans [data-driven/ennemis.md](data-driven/ennemis.md).
Vérifié hors jeu : build, `tools/verifier-dist.py`, les 7 gametests (dont 4 nouveaux), et
comparaison des trois `.nbt` de test régénérés (seul le champ `Enemy` diffère). **Jamais vu en
jeu.**

> ⚠️ **À tester en solo, pas sur le serveur dédié.** La version du protocole réseau du mod passe
> de `1` à `2` : un client à jour sera **refusé** par le serveur du homelab tant que celui-ci
> tourne l'ancien jar (et inversement). C'est voulu : sans ça, les deux versions échangeraient
> des paquets de forme différente.

**Où lire les logs** : en solo, le serveur intégré écrit dans le `logs/latest.log` de l'instance
Minecraft (le même fichier que le client). Toutes les lignes ci-dessous y apparaissent.

**Au lancement (tous les scénarios)** :

- [ ] Le log contient `2 ennemi(s) chargé(s) : [...]` avec `dungeon_defenders:zombie` et
      `dungeon_defenders:skeleton`.
- [ ] Rien n'a changé à l'écran : l'aperçu au-dessus d'un spawner (icônes d'œufs, noms, total),
      l'écran de config (bouton « cycler » : Zombie puis Squelette), la barre de vie des monstres,
      le popup « +10 » / « +15 » avec l'œuf.

### 1. Une map existante spawne toujours les bons ennemis (ancien format converti)

**A. Avec un vrai monde d'avant la mise à jour.** C'est le cas de ta map de campagne, si elle
contient déjà des spawners.

- [ ] Avant de synchroniser, avec l'ancienne version du mod : vérifier que le monde contient au
      moins un spawner configuré (zombies + squelettes), puis quitter le monde.
- [ ] Synchroniser cette branche, relancer, ouvrir le monde. Aller près du spawner pour charger
      son chunk. Le log contient une ligne **par ennemi du spawner** :
      `Spawner à <x>, <y>, <z> : ennemi n°0 (ancien format) converti en dungeon_defenders:zombie`
      (`n°1` → `dungeon_defenders:skeleton`).
- [ ] L'aperçu du spawner et son écran de config affichent la même composition qu'avant.
- [ ] Passer en Combat : il fait apparaître **les mêmes monstres qu'avant**, en même nombre, et la
      vague se termine normalement (le compteur d'ennemis ne reste pas à 0).
- [ ] Quitter, relancer, revenir au même spawner : **plus aucune** ligne « converti » pour lui.
      Il a été resauvegardé au nouveau format.
- [ ] Si la map est aussi sauvegardée en structure (`dungeon_defenders:map/...`) : la jouer depuis
      la taverne. Les lignes « converti » **réapparaissent à chaque partie**. C'est attendu : le
      fichier `.nbt` de la sauvegarde reste à l'ancien format, et seul l'export le convertit (§5).

**B. Si tu n'as pas de monde d'avant sous la main**, on peut simuler l'ancien format avec la
commande vanilla `/data`, en créatif :

- [ ] Poser un spawner, le viser, puis taper (en remplaçant `<x> <y> <z>` par sa position) :
      `/data merge block <x> <y> <z> {Entries:[{Enemy:0,BaseCount:4,Spawned:0,Accumulator:0,EffectiveTotal:4},{Enemy:1,BaseCount:2,Spawned:0,Accumulator:0,EffectiveTotal:2}]}`
- [ ] Le log contient immédiatement les deux lignes `... ennemi n°0 (ancien format) converti en
      dungeon_defenders:zombie` et `... n°1 ... dungeon_defenders:skeleton`.
- [ ] `/data get block <x> <y> <z> Entries` affiche maintenant `Enemy: "dungeon_defenders:zombie"`
      et `Enemy: "dungeon_defenders:skeleton"` : l'écriture est bien au nouveau format.
- [ ] En Combat : 4 zombies et 2 squelettes apparaissent (difficulté Normal, vague 1), et la
      vague se termine.

**C. Les maps de test embarquées** (pack « Maps de test ») ont été régénérées au nouveau format :

- [ ] Jouer `Arene de test` : **aucune** ligne « converti » dans le log, et toujours 8 zombies +
      4 squelettes.

### 2. Une modification de stat dans un JSON d'ennemi est appliquée par `/reload`

Le JSON du mod est dans le jar. Pour le modifier sans le toucher, on le **remplace** par un
datapack du monde, qui a priorité sur le mod.

- [ ] Dans `saves/<ton monde>/datapacks/`, créer le dossier `dd_test_ennemis` avec deux
      fichiers :
  - `pack.mcmeta` :
    ```json
    { "pack": { "description": "Test ennemis Dungeon Defenders", "min_format": 101, "max_format": 101 } }
    ```
  - `data/dungeon_defenders/dungeon_defenders/enemy/zombie.json` : copie du zombie livré avec
    **`"xp_value": 50`** au lieu de 10 :
    ```json
    {
      "entity_type": "minecraft:zombie",
      "icon": "minecraft:zombie_spawn_egg",
      "xp_value": 50,
      "order": 0,
      "behavior": { "type": "dungeon_defenders:melee_priority" }
    }
    ```
- [ ] En jeu, **sans quitter** : `/reload`. Le log contient à nouveau `2 ennemi(s) chargé(s)`.
      `/datapack list enabled` doit lister `file/dd_test_ennemis`.
- [ ] Tuer un zombie : le score et l'XP montent de **50**, et le popup affiche « +50 » avec l'œuf.
      Un squelette donne toujours **15**.
- [ ] Changer `50` en `80`, `/reload`, tuer un zombie : **+80**. Toujours sans redémarrer.
- [ ] Si le zombie donne encore **10** alors que le pack est bien listé, c'est que l'ordre de
      priorité des packs ne fait pas passer le datapack devant le mod. Me le signaler, c'est une
      information utile en soi.
- [ ] À la fin : supprimer le dossier `dd_test_ennemis`, puis `/reload`. Le zombie redonne 10.

### 3. Une erreur volontaire dans un JSON donne un message clair, sans crash

Avec le même datapack :

- [ ] Dans `zombie.json`, remplacer `"minecraft:zombie"` par **`"minecraft:zombi"`**, puis
      `/reload`.
- [ ] Le jeu ne plante pas, et le log contient une erreur vanilla qui désigne le fichier et la
      cause :
      `Couldn't parse data file 'dungeon_defenders:zombie' from 'dungeon_defenders:dungeon_defenders/enemy/zombie.json': ...`,
      avec dans le détail **`"entity_type" inconnu : minecraft:zombi`**.
- [ ] La ligne suivante indique **`1 ennemi(s) chargé(s) : [dungeon_defenders:skeleton]`** :
      le fichier cassé est ignoré, le squelette se charge normalement.
- [ ] Conséquence attendue : le zombie est maintenant un **ennemi inconnu**. Les spawners qui en
      contiennent se comportent comme au scénario 4 (barrière dans l'aperçu, rien ne spawne, hors
      du total). Le squelette, lui, fonctionne normalement.
- [ ] Variante : mettre `"type": "dungeon_defenders:lance_flammes"` dans `behavior`. Même chose,
      avec dans le détail `Type de comportement d'ennemi inconnu : dungeon_defenders:lance_flammes`
      et la liste des types connus.
- [ ] Corriger le fichier (ou supprimer le datapack), `/reload` : les 2 ennemis reviennent, et
      les spawners refont apparaître des zombies **sans avoir été reconfigurés**.

### 4. Un identifiant inconnu dans un spawner : ignoré, loggé, vague pas bloquée

- [ ] En créatif, sur un spawner (en remplaçant la position) :
      `/data merge block <x> <y> <z> {Entries:[{Enemy:"dungeon_defenders:gobelin",BaseCount:6,Spawned:0,Accumulator:0,EffectiveTotal:6},{Enemy:"dungeon_defenders:zombie",BaseCount:4,Spawned:0,Accumulator:0,EffectiveTotal:4}]}`
- [ ] En Construction, l'aperçu au-dessus du spawner montre une **barrière** et
      `dungeon_defenders:gobelin : ennemi inconnu`, et un **total de 4** : l'inconnu n'est pas
      compté.
- [ ] L'écran de config affiche la ligne `dungeon_defenders:gobelin`. Cliquer « Valider » sans y
      toucher : la ligne est **conservée** (vérifier avec `/data get block <x> <y> <z> Entries`).
- [ ] Passer en Combat : le log contient **une seule fois** (pas à chaque seconde)
      `Spawner à <x>, <y>, <z> : ennemi inconnu dungeon_defenders:gobelin, ignoré (pack manquant ou JSON invalide ?)`.
- [ ] Seuls les 4 zombies apparaissent. Les tuer **termine la vague** : c'est le point essentiel,
      l'ennemi inconnu ne bloque rien.
- [ ] Aucun crash, ni en solo ni à la reconnexion au monde. L'identifiant inconnu est toujours
      là après une sauvegarde et un rechargement.

### Autres points à vérifier au passage

- [ ] **`/dd_export`** sur un pack de maps créé en jeu **avant** la mise à jour : un message
      supplémentaire indique le nombre d'ennemis convertis, et le log détaille chaque spawner.
      Le jar produit ne donne plus aucune ligne « converti » quand on joue ses maps.
- [ ] Des monstres **sans JSON** gardent leur IA d'avant : un husk ou un stray invoqué avec
      `/summon` près du cristal l'attaque (le husk au corps à corps, le stray à l'arc).
- [ ] Aucune exception liée à `EnemyRegistry`, `EnemyDefinitionsPayload`,
      `ClientEnemyDefinitions` ou `SpawnerBlockEntity` dans le log.

## Amélioration des tours et portée de pose (2026-11-10)

Voir [02-gameplay.md](02-gameplay.md#améliorer-une-tour--abstracttowerblockentityupgrade-networkupgradetowerpayloadjava).
Calculs vérifiés par gametest ; touche, affichage et sensations **jamais vus en jeu**.

- [ ] En Construction, regarder un Harpoon Turret : « Tourelle Harpon — niv. 1/4 », ses PV, et
      « [U] Améliorer : 38 mana ».
- [ ] Appuyer sur **U** : message « améliorée au niveau 2 (-38 mana) », le mana baisse de 38,
      l'affichage passe à « niv. 2/4 » et les PV max à 25.
- [ ] Monter jusqu'au niveau 4 : la ligne « Améliorer » disparaît. Un appui de plus affiche
      « déjà au niveau maximum ».
- [ ] Sans assez de mana : message de refus avec le prix et le mana disponible.
- [ ] En Combat : U affiche le refus « phase de Construction », et la ligne « Améliorer » est
      masquée. À la Taverne : l'amélioration est gratuite.
- [ ] Une tour niveau 4 fait nettement plus mal qu'une niveau 1 (mannequin d'entraînement) et
      encaisse plus.
- [ ] Retirer une tour niveau 3 : le remboursement est la moitié de tout le mana dépensé (pose +
      2 niveaux), pas seulement de la pose.
- [ ] Le niveau survit à une sauvegarde et un rechargement.
- [ ] La touche apparaît dans Options > Contrôles, catégorie du mod, et peut être changée.
- [ ] **Portée** : poser puis retirer une tour visée à 15 blocs fonctionne (avant, rien ne se
      passait au-delà de 8 blocs).
- [ ] Finir une vague sans perdre de tour : popup supplémentaire « Aucune tour perdue ».
      Retirer soi-même une tour pendant la Construction ne le fait pas perdre.
- [ ] Me dire si 4 niveaux, +25 % et 75 % du prix paraissent justes : tout se règle dans
      `balance/towers.json`.

## Variantes d'ennemis : brute, coureur, tireur d'élite (2026-11-10)

Voir [data-driven/ennemis.md](data-driven/ennemis.md#extension-du-2026-11-10--stats-optionnelles-et-variantes).
Vérifié par gametest ; apparence et équilibrage **jamais vus en jeu**.

- [ ] Le log annonce `5 ennemi(s) chargé(s)`. Dans l'écran de config d'un spawner, le bouton
      « cycler » propose Zombie, Squelette, **Brute, Coureur, Tireur d'élite**.
- [ ] Spawner avec des brutes : de **grands** zombies lents, 60 PV, qui font très mal aux tours
      et au cristal (12 par coup). Popup « +40 » avec une hache en icône.
- [ ] Spawner avec des coureurs : de **petits** husks rapides et fragiles (12 PV), « +8 ».
- [ ] Spawner avec des tireurs d'élite : des strays qui s'arrêtent plus loin du cristal (14
      blocs) et tirent, « +25 ».
- [ ] Mélanger brutes et zombies dans un même spawner : chacun garde bien ses propres stats.
- [ ] Mini-boss : un spawner avec 1 brute, vague de début = vague de fin = 3. Elle n'apparaît
      qu'à la vague 3, et la vague se termine quand elle meurt.
- [ ] Les maps existantes (zombies et squelettes) se comportent exactement comme avant.
- [ ] Me dire si la taille, la vitesse et la résistance paraissent justes : ce sont des
      premières valeurs, modifiables dans les JSON puis `/reload`.

## Bonus de score, score final et compte à rebours (2026-11-10)

Voir [02-gameplay.md](02-gameplay.md#bonus-et-multiplicateurs-de-score--initscorekeeperjava).
Calculs vérifiés par gametests ; l'affichage n'a **jamais été vu en jeu**.

- [ ] En Construction, cliquer sur le cristal (seul) : « Combat dans 3... » s'affiche au-dessus
      du viseur, descend à 2 puis 1, puis le Combat démarre.
- [ ] À deux joueurs : pendant le décompte, un joueur reclique sur le cristal (retire son vote).
      Le décompte **s'annule**.
- [ ] Finir une vague sans être touché et sans que le cristal le soit : trois popups de score,
      « +50 Vague terminée », « +25 Aucun dégât subi », « +38 Cristal intact » (en Normal).
- [ ] Se faire toucher pendant la vague suivante : plus de popup « Aucun dégât subi ». Laisser
      un monstre toucher le cristal : plus de popup « Cristal intact ».
- [ ] Gagner la map : popup « +200 Map terminée », puis l'écran de fin affiche **« Score : N »**
      avec le total de la partie (pas 0). Pareil après une défaite, sans le bonus.
- [ ] En Difficile, un zombie rapporte **15** de score au lieu de 10 (l'expérience reste à 10).
- [ ] Sur une map dont le bloc de configuration a un multiplicateur de score de 2 : tous les
      gains sont doublés.
- [ ] Datapack : `balance/pacing.json` avec `{ "combat_countdown_seconds": 0 }`, `/reload` : le
      Combat démarre dès le dernier vote, comme avant.

## Inspecter une tour posée et description dans la roue (2026-11-10)

Tout est du rendu client, donc **rien n'a pu être vérifié hors jeu** au-delà de la compilation.

- [ ] Roue des tours : sous le nom et le coût de la tour survolée, une ligne grise de
      description apparaît, lisible et pas coupée par le bord de l'écran.
- [ ] Poser un Harpoon Turret, sortir du mode pose, le **regarder** : son cône de portée
      s'affiche au sol, orienté dans le sens où il tire, identique à celui de la pose.
- [ ] En le regardant : sa barre de vie est visible même à PV pleins, et « Tourelle Harpon » +
      « PV : 20 / 20 » s'affichent sous le viseur. Regarder ailleurs : tout disparaît.
- [ ] Regarder une Blockade : barre de vie et texte, **pas** de cercle de portée.
- [ ] Une tour endommagée affiche les bons PV, et ils baissent en direct pendant un combat.
- [ ] Rien ne s'affiche pendant le mode pose, le mode suppression, ou avec la roue ouverte.
- [ ] À plus de 20 blocs, rien ne s'affiche.

## Heure du monde figée et heure par map (`WorldTime`, 2026-11-10)

Voir [02-gameplay.md](02-gameplay.md#lheure-du-monde-figée--worldtimejava). Vérifié par gametest,
**jamais vu en jeu**.

- [ ] Ouvrir un monde : il fait **midi**, et le soleil ne bouge plus (attendre une minute).
      Aucune pluie.
- [ ] `config/dungeon_defenders-common.toml` contient `defaultTimeOfDay = 6000`. Le passer à
      `13000`, relancer : la taverne est au crépuscule.
- [ ] En créatif, clic droit sur le bloc de configuration d'une map : le nouvel champ
      « Heure de la map » est vide. Y mettre `18000`, valider, rouvrir : la valeur est conservée.
- [ ] Sauvegarder la map en structure et la jouer : il fait **nuit** pendant toute la partie.
- [ ] Retour à la taverne (`/dd_leave` ou fin de partie) : l'heure par défaut revient.
- [ ] Une map sans heure (`Arene de test`) se joue à l'heure par défaut.
- [ ] **En plein midi, à ciel ouvert, zombies et squelettes ne prennent pas feu** (correctif
      `data/minecraft/timeline/day.json`). Le ciel, le soleil et la lumière restent normaux.
- [ ] En multijoueur si possible : les deux joueurs voient la même heure.

## Réapparition des coffres de mana (correctif du registre, 2026-11-10)

`ManaChestBlockEntity` avait le même bug de registre que les spawners (voir
[05-etat-et-problemes-connus.md](05-etat-et-problemes-connus.md)). Corrigé et couvert par le
gametest `mana_chest_respawn`, mais **le symptôme d'origine n'a jamais été revu en jeu**.

- [ ] Sur une map posée depuis la taverne (`Arene de test`, qui contient un coffre) : ouvrir le
      coffre en survie pendant la vague 1. Il disparaît et donne son mana.
- [ ] Finir la vague : au retour en Construction, le coffre **réapparaît** et peut être rouvert.
- [ ] Même chose avec un coffre posé à la main en créatif, et après avoir quitté puis rouvert le
      monde.

## Stats des tours et réglages globaux data-driven (étapes 2 et 3)

Nouveau (2026-11-10), voir [data-driven/tours.md](data-driven/tours.md) et
[data-driven/equilibrage.md](data-driven/equilibrage.md). Vérifié hors jeu (build,
`verifier-dist.py`, gametests). **Jamais vu en jeu.** Même méthode que pour les ennemis : un
datapack du monde (`saves/<monde>/datapacks/dd_test/`, avec le `pack.mcmeta` de la section
« Ennemis data-driven ») qui remplace un fichier du mod, puis `/reload`.

**Au lancement** :

- [ ] Le log contient `Stats de tours chargées : 6 sur 6` et
      `Réglages d'équilibrage chargés : 6 sur 6`.
- [ ] Rien n'a changé : coût affiché dans la roue, portée à la pose, dégâts et cadence des six
      tours, PV, remboursement de moitié au retrait, barre d'expérience pleine à 100.

**Stats d'une tour** (fichier
`data/dungeon_defenders/dungeon_defenders/tower/harpoon_turret.json` dans le datapack) :

- [ ] Poser un Harpoon Turret. Mettre dans le fichier `{ "mana_cost": 10, "range": 20.0,
      "attack_interval_ticks": 5 }`, puis `/reload` : la roue affiche **10** de mana, l'aperçu de
      portée s'agrandit, et le turret **déjà posé** tire beaucoup plus vite et plus loin.
- [ ] Mettre `{ "max_health": 60 }`, `/reload` : le turret déjà posé affiche une barre de vie à
      un tiers (20 PV sur 60). Un turret posé ensuite a 60 PV.
- [ ] Erreur volontaire `{ "mana_cots": 10 }`, `/reload` : pas de crash, le log contient
      `Stats de la tour dungeon_defenders:harpoon_turret invalides (...) : stat inconnue
      "mana_cots" (stats de cette tour : ...)`, et la tour reprend ses valeurs par défaut (50).
- [ ] Stat hors sujet `{ "contact_damage": 3 }` : même refus, message
      `la stat "contact_damage" n'est pas utilisée par cette tour`.

**Réglages globaux** (fichiers `.../balance/difficulty.json`, `towers.json`,
`progression.json` dans le datapack) :

- [ ] `difficulty.json` avec `{ "normal_multiplier": 2.0 }`, `/reload` en phase Construction :
      l'aperçu au-dessus des spawners et le compteur d'ennemis de la vague **doublent**.
- [ ] `towers.json` avec `{ "refund_ratio": 1.0 }`, `/reload` : retirer une tour rend tout son
      coût.
- [ ] Courbe d'XP (2026-11-30) : au niveau 1 la barre affiche `x/80`, au niveau 2 `x/476` ; en
      dépassant 10 000 le texte s'abrège (`12.3 k`). `/data`-modifier le niveau à 80 (ou
      `max_level` à 3 dans `progression.json` puis `/reload`) : la barre est pleine, libellé
      « Expérience : niveau maximum », plus de « +X XP » ni de passage de niveau.
- [ ] Un gros gain qui franchit plusieurs niveaux d'un coup : une seule bannière, le bon niveau.
- [ ] Erreur volontaire `{ "normal_multiplierr": 2.0 }` : pas de crash, log
      `Fichier d'équilibrage ... invalide : clé inconnue "normal_multiplierr" (clés de ce
      fichier : ...)`, et la difficulté reprend ses valeurs par défaut.
- [ ] Supprimer le datapack, `/reload` : tout revient aux valeurs d'origine.

## IA : contournement d'obstacle (`map/detour_ia.nbt`)

Complète le test ci-dessus : celui-là vérifie qu'un monstre converge sur une **longue**
distance en ligne droite, celui-ci vérifie qu'il sait **contourner** un obstacle sur une
distance **modérée** (~27 blocs) où la ligne droite est physiquement impossible (mur avec
passage étroit, puis falaise franchissable seulement via une rampe à l'opposé) — voir
[02-gameplay.md](02-gameplay.md#mapdetour_ianbt).
Vérifié hors jeu par simulation (BFS), pas seulement par relecture des coordonnées — mais
**jamais vu bouger un vrai monstre dedans**.

- [ ] Choisir « Detour - IA » (pack "Maps de test") dans l'écran de la taverne, jouer, passer en
      Combat : un monstre qui spawn se dirige d'abord vers le passage étroit à gauche du mur
      (pas vers le mur lui-même), puis, une fois de l'autre côté, se dirige vers la droite pour
      trouver la rampe plutôt que de rester coincé au pied de la falaise.
- [ ] Le monstre monte bien la rampe (changement de hauteur visible, sol clair une fois en
      haut) puis continue vers le cristal, sans redescendre ni faire d'aller-retour absurde.
- [ ] Poser une tour sur le trajet (dans le passage du mur, ou en haut près du cristal) : même
      comportement "s'arrête taper, puis reprend sa route" que sur `couloir_ecart_ia`.
- [ ] Vérifier `run/logs/latest.log` : aucune exception, et surtout qu'un monstre ne reste pas
      visiblement bloqué/tremblant indéfiniment contre le mur ou la falaise (signerait un
      chemin que le pathfinder ne sait pas calculer malgré la vérification hors jeu).

## Retours de progression : popup d'XP et passage de niveau (2026-11-16)

- [ ] Tuer un monstre : un « +X XP » vert apparaît à droite du libellé « Expérience : x/y »,
      monte légèrement et s'efface en un peu plus d'une seconde. Il ne recouvre ni les losanges
      ni les emplacements de compétences.
- [ ] Tuer plusieurs monstres d'un coup (mortier, boule de bowling) : un seul popup, avec le
      total, plutôt que plusieurs textes superposés.
- [ ] Franchir un niveau : bannière jaune « Niveau X ! » en haut de l'écran pendant ~2,5 s, son
      de passage de niveau, particules vertes autour du joueur, et le message du chat toujours là.
- [ ] À deux joueurs : l'autre joueur entend le son et voit les particules, mais pas la bannière.
- [ ] Se déconnecter puis rejoindre avec un personnage déjà monté en niveau : ni popup ni
      bannière à la connexion.
- [ ] Options > Mods > configuration : décocher « popup de gain d'expérience » puis « bannière
      de passage de niveau » les masque chacun indépendamment.

## Vagues périodiques du spawner (« une vague sur N », 2026-11-16)

- [ ] Clic droit sur un spawner en créatif : un nouveau champ « Une vague sur (1 = toutes) »
      apparaît sous « dernière vague », avec 1 par défaut, y compris sur un spawner d'une map
      existante.
- [ ] Poser un second spawner avec une brute, première vague 2, dernière vague 5, une vague
      sur 2 : la brute apparaît aux vagues 2 et 4, pas aux vagues 1, 3 et 5.
- [ ] Le compteur « Ennemis : x/y » du HUD compte la brute aux vagues 2 et 4 seulement, et la
      vague se termine bien aux vagues où elle n'apparaît pas.
- [ ] Rouvrir l'écran du spawner après validation, puis après un redémarrage du monde : le pas
      saisi est conservé.

## Aperçu de map capturé en jeu (2026-11-16)

Code de rendu écrit sans pouvoir le voir tourner : c'est le point le plus susceptible de
mal se passer. En cas de plantage, le log du client est ce qu'il me faut.

- [ ] En créatif, clic droit sur le cristal de la taverne : un bouton « Prendre l'aperçu »
      sous « Supprimer ». Grisé sur une map livrée avec le mod, actif sur une map créée en jeu.
      Absent en survie.
- [ ] Cliquer dessus : l'écran se ferme et un rappel « Aperçu de … : cadrez puis appuyez sur
      F9 » reste affiché au-dessus de la hotbar.
- [ ] F9 accroupi : « Capture d'aperçu annulée », le rappel disparaît.
- [ ] Réarmer, cadrer, F9 : le HUD disparaît un court instant puis revient, message « Aperçu
      enregistré pour … ».
- [ ] Rouvrir l'écran de choix : l'image de la map est la capture, **sans** HUD ni main
      dessus, à l'endroit, pas étirée (recadrée au centre si la fenêtre n'est pas en 16:9).
- [ ] Le fichier existe : `<monde>/dungeon_defenders/previews/<namespace>/<id>.png`, 128×72.
- [ ] Redémarrer le monde et rouvrir l'écran : l'aperçu est toujours là.
- [ ] `/dd_export <namespace>` annonce 1 aperçu, et le jar contient
      `assets/<namespace>/textures/gui/maps/<id>.png`.
- [ ] À deux joueurs : le second voit l'aperçu en ouvrant l'écran de choix.
- [ ] Si le HUD restait masqué après une capture : F1 le rétablit, et me le signaler.

## Héros Alchimiste, ses six tours et ses deux sorts (2026-11-16)

Branche `feature/heros-alchimiste`. Rien n'a été vu en jeu : les effets sont couverts par des
gametests, pas le ressenti ni l'équilibrage. Astuce : le mannequin d'entraînement et la baguette
de remplissage de mana évitent de lancer une vraie partie.

- [ ] Touche `H` : l'écran propose **Écuyer** et **Alchimiste** ; la description de l'Alchimiste
      passe à la ligne sans déborder de l'écran ; la liste montre ses 6 tours.
- [ ] Après avoir choisi l'Alchimiste, la roue ne contient que ses 6 tours, avec nom,
      description et coût. Le HUD affiche « Alchimiste ».
- [ ] Les quatre tours de l'Écuyer qui n'avaient pas de barre de vie (Bouncer, Slice N Dice,
      Bowling Ball, Mortar) en ont une une fois entamées.
- [ ] **Alambic givrant** : cercle de portée à la pose ; les monstres qui entrent dans le rayon
      ralentissent nettement (flocons), et reprennent leur vitesse en sortant.
- [ ] **Projecteur d'acide** : cône large à la pose, orientable à la molette ; les monstres
      devant lui perdent un peu de vie (particules vertes) ; ceux de derrière, rien.
- [ ] Corrosion : un monstre arrosé meurt plus vite sous une tourelle ou sous tes coups qu'un
      monstre non arrosé.
- [ ] **Lance-fioles** : tire dans toutes les directions ; une flaque de flammes reste 3 s à
      l'endroit visé et blesse les monstres qui y restent. Aucun bloc ne brûle.
- [ ] **Pylône catalyseur** : particules d'enchantement au-dessus des tours voisines ; une
      tourelle à côté tue plus vite le mannequin / un monstre qu'une tourelle isolée.
- [ ] **Condenseur de mana** : un monstre tué dans son rayon lâche deux cristaux au lieu d'un ;
      hors du rayon, un seul.
- [ ] **Cuve instable** : les monstres de mêlée l'attaquent en priorité ; quand ils la
      détruisent, explosion (son + particules) et ils perdent beaucoup de vie. La retirer à la
      main ne fait rien exploser, et aucun bloc de la map n'est cassé.
- [ ] **Fiole de givre** (sort 1) : vise le sol près d'un groupe ; ils sont presque figés 3 s.
      Recharge de 8 s affichée sur le HUD.
- [ ] **Catalyse** (sort 2, maintenue) : particules violettes sur les tours à moins de 8 blocs,
      le mana descend vite, et tout s'arrête en relâchant.
- [ ] Touche `U` sur un Condenseur ou un Pylône : l'amélioration passe (le bonus augmente, non
      affiché pour l'instant).
- [ ] En multijoueur : un Pylône d'Alchimiste renforce bien les tours d'un Écuyer.
- [ ] Avis attendu : les noms, les rôles et les chiffres. Le Condenseur rend-il le mana trop
      facile ?

## Héros Ingénieur, ses six tours et ses deux sorts (2026-11-16)

Branche `feature/heros-ingenieur`. Effets couverts par le gametest `engineer_towers`, rien vu en
jeu.

- [ ] Touche `H` : l'Ingénieur est proposé ; sa roue contient ses 6 tours.
- [ ] **Barricade blindée** : entamée par les monstres, ses PV remontent seuls (1 PV toutes les
      2 s) ; les monstres de mêlée s'y attaquent en priorité.
- [ ] **Tourelle à répétition** : flèches en rafale (environ 3 par seconde), cône de 60°.
- [ ] **Tourelle longue portée** : cône très étroit à la pose, tire à plus de 20 blocs, un tir
      toutes les 4 s qui tue un zombie d'un coup.
- [ ] **Marteau-pilon** : son de piston et nuage quand un monstre approche ; les monstres sont
      blessés et projetés en arrière.
- [ ] **Bobine magnétique** : les monstres à portée dévient vers elle et piétinent autour.
      À signaler si l'effet est trop faible ou s'ils restent bloqués pour toujours.
- [ ] **Station de réparation** : particules vertes sur les tours voisines entamées, leurs PV
      remontent ; la station elle-même ne se répare pas.
- [ ] **Réparation d'urgence** (sort 1) : les tours proches regagnent la moitié de leur vie,
      recharge de 20 s affichée.
- [ ] **Champ de force** (sort 2, maintenue) : pendant la canalisation, les tours proches ne
      perdent plus de vie ; le mana descend très vite.
- [ ] Avis attendu : noms, rôles, chiffres.

## Héros Géomancien, ses six tours et ses deux sorts (2026-11-16)

Branche `feature/heros-geomancien` (contient aussi l'Alchimiste et l'Ingénieur). Effets couverts
par le gametest `geomancer_towers`, sauf la Pierre de vie ; rien vu en jeu.

- [ ] Touche `H` : quatre héros proposés ; la roue du Géomancien contient ses 6 tours.
- [ ] **Haie de ronces** : les monstres qui la frappent perdent de la vie à chaque coup ; elle
      ne blesse pas un monstre qui passe à côté sans la toucher.
- [ ] **Totem de boue** : toutes les 4 s, les monstres à portée s'arrêtent net 1,5 s
      (éclaboussures), puis repartent.
- [ ] **Geyser** : les monstres proches sont projetés à 3-4 blocs de haut et retombent blessés.
      À signaler s'ils retombent derrière un mur ou restent coincés.
- [ ] **Lance-rochers** : avec une brute et des zombies à portée, c'est la brute qui est visée ;
      elle s'arrête une seconde à chaque coup.
- [ ] **Flèche de cristal** : sur un groupe serré, étincelles sur plusieurs monstres à la fois ;
      sur un monstre seul, un seul touché.
- [ ] **Pierre de vie** (pas de test automatique) : blessé, se tenir à moins de 6 blocs rend 1
      cœur toutes les 2 s, avec un cœur au-dessus de la tête ; rien à pleine vie.
- [ ] **Séisme** (sort 1) : les monstres autour de toi sautent en l'air et sont blessés ;
      recharge de 10 s affichée.
- [ ] **Peau de pierre** (sort 2, maintenue) : tu encaisses nettement moins, tu marches plus
      lentement, et l'effet cesse en relâchant.
- [ ] Les quatre héros : passer de l'un à l'autre entre deux vagues ; les tours déjà posées par
      l'ancien héros restent et fonctionnent.
- [ ] Avis attendu : noms, rôles, chiffres ; y a-t-il un héros clairement trop fort ou inutile ?

## Armes de héros et bonus de niveau (2026-11-16)

Branche `feature/armes-de-heros` (contient les quatre héros). Couvert par le gametest
`hero_weapons` ; rien vu en jeu.

- [ ] En se connectant, l'arme du héros est dans l'inventaire (une épée pour l'Écuyer).
- [ ] Changer de héros (`H`) : l'ancienne arme disparaît, la nouvelle arrive, un seul exemplaire.
- [ ] Jeter l'arme (`A`/`Q`) : elle revient aussitôt, rien ne tombe au sol.
- [ ] Mourir puis réapparaître : l'arme est là, aucune arme au sol à l'endroit de la mort.
- [ ] **Sacoche de fioles** (clic droit) : traînée violette, éclat à l'endroit visé, plusieurs
      monstres proches blessés d'un coup.
- [ ] **Pistolet à rivets** : un monstre lointain (20 blocs) perd de la vie ; tir rapide.
- [ ] **Bâton de géomancien** : courte portée, le monstre touché ralentit 2 s.
- [ ] La recharge se voit sur l'icône de l'arme ; impossible de tirer pendant.
- [ ] Tirer à travers une zone interdite (marqueur invisible) fonctionne ; une tour ou un mur
      arrête le tir.
- [ ] Clic droit avec l'arme **pendant le mode pose de tour** : la pose reste prioritaire, à
      signaler sinon.
- [ ] En créatif, l'arme d'un autre héros (`/give @s dungeon_defenders:engineer_rivet_gun`)
      refuse de tirer avec un message.
- [ ] Bonus de niveau : au niveau 5, un monstre meurt en moins de coups qu'au niveau 1.
- [ ] L'écran de choix de héros montre l'arme comme icône de chaque héros.
- [ ] Avis attendu : clic droit pour tirer (ou clic gauche ?), dégâts, cadence.

## Caractéristiques à répartir et progression conservée à la mort (2026-11-16)

Branche `feature/points-de-stats` (contient tout le reste). Calculs couverts par le gametest
`hero_stat_points` ; l'écran n'a jamais été affiché.

- [ ] **Mourir une fois** (correctif) : niveau, expérience et héros sont conservés au retour.
      Avant, on revenait niveau 1 en Écuyer.
- [ ] Touche `K` : l'écran s'ouvre, « Points à répartir : 0 » au niveau 1, boutons `+` grisés.
- [ ] Passer un niveau : message « 1 point(s) de caractéristique à répartir (touche K) ».
- [ ] `+` sur **Vitalité** : la barre de vie du HUD passe à 22 PV max ; les textes ne se
      chevauchent pas et le compteur de points descend.
- [ ] **Puissance** : un monstre meurt en un peu moins de coups.
- [ ] **Rapidité** : on court un peu plus vite (peu visible avec un seul point).
- [ ] **Maîtrise des tours** : une tour posée APRÈS avoir mis des points tue plus vite qu'une
      tour posée avant ; améliorer l'ancienne (`U`) lui donne le bonus.
- [ ] « Tout reprendre » : les points reviennent, les PV max redescendent ; refusé en Combat.
- [ ] Les points survivent à une déconnexion, à la mort et à un changement de héros.

## Butin et Forge (2026-11-17)

Branche `feature/butin-et-forge` (contient tout le reste). La logique est couverte par les
gametests `loot_generation` et `loot_equipment`. **Tout ce qui est client est à voir pour la
première fois** : c'est là que je m'attends aux problèmes. Poser une Forge depuis l'onglet
créatif du mod.

- [ ] En Combat, des monstres lâchent parfois une arme qui brille ; marcher dessus ne la ramasse
      pas.
- [ ] Vague nettoyée : une arme apparaît aux pieds de chaque joueur.
- [ ] Près d'un objet : un encadré sous le viseur avec le nom coloré, les bonus et
      « [E] Ranger [F] Équiper » ; il disparaît en s'éloignant.
- [ ] **E** range l'objet (message) **sans ouvrir l'inventaire vanilla**. Loin de tout objet, E
      ouvre l'inventaire comme d'habitude.
- [ ] **F** équipe directement **sans faire passer l'arme en main gauche** ; l'ancienne arme de
      butin part dans l'inventaire.
- [ ] Arme d'un autre héros : l'encadré ne propose que Ranger ; F affiche un refus.
- [ ] Clic droit sur la Forge : l'écran s'ouvre, onglet Inventaire, second onglet grisé.
- [ ] Les cases montrent une icône avec un cadre de la couleur de la rareté (à signaler si le
      cadre est décalé ou a une taille bizarre) ; cliquer une case affiche son détail à droite.
- [ ] Équiper depuis la Forge : l'arme passe en « Arme équipée », l'ancienne prend sa case.
- [ ] Déséquiper, Détruire, et les flèches de page fonctionnent ; les textes ne se chevauchent
      pas.
- [ ] Les bonus se sentent : PV max sur le HUD, dégâts sur un monstre ou le mannequin.
- [ ] Changer de héros : chacun retrouve son arme équipée.
- [ ] Gagner une map : l'arme de la dernière vague est déjà dans l'inventaire au retour.
- [ ] Inventaire, arme équipée : conservés après déconnexion et après la mort.
- [ ] Avis attendu : fréquence du butin (trop, pas assez ?), force des bonus, mise en page de la
      Forge, et le fait qu'une arme soit réservée à son héros.

## Refonte des interfaces (2026-11-24)

Branche `feature/interfaces` (contient tout le reste). Purement visuel : je n'ai vu aucun de
ces écrans, la mise en page est calculée à la main. **Essayer aussi en échelle d'interface
maximale** (Options > Vidéo), c'est là que ça risque de déborder. Une capture par écran qui cloche
m'aide beaucoup.

- [ ] **Roue des tours** : emplacements ronds avec numéro et coût ; au centre le mana, puis la
      tour survolée en grand ; fiche à droite avec nom, coût, description et chiffres. Une tour
      trop chère est voilée avec son coût en rouge ; à la Taverne, « Gratuite à la Taverne ».
- [ ] Touches **1 à 6** dans la roue : posent directement la tour correspondante.
- [ ] **Fiche de tour** (regarder une tour) : à droite du viseur, niveau en pastilles, jauge de
      PV, chiffres, et « [U] Améliorer : X mana » ; les chiffres ne se chevauchent pas.
- [ ] **Forge** : panneau unique avec les onglets au-dessus ; grille de cases creusées, cadre de
      rareté (pas de cadre pour Commun) ; infobulle au survol ; armes d'un autre héros
      assombries ; comparaison en vert/rouge avec l'arme équipée.
- [ ] Forge : **Détruire** passe à « Confirmer ? » au premier clic, détruit au second ; changer
      de case annule. **Double-clic** sur une case l'équipe.
- [ ] Forge, **Tri** (branche `feature/forge-tri`) : le bouton fait défiler récent → rareté →
      dégâts ; « récent » montre la dernière arme ramassée en premier. **Filtre** « Mon héros » ne
      garde que les armes du héros joué. Équiper/Détruire agit bien sur l'arme cliquée, quel que
      soit le tri.
- [ ] **Caractéristiques** (`K`) : panneau, héros et niveau en tête, une jauge par
      caractéristique avec « 3 / 20 » dedans, boutons + alignés.
- [ ] **Choix de héros** (`H`) : cartes à gauche (« actuel » sous le héros joué), fiche à droite
      avec grande icône, arme, description, six cases de tours (infobulle) et les deux sorts ;
      double-clic sur une carte confirme ; bouton Annuler.
- [ ] **Butin au sol** : encadré bordé de la couleur de rareté, bonus comparés à l'arme équipée,
      touches dessinées en pastilles.
- [ ] Avis attendu : l'ambiance (panneaux bruns et dorés) te va-t-elle, ou tu préfères autre
      chose (plus sombre, plus vanilla, textures dessinées) ?

## Projectiles des armes de héros (2026-11-24)

Branche `feature/projectiles-armes`. Effets couverts par le gametest `hero_weapons` ; le vol et le
rendu n'ont jamais été vus.

- [ ] **Sacoche de fioles** : une fiole visible part en légère cloche, éclate (particules
      violettes, son de verre) et blesse les monstres autour.
- [ ] **Pistolet à rivets** : une pépite part tout droit, très vite ; seul le monstre touché est
      blessé.
- [ ] **Bâton de géomancien** : un silex part tout droit ; les monstres touchés sont ralentis.
- [ ] Un monstre qui bouge peut être raté (c'est voulu) ; un mur ou une tour arrête le tir ; un
      autre joueur devant toi ne bloque pas le tir.
- [ ] Le projectile part bien du centre de l'écran (pas décalé à gauche/droite).
- [ ] Avis attendu : vitesses et cloche de la fiole, à régler si besoin.

## Monstres de l'Atelier (2026-11-25)

Voir [ATELIER.md](ATELIER.md). Rien à tester tant qu'aucun monstre n'est déployé depuis l'Atelier : le code a été
essayé en local avec une copie du « gluant » (chargement, IA de vague, impact, gametests), jamais affiché à l'écran.

- [ ] **GeckoLib** : `build/mod-deps/geckolib-neoforge-26.1.2-5.5.2.jar` est dans `mods/` (client **et** serveur
      dédié), sinon le mod refuse de se charger.
- [ ] Le log de démarrage dit `Atelier : N monstre(s) chargé(s) [...]`, sans fiche rejetée (sinon, chaque problème est
      listé juste au-dessus).
- [ ] L'œuf est dans l'onglet « Dungeon Defenders » (et « Œufs d'apparition »), avec son apparence et son nom.
- [ ] Le monstre s'affiche avec son modèle, à la bonne taille ; `idle` à l'arrêt, `walk` en marchant.
- [ ] Variantes : plusieurs œufs donnent des textures différentes ; `/summon dungeon_defenders:<id> ~ ~ ~ {Variante:"<id>"}`
      force une variante ; elle reste après avoir quitté et relancé le monde.
- [ ] Glowmask : les parties lumineuses brillent dans le noir (seulement si la texture en a un).
- [ ] En survie, un monstre `hostile` vient te frapper : l'animation `attack` se joue et les dégâts tombent **au moment
      du coup** (pas au début du geste) ; reculer pendant le geste permet d'esquiver.
- [ ] Dans une vague (spawner avec l'ennemi `dungeon_defenders:<id>`) : il attaque tours et cristal avec son animation,
      les dégâts tombent à l'impact ; les tours le visent ; il donne XP, score, mana.
- [ ] Blessé, il joue `hurt` (s'il l'a) ; mort, il joue `death` sans basculer sur le côté puis disparaît.
- [ ] Sons `ambient`, `hurt`, `death` de sa fiche, et sons des keyframes de ses animations.
- [ ] Un monstre volant (`"deplacement": "vol"`) vole, reste suspendu à l'arrêt, ne prend pas de dégâts de chute.
- [ ] **Objets** de l'Atelier : dans l'onglet « Dungeon Defenders », avec leur texture, leur nom, la couleur de leur
      rareté ; la nourriture se mange.
- [ ] **Blocs** : texture (ou modèle converti), son, lumière ; un bloc `modele` se sélectionne et se heurte selon sa
      forme ; il tombe une fois cassé (avec le bon outil s'il a un `niveau`).

## Général

- [ ] Aucune erreur/exception dans les logs (`run/logs/latest.log`) au chargement du mod ni
      à l'usage des sections ci-dessus.
- [ ] Les fonctionnalités précédentes (Cristal d'Eternia, Piège à Pics, IA zombie) n'ont pas
      régressé — rien dans ce qui précède ne les touche directement, mais à vérifier une fois
      qu'un test complet est possible.

## Une fois testé

Reporter les résultats dans [05-etat-et-problemes-connus.md](05-etat-et-problemes-connus.md)
(déplacer ce qui fonctionne vers « Ce qui est implémenté », et ce qui casse vers
« Ce qui reste »), puis vider ou réduire ce fichier aux prochaines fonctionnalités non
testées.

## Blocs de la taverne (2026-11-27)

Voir [ATELIER.md](ATELIER.md#les-objets-et-les-blocs). Déployés avec les blocs du puits (96 en tout) : les 96 fiches se
chargent sans rejet et passent le gametest.

- [ ] Le log de démarrage dit `Atelier : … 96 bloc(s) [puits_arche_cle, …]`, sans bloc rejeté.
- [ ] Les 96 blocs (taverne et puits) sont dans l'onglet « Dungeon Defenders », avec leur modèle et leur nom (pas de damier violet et noir).
- [ ] **Orientés** (banc, comptoir, étagère, console, torche murale, fenêtres, foyer…) : posés, ils regardent le joueur ;
      un objet mural se retrouve dos au mur visé ; la boîte de sélection tourne avec le modèle.
- [ ] **Poutre** (`taverne_poutre`) : posée contre un mur, elle se couche dans l'axe, bouts en section.
- [ ] **Porte** : pose les deux moitiés, s'ouvre au clic, charnière du bon côté (deux portes côte à côte s'ouvrent en
      miroir), son du chêne ; cassée, ne donne qu'une porte.
- [ ] **Trappe** (en haut / en bas d'un bloc, ouverte), **escalier** (angles intérieur et extérieur qui se forment seuls),
      **dalle** (haut, bas, deux dalles qui font un bloc plein), **barrière** (se raccorde aux voisines et au portillon),
      **portillon** (s'ouvre, laisse passer).
- [ ] Le verre des fenêtres et des lanternes est translucide.
- [ ] Les lanternes, la torche, le lustre, les bougies et le foyer éclairent.
- [ ] **Variantes** (`puits_roche`, `puits_mur_*`, `taverne_mur_pierre`) : un mur posé mélange plusieurs aspects au
      hasard, sans couture.
- [ ] **Puits** : la margelle droite et ses angles en arc forment un anneau fermé ; arche de 3 blocs (côtés tournés au
      placement + clé) ; grand portail (montants, linteau, battants) ; estrade du cristal 3 × 3 avec ses bords et angles.
- [ ] `puits_eau` et les toiles sont translucides ; on marche le long de la passerelle à corde.

## Taverne construite par l'Atelier (2026-11-27)

Voir [ATELIER.md](ATELIER.md#les-objets-et-les-blocs). Captures de référence : `maps/taverne/captures/` de l'Atelier.

- [ ] **Rejoindre un monde** fonctionne (solo, et serveur lancé par `runServer`) : plus d'erreur « Failed to serialize
      ResourceKey[minecraft:test_instance / …] ». Corrigé le 2026-11-27, vérifié par le gametest
      `test_instances_serializable`.
- [ ] Nouveau monde (ou monde existant rechargé) : la nouvelle taverne remplace l'ancienne, sans morceau de
      l'ancienne qui dépasse autour.
- [ ] On arrive sur le tapis, trois blocs après la porte d'entrée, regard vers l'intérieur.
- [ ] Le **cristal** sur l'estrade au fond ouvre l'écran de choix de map ; partir en map puis revenir ramène sur le tapis.
- [ ] La **forge** (coin nord-ouest) ouvre son écran ; le **mannequin** (aire d'entraînement, sud-ouest) est en place.
- [ ] Portes, portillons et trappe s'ouvrent ; l'escalier mène à la mezzanine ; on ne peut tomber nulle part dans le vide.
- [ ] Éclairage : lustres, lanternes, torches et cheminée suffisent, de jour comme la nuit (heure figée).
- [ ] Le rendu ressemble aux captures de l'Atelier (pas de damier violet et noir, blocs orientés dans le bon sens).
- [ ] Après un redémarrage, la taverne est reposée à l'identique.

## Taverne mise à jour : flammes, chaîne, colombages, cristal, forge et mannequin (2026-11-27)

Voir [ATELIER.md](ATELIER.md#les-objets-et-les-blocs).

- [ ] Les flammes (lustre, lanternes, torches, bougies, foyer) bougent, et restent lumineuses dans l'ombre.
- [ ] `taverne_chaine` empilée au-dessus d'un lustre s'y raccorde sans trou ; le grand lustre dépasse de son bloc sans
      disparaître quand on tourne la caméra.
- [ ] Murs à colombages : poteaux et traverses lisibles en mur, l'écharpe inverse fait des chevrons.
- [ ] Escalier : toutes les faces sont visibles dans les 4 directions, en bas et en haut.
- [ ] Le **cristal de la taverne**, la **forge** et le **mannequin** ont leurs modèles (plus de textures vanilla) ; leur
      boîte de sélection suit le modèle ; la forge éclaire.
- [ ] Posés à la main, la forge et le mannequin regardent le joueur. Dans la taverne, la forge regarde la salle (sud) ;
      le mannequin regarde le sud tant que l'Atelier n'a pas redéployé avec l'orientation (il devrait regarder l'est).
- [ ] Le mannequin n'est plus un zombie : seul le modèle se voit, et les tours lui tirent toujours dessus.

## Les 24 tours animées (2026-11-28)

Déployées par l'Atelier (`ec44011`). Gametest `atelier_towers` : les 24 sont chargées, la tourelle à harpon vise sa
cible et lance son harpon, elle joue sa destruction puis disparaît. Rien de cela n'a été vu à l'écran.

- [ ] Chaque tour posée joue `build` (elle grandit depuis 0), puis `idle`.
- [ ] **Orientation** : posée vers chacune des 4 directions, la tour regarde bien du côté choisi dans la roue.
- [ ] **Visée** : la tête des tourelles (harpon, répétiteur, longshot, mortier, rocher, fiole, acide, bowling) suit le
      monstre visé. Si elle tourne à l'envers ou de côté, ou si elle lève le canon quand elle devrait le baisser, me le
      dire : le sens est calculé, pas vérifié à l'œil.
- [ ] Le mortier : vertical au repos, il penche vers l'avant pour viser loin.
- [ ] Le geste `attack` à chaque tir (sans recommencer en boucle sur le répétiteur) ; Slice N Dice tourne tant qu'un
      monstre est au contact.
- [ ] Les projectiles partent de devant la tour (pas encore exactement du bout du canon) et volent vers le monstre.
- [ ] La Flèche de cristal : un trait d'étincelles vers sa cible.
- [ ] Une tour détruite joue `destroy` (elle rétrécit), puis disparaît ; la Cuve explose au bon moment de l'animation.
- [ ] `hurt` quand un monstre la frappe, `upgrade` à l'amélioration, `repair` sur la barricade de fer.
- [ ] La barre de vie reste au-dessus des tours.

## Retour à la première taverne comme hub (2026-11-28)

À la demande de Corentin (transmise par l'Atelier), `structure/tavern.nbt` est revenu à la première taverne (`taverne`,
35 × 28 × 30), à la place de la halle, avec la nouvelle cheminée `taverne_cheminee` (3 × 2, sur le mur ouest,
déploiement `c1bc1f6`).

- [ ] La cheminée est entière, tournée vers la salle ; on la sélectionne et on la heurte sur ses 6 blocs.
- [ ] En créatif (onglet « Blocs : Taverne »), poser une cheminée la pose entière ; casser une de ses parties la retire
      toute.

- [ ] Nouveau monde : on arrive dans la première taverne ; cristal, forge et mannequin fonctionnent.
- [ ] Monde existant : la taverne posée est bien la première (la zone est nettoyée et reposée au chargement).

## Taverne en halle (2026-11-28, remplacée le même jour par la première taverne)

Déployée par l'Atelier (commit `914a1a1`, « map: taverne_halle »), elle remplace la précédente : 35 × 31 × 46, un
cristal, une arrivée, une forge, un mannequin, un support d'armure décoratif.

- [ ] Nouveau monde : on arrive dans la halle, le cristal, la forge et le mannequin fonctionnent.
- [ ] **Entités dupliquées (corrigé le 2026-11-28, `ZoneReset`)** : après plusieurs redémarrages, un seul support
      d'armure (« Le client qui n'a jamais payé ») et un seul mannequin. Dans un monde qui a connu l'ancienne taverne,
      les supports d'armure qui flottaient dans la nef ont disparu.
- [ ] Aller en map puis revenir à la taverne : le support d'armure est toujours là (une seule fois).
- [ ] Arrêter le serveur en pleine partie, le relancer, relancer une partie sur la même map : aucun monstre de la
      partie interrompue ne réapparaît.


## Blocs animés : forge, mannequin, cristaux (2026-11-28)

Modèles animés de l'Atelier (`dd_forge_v2`, `dd_dummy`, `dd_cristal_v2`, commit `d769cc0`), branchés sur les blocs du jeu
(voir [ATELIER.md](ATELIER.md#les-blocs-animés)). Rien de tout ça n'a été vu à l'écran : seuls les gametests sont passés.

- [ ] **Sens** : la forge et le mannequin de la taverne regardent du même côté qu'avant (le modèle animé est tourné par
      GeckoLib selon `facing`, comme le modèle fixe l'était par l'état de bloc). S'ils sont dos au joueur ou de profil,
      le dire : c'est une ligne à changer.
- [ ] La forge, le mannequin et le cristal de la taverne bougent au repos (`idle`) ; leurs parties lumineuses (feu de la
      forge, cristal) brillent dans le noir (glowmask).
- [ ] **Forge** : ouvrir son écran l'ouvre (`open` puis `opened` en boucle) ; le fermer (bouton, Échap) la referme
      (`close`). À deux joueurs : elle ne se referme qu'une fois le dernier écran fermé.
- [ ] **Mannequin** : un coup d'épée ou d'une tour le fait réagir (`hurt`) ; un coup d'au moins 8 dégâts, plus fort
      (`hurt_heavy`).
- [ ] **Cristal d'Eternia** (en map) : il a le modèle animé du cristal de la taverne, avec sa barre de vie au-dessus. À
      0 PV, il joue sa destruction ; l'explosion tombe au bon moment de l'animation (0,4 s), puis il disparaît et la
      partie est perdue. Aucune image où il revient entier juste avant de disparaître.
- [ ] Sa hitbox reste de 3 blocs de haut (inchangée) pour un modèle d'environ 2 blocs : dire si ça gêne.
- [ ] `/dd_bloc_anim <pos> <role>` (rôles proposés par la complétion) joue chaque rôle sur un bloc animé, décors
      `dd_*` compris.
- [ ] Le décor `dd_forge_v2` posé en créatif est animé lui aussi (`idle`).

## Les deux maps du puits (2026-11-28)

`puits_a` « La Salle du Puits » et `puits_b` « La Citerne engloutie », dans le pack « dungeon_defenders » de l'écran du
cristal de la taverne. Les gametests `map_paths_*` ont lâché un monstre de chaque sorte à chaque spawner : tous arrivent
au cristal, en 10 à 27 s. Ils bloquaient avant une correction de notre côté (les monstres traversaient la margelle et les
passerelles comme si elles n'existaient pas).

- [ ] Les deux maps apparaissent dans l'écran du cristal, avec leur aperçu.
- [ ] Une partie complète (5 vagues) sur chacune : les monstres de chaque entrée arrivent au cristal, sans rester
      coincés ni tomber dans l'eau.
- [ ] **`puits_a`** : l'entrée nord passe autour du puits (ou par-dessus la margelle) ; l'entrée haute de l'ouest
      descend ses escaliers.
- [ ] **`puits_b`** : les monstres traversent les passerelles vers l'île du cristal sans tomber.
- [ ] Place pour les tours le long des chemins ; les zones interdites (`no_build_zone`) sont au bon endroit.
- [ ] La lumière : on voit les monstres arriver.
- [ ] Choisir : garder les deux, ou une seule (laquelle).

## Les deux maps de la fonderie et le cristal sur l'estrade (2026-11-28)

`fonderie_a` « Le Cœur de la Fonderie » et `fonderie_b` « La Halle de Coulée », après les maps du puits dans l'écran du
cristal. Les gametests `map_paths_fonderie_*` : tous les monstres arrivent au cristal (9 à 35 s).

- [ ] Les deux maps apparaissent, avec leur aperçu.
- [ ] Dans les quatre maps (puits et fonderie), le cristal est maintenant **posé sur l'estrade**, un bloc plus haut.
- [ ] Une partie complète sur chaque fonderie : chemins, place pour les tours, lumière, métal fondu qui ne brûle pas.
- [ ] Choisir : garder les deux, ou une seule.

## Les 9 monstres de l'Atelier, ennemis des vagues (2026-11-28)

Les vagues font venir les monstres de l'Atelier à la place des mobs vanilla : gobelin (zombie), archer elfe noir
(squelette), kobold (coureur), ogre (brute), mage elfe noir (tireur d'élite). Quatre ennemis de plus ont leur œuf : orc,
guerrier elfe noir, squelette colosse, wyverne (dans aucun spawner pour l'instant). Les gametests : les chemins des
quatre maps passent, l'archer lance sa flèche, le kobold explose sur sa cible et la tour d'à côté.

- [ ] Une partie sur une map du puits : chaque monstre est animé (marche, attaque, mort), à la bonne taille.
- [ ] L'archer et le mage jouent leur geste de tir, et leur flèche ou leur orbe part vers le cristal (de devant leurs
      yeux, pas encore du bout de l'arc ou du bâton).
- [ ] Le kobold joue sa mèche, explose sur une tour, abîme aussi les tours voisines, et meurt.
- [ ] L'ogre à 0,8 (2,6 blocs de haut) : à la bonne taille à l'écran aussi ? (si le modèle reste grand, c'est que GeckoLib
      ne suit pas l'attribut de taille).
- [ ] La wyverne, posée à l'œuf, vole vers le cristal.
- [ ] Les œufs des 9 monstres ont leur apparence (un œuf teint aux couleurs du monstre) et leur nom ; ce sont aussi les
      icônes des ennemis dans l'écran du spawner.
- [ ] **Les sons** : chaque monstre a ses sons (repos, blessure, mort, et ceux de ses gestes) ; chaque tour joue les
      siens (pose, tir, coup reçu, amélioration, destruction). Personne ne les a encore écoutés.

## Onglets créatifs par map (2026-11-28)

- [ ] Après l'onglet « Dungeon Defenders » (blocs de jeu, objets), un onglet « Blocs : Taverne » (blocs `taverne_*` et
      les décors cristal, forge, mannequin), puis « Blocs : Puits ». Les icônes sont un tonneau et une margelle.
- [ ] Plus aucun bloc de décor dans l'onglet « Dungeon Defenders ».

## Onglet créatif « Monstres » (2026-11-28)

Juste après l'onglet « Dungeon Defenders », avant les onglets de blocs.

- [ ] Cinq œufs, dans l'ordre : Œuf : Zombie, Squelette, Brute, Coureur, Tireur d'élite. Chacun a l'icône de l'ennemi
      (œuf de zombie, de squelette, hache en fer pour la brute, œuf de husk, de stray).
- [ ] Clic droit au sol avec l'œuf de la brute : c'est une **brute** (plus grosse, plus de PV, barre de vie), pas un
      zombie ordinaire ; elle part vers le cristal comme celles des spawners.
- [ ] En multijoueur (serveur du homelab), l'onglet est rempli aussi (il vient de la liste reçue du serveur).
- [ ] À savoir : un ennemi posé à l'œuf pendant une vague compte dans les monstres tués, il peut donc finir la vague
      plus tôt (comme un œuf vanilla avant).

## Départ des tirs, projectiles lumineux, geste du condenseur (2026-11-29)

- [ ] Archer elfe noir et mage elfe noir face au cristal : la flèche part de la **pointe de la flèche** de l'arc, l'orbe
      du **bout du bâton**, plus de devant les yeux.
- [ ] Tourelle à harpon, à répétition, longue portée, mortier, lance-fioles, lance-rochers, pulvérisateur d'acide,
      bowling (geste seulement), flèche de cristal : le projectile ou l'effet part de la **bouche** du modèle, aussi
      quand la tête est tournée vers une cible sur le côté. Essayer les 4 orientations de pose.
- [ ] Mortier et lance-fioles : l'obus et la fiole **brillent** dans le noir (calque lumineux).
- [ ] Un monstre meurt dans le rayon d'un Condenseur de mana : le condenseur joue son geste en lâchant le cristal en
      plus. Avec deux condenseurs qui se recouvrent, un seul (le plus amélioré) le joue.

## Les nouveaux ennemis dans les vagues (2026-11-29)

- [ ] Puits A ou B : des orcs arrivent dès la vague 3 et des squelettes colosses en vagues 4-5, sans rester coincés
      (l'orc est large : surveiller le passage sous le treuil du puits A, il doit prendre le détour).
- [ ] Fonderie A ou B : guerriers elfes noirs dès la vague 2, orcs dès la 3, squelettes colosses en 4-5, deux wyvernes
      en vague 5 avec la brute.
- [ ] La difficulté reste correcte : les totaux par vague n'ont presque pas bougé, mais ces monstres frappent plus fort
      que les zombies.

## Écran de choix des maps, style « table de guerre » (2026-11-29)

- [ ] Clic droit sur le cristal de la taverne : l'écran ressemble à `art/ui/choix_maps/controle_ecran_x3.png` (panneau
      de bois cerclé de laiton, ruban rouge du titre, parchemin, rubans de difficulté).
- [ ] Survol : les planches s'éclaircissent avec un liseré d'or, le texte passe en blanc ; le pack choisi est enfoncé,
      texte or, fanion rouge à gauche ; la difficulté choisie est vive avec sa rosette, son texte décalé à droite.
- [ ] Flèches : changent de map, le nom et « 2 / 5 » à l'encre sur le parchemin suivent.
- [ ] Créatif : « Supprimer cette map » en rouge, « Prendre l'aperçu » grisé sur une map du jar ; les deux marchent.
- [ ] Échelle d'interface 4 (ou petite fenêtre) : version compacte, rien ne déborde ni ne se chevauche.
- [ ] Plus de 6 packs (5 en compact) : rail et curseur à droite de la liste, la molette fait défiler.

## Modèles des armes de héros (2026-11-29)

Les 4 armes (épée d'écuyer, sacoche de fioles, pistolet à rivets, bâton de géomancien) ont leur modèle 3D de l'Atelier.
Seul le rendu en icône a été vérifié, par la session Modèles. À regarder en jeu :
- en main, à la 1re et à la 3e personne (position, angle, taille) : l'épée et le bâton sont en diagonale comme les
  outils, la fiole droite, le pistolet canon vers l'avant ;
- l'icône dans la barre d'accès rapide, la Forge et le choix du héros ;
- posées au sol (butin) et dans un cadre.
Un décalage ou une rotation à corriger se demande à la session Modèles (réglages `display`), pas à la main.

## Maps « à voies » (2026-11-29)

`puits_a2`, `puits_b2` et `fonderie_a2`, juste après leur map d'origine dans l'écran de choix (« La Salle du Puits (voies) »,
« La Citerne engloutie (chaussées) », « Le Cœur de la Fonderie (voies) »). Les gametests font arriver chaque monstre au cristal ; à voir en jeu :
- [ ] aucun monstre ne sort des voies, ni ne monte sur les terrasses ;
- [ ] un portillon **laissé ouvert** : les monstres passent-ils par l'escalier ?
- [ ] les tours se posent bien sur les terrasses, et la partie est plus intéressante que sur l'original ;
- [ ] les gros monstres (brute, ogre) ne restent pas coincés à la sortie des portails.

## Gel à « Sauvegarder et quitter » en solo (2026-11-30)

Le jeu ne répondait plus en quittant une partie solo. Cause : à l'arrêt, chaque spawner déchargé relançait le calcul du total de vague, qui relisait (donc rechargeait) les chunks des autres spawners, qui se redéchargeaient… en boucle. Correction : le calcul ignore les spawners dont le chunk n'est pas chargé, et spawners / coffres de mana ne font plus rien pendant l'arrêt du serveur.

- [ ] Lancer une map, puis « Sauvegarder et quitter » : retour au menu sans gel.
- [ ] Revenir dans le monde : le total de la vague est correct.

## Série « mage » : maps 5 et 6 de la campagne (2026-11-30)

`mage_a` « Les Appartements du Mage » et `mage_b` « La Bibliothèque de la Faille », 53 blocs `mage_*` dans l'onglet « Blocs : Mage ».
Les bougies, appliques, lustres et la carte du ciel sont **traversables** (`"collision": false` de leur forme, lu depuis ce jour).

- [ ] Les deux maps apparaissent après la fonderie, sous leur nom.
- [ ] `mage_b` : les trois chaussées au-dessus de la faille, les tours sur les éperons.
- [ ] `mage_a` : le cristal surélevé sous le carré d'arches, trois montées de quatre marches (corrigées par l'Atelier le 2026-11-30, les monstres larges calaient sur la dernière).
- [ ] On passe au travers d'une grappe de bougies (`mage_bougies`).

## Blocs des 10 séries de la campagne, et `alchimie_a` (2026-11-30)

Tous les blocs de la campagne sont déployés (690 blocs Atelier au total) : un onglet « Blocs : … » par série, de Mage à Sommet.

- [ ] Parcourir les onglets : chaque série a son icône, rien d'invisible ni de violet-noir.
- [ ] `alchimie_a` « Le Laboratoire de l'Alchimiste » (map 7) : quatre voies qui descendent vers la salle centrale, cristal entre quatre bobines.
- [ ] `alchimie_b` « La Distillerie » (map 8) : portes en hauteur dans le mur nord, viaducs qui descendent en tranchées vers la place du cristal ; passerelles des joueurs au-dessus.
- [ ] `communs_a` « Les Communs du Château » (map 9) : petite map à plafond bas, couloirs à angles, deux ailes qui convergent devant le cristal.
- [ ] `communs_b` « La Salle des Gens » (map 10) : tout à plat, voies à garde-corps. **À surveiller** : les joueurs traversent les voies par des paires de portillons ; un portillon laissé ouvert laisse sortir les monstres de leur voie.
- [ ] `armurerie_a` « La Salle d'Armes » (map 11) : quatre fosses à pics en carré au milieu de la salle, quatre portes qui convergent entre elles.
- [ ] `armurerie_b` « Le Donjon de l'Arsenal » (map 12) : voies en anneau autour d'un donjon (tours sur son toit), puis le cristal au sud.
- [ ] `cour_a` « La Salle d'Audience » (map 13) : nef à colonnades, tours sur les deux galeries hautes, quatre portes aux deux bouts.
- [ ] `cour_b` « L'Escalier d'Honneur » (map 14) : deux niveaux, cristal sur un balcon de la salle haute ; les monstres montent par trois volées murées creusées dans le grand escalier des joueurs.
- [ ] `trone_b` « Les Allées Royales » (map 16) : allées surélevées sur colonnes, en moulinet jusqu'au cristal ; tours posées au sol, dessous.
- [ ] `trone_a` « La Salle du Trône » (map 15) : entrée dédiée à l'ouest pour les brutes de la vague 5 (coins des voies sud élargis par l'Atelier, ils ne laissaient passer qu'1 de large). Une forge derrière le trône, utilisable comme celle de la taverne.
- [ ] `jardins_a` « Les Jardins de Nuit » (map 17) : à ciel ouvert, allées de gravier en contrebas, deux ponts sur le ruisseau, cristal sur la place des fontaines.
- [ ] `jardins_b` « La Roseraie » (map 18) : de plain-pied, quatre allées à clôtures en moulinet vers la pergola du cristal. **À surveiller** : portillons des joueurs, comme `communs_b`.
- [ ] `remparts_a` « Les Remparts » (map 19) : deux portes en hauteur sur les chemins de ronde, une au sol ; beaucoup de wyvernes. Ciel ouvert, fermé par des `minecraft:barrier` invisibles au-dessus des murs : vérifier que les wyvernes ne sortent pas et que rien ne gêne la caméra ni les tirs.
- [ ] `remparts_b` « La Lice » (map 20) : lices basses entre des murs, cristal dans une cour au nord.
- [ ] `fleches_a` « Les Flèches » (map 21) : plates-formes et ponts au-dessus des nuages, garde-corps au bord du vide, barrières au-dessus des murs.
- [ ] `fleches_b` « La Grande Flèche » (map 22) : quatre ponts autour d'une flèche centrale qui montent à la terrasse du cristal. **À surveiller** : portillons des joueurs.
- [ ] `sommet_a` « La Citadelle du Sommet » (map 23, 6 vagues) : cristal devant le mur du fond, tours d'angle à balistes, voies sous des arches en ruine le long du magma, entrée sud réservée aux gros monstres.
- [ ] `sommet_b` « L'Aire du Dragon » (map 24, 6 vagues) : sentiers, puis deux volées jusqu'à la cime du cristal (montées refaites par l'Atelier, ponts des joueurs retirés au-dessus des volées).

## Essais de map « Quartiers du Mage » (2026-11-30)

Le joueur n'aime pas les maps de campagne actuelles : trois essais très différents demandés à
l'Atelier (forme libre, cristal hors du centre, voies qui se rejoignent). Les trois passent
`map_paths_mage_essai_N`. **À comparer en jeu pour choisir la piste** avant de refaire les autres.

- [ ] `mage_essai_1` « L'Aile du Savoir » : en L, de plain-pied ; cristal au fond de l'aile sud ;
      les trois portes se rejoignent dans une salle de lecture, puis une allée à colonnade.
- [ ] `mage_essai_2` « La Tour de l'Astronome » : longue et étroite sur 4 niveaux ; cristal en
      hauteur sur l'observatoire ; une porte en hauteur avec une voie sur la galerie.
- [ ] `mage_essai_3` « La Fosse d'Invocation » : grotte irrégulière ; cristal au fond d'une
      fosse (6 blocs sous le sol), balcons des joueurs au-dessus ; vérifier que les monstres
      qui sautent du flanc des escaliers ne restent pas coincés.

## Faces cachées autour des tours (2026-11-30)

- [ ] Poser une tour contre un mur, sur un sol, à côté d'un bloc : les faces des blocs voisins
      restent visibles (plus de trou à travers lequel on voit le vide). Pareil autour du cristal
      d'Eternia. Correctif : `noOcclusion()` sur les 24 tours et le cristal dans `ModBlocks`,
      test `tower_blocks_no_occlusion`.
- [ ] `mage_essai_4` « La Bibliothèque à Galeries » (2026-12-01) : aucun portillon (cabinet du
      mage avec vraies portes), aucune clôture, galerie sur colonnes, sanctuaire en contrebas
      par un escalier d'apparat ; raccourci 2×2 pour les petits (gobelins, archers) ; chaque
      porte a ses monstres (lourds / tireurs dès V2 / meute). Passe `map_paths`.
- [ ] `mage_essai_5` « L'Amphithéâtre » : coulisses avec portes, gradins, scène. **Le test de
      chemins échouait** sur le passage 1×3 ; corrigé par l'Atelier (ca0d2fc) : raccourci 2×2
      trié par la hauteur (gobelins, archers), cristal décalé d'une case. Passe `map_paths`.

## Maps supprimées (2026-12-01)

Les entrées de maps plus haut (puits, fonderie, les 20 de la campagne, `mage_essai_1` à `3`) ne
sont plus à tester : ces maps ont été supprimées. Restent `mage_essai_4`, `mage_essai_5`,
`ruins_sanctuary` et la taverne. Les nouvelles puits / fonderie / mage / alchimie arriveront de
l'Atelier.

## Nouvelles maps du puits (2026-12-01, d'après les essais 4 et 5)

- [ ] `puits_a` « La Salle du Puits » : grande salle autour d'un puits à treuil, galerie haute sur
      arcades, crypte du cristal derrière trois passages voûtés ; ancien conduit 2×2 pour les
      gobelins (28-30 blocs contre 57-61). Passe `map_paths`.
- [ ] `puits_b` « Le Grand Puits » : puits carré descendu par corniches et escaliers, cristal sur
      une île au milieu d'un bassin ; escalier des porteurs d'eau pour les gobelins. Passe `map_paths`.

## Archers et mages à distance (2026-12-01)

- [ ] Un archer ou un mage elfe noir qui vise un joueur s'arrête à portée (3 à 14 blocs, `quand.distance`
      de sa fiche) et tire, au lieu de venir au corps à corps ; il ne frappe que si on est collé
      à lui. Test `atelier_archer_ranged`.

## Nouvelles maps de la fonderie (2026-12-01)

- [ ] `fonderie_a` « La Halle des Coulées » : plancher de coulée surélevé avec trois hauts
      fourneaux et le cristal, un grand escalier qui rassemble les voies, deux fosses de métal en
      fusion. Corrigée (65ea0e7 : wagonnet retiré de la voie ouest, carneau à 3 de large) ; `puits_a`
      aussi (conduit à porte de 3, rangées à plat). Passent 3 fois de suite. Les raccourcis de
      `puits_b`, `mage_essai_4` et `mage_essai_5` ont été repris (d4fee23…). **`puits_b` encore
      intermittent** : des monstres se bousculent au bout de la chaussée est et tombent dans le
      bassin ; signalé à l'Atelier (parapet, palier, ou île de plain-pied).
- [ ] `fonderie_b` « La Chaîne de Coulée » : halle coupée par un canal de métal en fusion avec
      trois passerelles, mezzanine des tireurs, cristal dans la salle des moules. Passe `map_paths`.

## Monstres piégés (2026-12-01)

- [ ] Un monstre poussé dans une fosse, un canal ou perché sur un décor d'où il ne peut plus
      rejoindre le cristal meurt au bout d'environ 10 s (sans chemin jusqu'au cristal) ou 30 s
      (immobile quoi qu'il arrive), compté comme tué : la vague peut finir.
      `SeekEterniaCrystalGoal#checkTrapped`, test `trapped_monster_dies`. À surveiller : un
      monstre simplement bloqué dans un embouteillage ne doit pas mourir avant 30 s.

## Nouvelles maps du mage (2026-12-01, à partir des essais 4 et 5)

- [ ] `mage_a` « La Bibliothèque à Galeries » : l'essai 4 corrigé, plus deux recoins meublés pour
      les tours (salle des cartes, observatoire). Passe `map_paths` 3 fois sur 3.
- [ ] `mage_b` « L'Amphithéâtre » : l'essai 5 enrichi (archives à rayonnages dos à dos sur la
      voie nord, promenoir décoré). Passe `map_paths` 3 fois sur 3.
- [ ] `puits_b` reprise (chaussées de 5 à muret plein, île 9×9 de plain-pied autour de
      l'estrade) : passe 5 fois sur 6 ; une brute est restée une fois plantée sur la chaussée est,
      juste avant la marche de l'île (signalé).
- [ ] Correctifs Atelier a2651ba (passent `map_paths` 3 fois sur 3) : `puits_b` estrade décalée
      d'une case (deux rangées à plat à l'arrivée des chaussées, cristal en plan (28, 6, 28)) ;
      `fonderie_b` portes sans chaîne de herse, mur plein au-dessus du cadre ; `mage_b` allées
      des archives à deux de large.
- [ ] `alchimie_a` « L'Officine de l'Athanor » (rang 7) et `alchimie_b` « Le Cloître des
      Distillateurs » (rang 8) : passent `map_paths` 3 fois sur 3. Pendant ces passes, `puits_b`
      a encore échoué 1 fois sur 3 au même endroit (brute arrêtée en (-21, 6, -26), chemin complet
      vers l'estrade). Cause : la limite de temps du test. Cette brute met 58 s pour une limite de 60 s.
      La limite passe à 120 s, et `puits_b` passe 3 fois sur 3. **À voir en jeu** : la trouves-tu trop longue ?

### Refonte des 8 maps (demandée le 2026-12-01)

Les maps se ressemblaient trop. L'Atelier refait les 8 maps (puits, fonderie, mage et alchimie, en _a et _b) :
- garder les principes, c'est-à-dire des chemins intégrés aux murs et au décor et des hauteurs venues de
  l'architecture ;
- varier la silhouette, la taille, les portes, la place du cristal et la verticalité ;
- **pas de salle de spawn dédiée** : le spawn des joueurs est dans la map elle-même ;
- **coffres de mana dispersés** dans la map.
Le modèle du coffre est demandé dans `~/homelab/modeles/a-faire/dungeon_defenders-coffre_mana.md`
(`dd_coffre_mana`, animations idle, open et reappear). Quand il sera livré, il faudra brancher son rendu sur `mana_chest`.
- [ ] Nouvelle série puits : `puits_a` « La Citerne » (dédale bas de piliers, quai à +2, arrivée sur un balcon,
      6 coffres) et `puits_b` « La Carrière » (ciel ouvert, 4 gradins, escalier des carriers pour les petits,
      arrivée sur un palier, 6 coffres). Passent `map_paths` 3 fois sur 3 ; le plus lent est une brute en 49 à 61 s.
- [ ] Nouvelle série fonderie : `fonderie_a` « L'Atelier de Coulée » (en L sur 2 niveaux, halle à 10 au-dessus de
      l'aile des forges, galerie des laitiers pour les petits, 7 coffres) et `fonderie_b` « Le Haut-Fourneau » (tour,
      rampe en tranchée autour du fourneau, cristal sur la plateforme du gueulard, escalier de chargement pour les
      petits, 6 coffres). Passent `map_paths` 3 fois sur 3 ; le plus lent est un orc en 60 s.
- [ ] Nouvelle série mage : `mage_a` « La Nef des Lecteurs » (nef longue, tribunes à 8, jubé franchi par les petits
      seulement, cristal dans l'abside, 6 coffres) passe `map_paths` 3 fois sur 3 (32 s au plus). `mage_b` « Le Jardin des
      Astres » (cour-jardin ouverte, portiques à 6, 4 portes, cristal sous un kiosque, 6 coffres) passe 2 fois sur 3. La 3ᵉ
      fois, une brute du spawner nord est restée 120 s à une case de son spawner : elle apparaissait (rayon 2) dans la
      porte basse du raccourci. **Corrigé** (Atelier 7fe5d1d : perron déplacé de 5 cases vers le sud) : 3 fois sur 3, brute en 27 s.
- [ ] Nouvelle série alchimie : `alchimie_a` « Les Ponts du Ravin » (deux rives à 8, ponts à parapets, conduit des
      vapeurs pour les petits, corniche des tireurs, 7 coffres) et `alchimie_b` « L'Anneau de Distillation » (anneau
      autour d'une fosse, cristal sur l'anneau, passerelle pour les petits, 6 coffres). Passent `map_paths` 3 fois sur 3 ;
      le plus lent est une brute en 42 s. **Les 8 maps refaites sont livrées.** À regarder en jeu : qu'elles se
      distinguent, l'arrivée intégrée à la map, et les coffres de mana dispersés.
- [ ] Retouche des 8 maps (retour : « c'est bien mieux », mais les murets de 2 de haut sont trop lourds) : les murets
      deviennent des barrières `<série>_garde_corps` (clôture vanilla de 1,5, dans le tag `wooden_fences`), qu'on ne saute
      pas ; les joues d'escalier deviennent un socle surmonté d'une barrière ; les joues des perrons de `mage_b` sont
      supprimées. Passent `map_paths` 3 fois sur 3 (seul échec : `atelier_capacities`, kobold, flaky connu). À regarder
      en jeu : que les barrières se voient bien et que personne ne saute dessus.

### Retours du 2026-12-01 (soir)

- [ ] **Mannequin de la taverne** : plus de bruit de zombie (ni au repos, ni aux pas). Il fait un coup sec de support d'armure
      quand il encaisse, et un bruit de casse à sa mort (il ne meurt pas).
- [ ] **`ruins_sanctuary` supprimée** (map de test, absente de tout test). Elle reste dans l'historique git.
- [ ] **Projectiles des tours** : nouveau test `tower_projectiles`. Chacune des 7 tours dont la fiche nomme un projectile
      (harpon, boule de bowling, obus du mortier, carreaux, rocher, fiole) lance bien son projectile de l'Atelier, et jamais la
      flèche provisoire. Le test passe sur `feature/atelier`. **Si le mortier tire encore des flèches en jeu, c'est que le build
      testé est antérieur à ces fiches** : dis-moi quelle branche ou quel jar tu lances.
- [ ] Demandé à l'Atelier (retours sur les maps) : socle du cristal supprimé ; décors et coffres sortis des murs ; décor au sol ;
      refonte de `mage_b` et d'`alchimie_b` ; liaisons des barrières ; taverne dans une autre forme avec un étage utile ; essai de
      méthode en 4 maps (décor d'abord, puis portes et chemins).
- [ ] Demandé à la session Modèles : le modèle du coffre de mana (`a-faire/dungeon_defenders-coffre_mana.md`), relancé.
- [ ] **Coffre de mana animé** (`dd_coffre_mana`, modèle de la session Modèles déployé par l'Atelier) : au clic, le coffre joue
      `open` (une seconde, il rétrécit jusqu'à disparaître), puis devient traversable ; au début de la Construction suivante, il joue
      `reappear`. Sans le modèle déployé, l'ancien cube provisoire revient. À regarder en jeu : que le coffre se voie bien, et que
      la gerbe de mana (`mana_burst`) sorte du coffre.
- [ ] **Série A de l'Atelier (39ddb05) : fusionnée, mais `alchimie_b` « Les Caves de la Distillation » échoue** (aucun chemin
      entre les caves) et `puits_b` a des monstres bloqués dans des barrières (nœud FENCE) ; `mage_a` une fois. Renvoyé à l'Atelier.
- [ ] Série A après correctifs (Atelier c7f5646) : `puits_b` et `mage_a` n'ont plus de barrières le long des voies et passent
      `map_paths`. Reste `alchimie_b` : les monstres larges (orc, brute, skeleton_warrior, dark_elf) prennent une impasse à l'est
      de la cave haute, en (14,12,9), au lieu de l'escalier du sud ; renvoyé à l'Atelier avec le chemin de chaque monstre. Le test
      `map_paths` journalise maintenant le « Chemin initial » de chaque monstre au tick 2. La taverne en L (`tavern_l.nbt`) est arrivée,
      pas encore branchée : voir sa section quand l'Atelier la livre.
- [ ] `alchimie_b` « Les Caves de la Distillation » : plafond des grands escaliers relevé à 18 et 16 (Atelier d14fd28). Les gros monstres
      descendent : 4 passes complètes sur 4. Dans une passe, `mage_a` a eu un skeleton_warrior bloqué (nœud BLOCKED près d'un décor
      de sol à collision) : soupçon sur les décors plats posés sur les voies, renvoyé à l'Atelier. Une passe complète dure maintenant
      une dizaine de minutes quand la machine est chargée : lancer sans `timeout 590`.
- [ ] **Décor de sol rendu sans collision** (session Modèles : 20 blocs plats ≤ 6 px avec `collision: false`) puis semé de nouveau sur les
      voies des 8 maps (Atelier 17552d0) : 3 passes complètes sur 3. À regarder en jeu : os, braises, moules, tapis et cercles au sol.
- [ ] **Essai de méthode, 4 maps** : `essai_decor_remparts` « La Cour du Rempart », `essai_decor_jardins` « Le Jardin Enfoui »,
      `essai_decor_sommet` « Le Nid de la Wyverne », `essai_decor_fleches` « Le Beffroi des Vents ». L'Atelier a d'abord fait le décor seul
      (phase 1), puis posé portes, spawners et chemins sur les mêmes murs (phase 2). Seule la phase 2 est dans le jeu. Elles passent
      `map_paths` 3 fois sur 3 (seul échec : `atelier_capacities`, flaky connu). Les 3 premières sont à ciel ouvert, et les wyvernes n'y ont
      pas été éprouvées. À comparer en jeu avec les 8 maps : est-ce mieux de décorer d'abord, puis de poser les chemins ?
- [ ] **Nouvelle taverne en L** (`tavern_l.nbt`, Atelier a718154) : halle en L avec une tour de 2 étages, forge au rez-de-chaussée de la tour, mannequin
      à l'étage, cristal et arrivée dans la halle. Elle remplace la taverne cubique (`tavern.nbt` reste dans les fichiers, et son emprise est toujours
      nettoyée pour qu'un monde déjà sauvegardé n'en garde pas les restes). Nouveau test `tavern_structure`. À regarder en jeu : la forme, l'étage
      (qui n'est pas ouvert sur la halle, le README de la map l'indique), l'arrivée, le mannequin sans bruit de zombie.

## Eau de map : vrai liquide (2026-12-02)

L'eau n'est plus un bloc de décor : `ModFluids` ajoute un fluide (`dungeon_defenders:map_water`), et `MapWater` remplace
les blocs `puits_eau` et `jardins_eau` par ce fluide à la pose d'une map (les `.nbt` de l'Atelier ne sont pas touchés).
Textures et teinte : celles de l'eau vanilla, en attendant celles de l'Atelier. Seule l'eau est concernée pour
l'instant (pas le métal fondu, la lave, l'huile ni les potions).

- [ ] Dans les maps du puits et des jardins, les bassins sont de l'**eau animée** (surface qui bouge, teinte bleue).
- [ ] On **nage** dedans, on peut y **se noyer** sous la surface, et le feu s'éteint.
- [ ] L'eau **coule et se répand** hors d'un bassin ouvert, mais **ne remplit pas la map** : elle s'arrête après quelques
      blocs et ne recrée pas de nouvelles sources.
- [ ] Les monstres **ne se coincent pas** à côté de l'eau et arrivent toujours au cristal (les chemins sont testés par
      `map_paths`, mais pas leur comportement en eau profonde).
- [ ] Le placement d'une map ne laisse **aucune eau** de la partie précédente (le nettoyage retire les fluides).
- [ ] Les blocs voisins de l'eau gardent toutes leurs faces visibles.

## HUD du joueur en style « table de guerre » (2026-12-02)

Le HUD utilise les textures v6 (`textures/gui/hud/`, plan : `art/ui/hud/decoupe.md`, code : `client/gui/HudStyle`). Les positions
suivent ce plan, y compris ses deux propositions : le nombre est **dans** le losange, et la plaque du joueur est en **haut à gauche**.
Je n'ai pas vu le rendu en jeu : tout est à vérifier à l'œil (échelle de l'interface 2, 3 et 4, petit et grand écran).

- [ ] Losanges de vie (rouge) et de mana (cristal bleu) en bas à gauche, cadre de laiton, **valeur au centre** (« 80 » puis « /100 »), remplissage
      coupé depuis le bas ; plus de texte « Vie : »/« Mana : » qui déborde ni qui se chevauche.
- [ ] Quatre emplacements de compétences en laiton à leur droite, **touche** (A, 1, 2, R) sur une petite plaque à l'angle ; gris sans mana, cerclé en
      canalisation, voile et secondes pendant la recharge.
- [ ] Barre d'expérience dans un cadre de laiton collé au bas de l'écran, « Expérience : x/y » à sa droite, « +x XP » vert clair qui monte.
- [ ] En haut à gauche : plaque avec « Nom (Héros) - niv X » et « Score : x » en or ; en haut à droite : plaque avec « 3/10 » sur une touche,
      « Vague », et la phase dessous (Combat orange, Construction vert, Taverne crème ; à la Taverne seule la phase s'affiche).
- [ ] En haut au centre : barre des ennemis (cadre de laiton, pointes aux extrémités, remplissage orange), qui se rétrécit sur un petit écran.
- [ ] « Combat dans 3… » sur un petit ruban brun ; « Niveau X ! » sur un ruban vert, en or, avec fondu du ruban et du texte.
- [ ] Les gains de score s'affichent en or en bas à droite et s'effacent.
- [ ] Rien ne se chevauche, de la plus petite fenêtre à la plus grande.

## Enregistrer une map décorée et effacement des grandes maps (2026-12-03)

- [ ] Lancer une map, ajouter des blocs et un tableau (dont un à moins de 10 blocs hors de la map), `/dd_save_map`,
      quitter, relancer : tout revient au même endroit, arrivée au même point, coffres fermés.
- [ ] « Supprimer cette map » sur une map livrée puis enregistrée : la version d'origine revient à la réouverture.
- [ ] Lancer une grande map (`trone_a`) puis une petite : aucun reste de la grande autour.

## Textures des eaux de map (2026-12-03)

Deux eaux, aux textures peintes par Modèles comme les anciens décors : `map_water` (ruisseau, ex `jardins_eau`) et
`well_water` (puits, ex `puits_eau`, translucide). Les textures des potions, de l'eau savonneuse et du métal fondu sont
livrées (`textures/block/liquide/`) mais n'ont pas encore de fluide.

- [ ] Eau du puits et du ruisseau : même aspect que les anciens décors, immobile et en écoulement ; le puits se voit
      à travers.
- [ ] Vue sous l'eau et contre une vitre.

## Métal fondu et potions (2026-12-03)

Trois liquides de décor pour les lieux : `molten_metal`, `green_potion`, `purple_potion`. Ni dégâts ni noyade.

- [ ] On entre dans un bassin d'un bloc et on en ressort d'un saut (d'après le code, on s'y déplace comme dans l'air) ;
      le métal éclaire ; aspect des trois textures.

## Lieux à visiter (onglet « Lieux », 2026-12-03)

Livrés par l'Atelier : mage, jardins, remparts, flèches, sommet, cour, armurerie, trône, communs, puits, fonderie, alchimie (les douze). Vérifiés par `places_content`
(un marqueur d'arrivée, ni spawner ni cristal, pas d'objet au sol, eau enfermée). Rien n'a été vu en jeu.

- [ ] Chaque lieu : arrivée au bon endroit, tout se parcourt, aucune chute sans retour en survie (d'abord les flèches
      et le sommet, bordés de barrières invisibles).
- [ ] L'eau reste dans ses bassins ; retour à la taverne par le menu pause.

## Maps à décorer (onglet « À décorer », 2026-12-03)

`chemin_01` à `chemin_12`, de 59 × 43 à 131 × 107, 5 à 7 vagues, raccourcis bas sur 07, 09 et 12. Chemins vérifiés par
`map_paths_chemin_NN` ; difficulté et rendu jamais vus en jeu.

- [ ] Les plus grandes (12 surtout) : temps de chargement, monstres des entrées lointaines qui marchent jusqu'au cristal.
- [ ] Difficulté de 01 à 12, selon la distance des entrées au cristal.
- [ ] Décorer puis `/dd_save_map`.

## Grands lieux, correctifs d'affichage et liquides v2 (2026-12-03)

- [x] Cinq grands lieux d'essai (jusqu'à 320 × 192 × 256) : testés par Corentin (« le test est pas mal »), puis supprimés.
- [ ] Faces superposées : plus de scintillement sur les cuves, tonneaux, vasques (sauf `dd_coffre_mana`, en attente).
- [ ] Escalier du puits, garde-corps, portillons, barrière de taverne : toutes les faces visibles dans chaque sens.
- [ ] Liquides : ne font plus « GIF ».
- [ ] Gametests complets pas rejoués depuis les 691 blocs redéployés (arrêtés faute de mémoire).
- [ ] Sur une grande map, maintenir la touche du plan ne fige plus le jeu, et le cristal s'affiche toujours sur les maps de combat.

- [x] Douze grands lieux par lot (`lieu_vaste_*`) : des essais, supprimés à la demande de Corentin le 2026-12-04.

- [ ] Grandes balistes (remparts, sommet) : taille, collision sous les bras, entières dans `lieu_remparts` et `lieu_sommet`, pose et casse à la main.
- [ ] **Minimap** : en partie sur une map de l'Atelier, un carré 80 px en haut à gauche montre la map avec ton point vert et ceux des autres en bleu, bien placés (marche vers un bord et vérifie). Rien à la taverne ni sur une map faite en jeu. Le plan plein écran (touche maintenue) montre la même image en grand. Option `showMinimap` pour la cacher.
- [ ] **Sons de la coque de mue** : un son quand un monstre la frappe, un autre quand elle se brise (provisoires, sons vanilla).
- [ ] **Sons provisoires d'Ambreval** (sons vanilla réglés par l'Atelier, remplaçables par des `.ogg` du même nom) : monstres (repos, blessure, mort, attaque, éclosion), boss (entrée, crachat, invocation, transition, bond), tours de la Résinière (pose, tir, blessure, amélioration, destruction, repousse de la bouture). Les rôles qui ne sont pas des animations n'ont pas de son : seuls ceux de la section `sons` de la fiche jouent.
- [ ] **Outils de construction** (`/dd_build`, voir doc/08) : baguette du bâtisseur (clic gauche/droit = deux coins, aucune casse), `remplir` avec un mélange `70%grass_block,30%dirt`, `annuler`/`refaire`, `copier`/`coller 90`, `symetrie x`, `sphere_creuse 6 glass`, `verifier` (chemin en particules ; bloque un passage puis relance : l'apparition doit être signalée bloquée). Refusés hors de l'éditeur.

- [ ] **Outils de construction** (`/dd_build`, voir doc/08) : baguette du bâtisseur (clic gauche/droit = deux coins, aucune casse), `remplir` avec un mélange `70%grass_block,30%dirt`, `annuler`/`refaire`, `copier`/`coller 90`, `symetrie x`, `sphere_creuse 6 glass`, `verifier` (chemin en particules ; bloque un passage puis relance : l'apparition doit être signalée bloquée). Refusés hors de l'éditeur.

- [ ] **Minimap** : en partie sur une map de l'Atelier, un carré 80 px en haut à gauche montre la map avec ton point vert et ceux des autres en bleu, bien placés (marche vers un bord et vérifie). Rien à la taverne ni sur une map faite en jeu. Le plan plein écran (touche maintenue) montre la même image en grand. Option `showMinimap` pour la cacher.
- [ ] **Sons de la coque de mue** : un son quand un monstre la frappe, un autre quand elle se brise (provisoires, sons vanilla).
- [ ] **Sons provisoires d'Ambreval** (sons vanilla réglés par l'Atelier, remplaçables par des `.ogg` du même nom) : monstres (repos, blessure, mort, attaque, éclosion), boss (entrée, crachat, invocation, transition, bond), tours de la Résinière (pose, tir, blessure, amélioration, destruction, repousse de la bouture). Les rôles qui ne sont pas des animations n'ont pas de son : seuls ceux de la section `sons` de la fiche jouent.
- [ ] **Éditeur complet** (doc/08) : trousse à l'entrée ; contour de sélection ; Ctrl+Z / Ctrl+Y ; `murs`, `chemin 2 dirt_path`, `empiler 3`, `deplacer 5`, `habiller`, `lisser 2` ; pinceau à distance ; **Tester** depuis l'atelier (partie lancée en survie, M ramène à la construction, map intacte) ; `verifier` sans arrivée ni configuration.

- [ ] **Menus des outils** (doc/08) : B, clic droit en l'air avec la baguette, Maj + clic droit avec le pinceau ; choisir des blocs (recherche, proportions à la molette, clic droit pour retirer) ; chaque bouton des cinq onglets ; « Remplacer… » ; « Sélection → map ». Un clic droit **sur un bloc** avec la baguette ne doit que poser le coin, sans ouvrir le menu. Vérifier que les boutons ne se chevauchent pas, aussi en grande échelle d'interface.
- [ ] **Manuel du cartographe** : dans la trousse, onze pages, animations lisibles, texte qui tient dans le parchemin (FR et EN), flèches et molette.
- [ ] **Bibliothèque de morceaux** (onglet Morceaux) : enregistrer une sélection contenant un coffre à mana et un spawner, la poser ailleurs (les réglages suivent), tournée 90° et en miroir ; Ctrl+Z ; remplacer (confirmation) ; supprimer ; exporter. La liste survit à un redémarrage.

## Éditeur : limites, versions, tableau des vagues (2026-12-23)

- [ ] Onglet Map → « Limites » : la boîte verte (map posée) et la boîte orange (zone d'enregistrement, 64 blocs autour) apparaissent ; bâtir à 40 blocs de la map, enregistrer, recharger : la construction est gardée. Au-delà de 64 blocs elle ne l'est pas (voulu).
- [ ] Changer de base ou « Nouvelle map vide » avec une construction qui dépasse de la map : aucun reste ne se retrouve dans la map suivante, et rien d'autre n'est effacé hors de la zone.
- [ ] Onglet Map → « Versions » : après 5 minutes de construction, une version « automatique » apparaît ; « Garder maintenant » en ajoute une « à la demande » (et dit « rien n'a changé » si rien n'a bougé).
- [ ] Changer de base sans enregistrer, puis Versions : une copie « avant un effacement » contient le travail perdu ; « Restaurer » le remet. Sur une base de campagne : la restauration crée `mes_maps:map/<nom>_restauree`, la campagne est intacte. Restaurer puis restaurer « avant un effacement » annule la restauration.
- [ ] Lancer une partie depuis la taverne sans avoir enregistré la map en cours d'édition : une version « avant un effacement » existe.
- [ ] Tableau des vagues sur une map à plusieurs spawners : chaque case donne le bon nombre, les totaux « réglé » et « avec la difficulté » changent avec la difficulté choisie, une vague sans ennemi a un total rouge.
- [ ] Plan : la map se reconnaît (relief, eau, murs), les spawners sont à leur place et numérotés, les flèches grisent ceux qui sont inactifs à la vague choisie.
- [ ] Clic sur un spawner du tableau ou du plan, depuis loin de lui : l'écran de configuration s'ouvre avec ses vrais réglages ; Valider applique et revient au tableau mis à jour ; Échap revient au tableau sans rien changer. Même chose sur un serveur dédié.
- [ ] Nommer un spawner : le nom apparaît dans le tableau, l'infobulle du plan et au-dessus du bloc en phase Construction (doré), et reste après avoir enregistré et rechargé la map. Le texte d'aperçu ne chevauche pas les icônes des ennemis.
