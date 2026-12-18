# 5. État du projet & problèmes connus

État à la version `0.0.1`. Le build (`./gradlew build`) **passe** — c'est aussi ce que
vérifie la CI.

## Ce qui est implémenté

- **Monstres, objets et blocs de l'Atelier** (2026-11-25, branche `feature/atelier`) : lus au démarrage depuis les
  fiches déployées par l'Atelier, sans code par monstre, avec GeckoLib 5.5.2 en dépendance (à installer avec le mod sur
  le client et le serveur dédié). Testé en local avec des copies non commitées ; aucun monstre réel déployé, rendu jamais
  vu. Voir [ATELIER.md](ATELIER.md).

- ✅ Bloc `eternia_crystal` + son item, hitbox 1×3×1, très résistant.
- ✅ Block entity avec PV persistants (100 par défaut) **et synchronisés vers le client**.
- ✅ Destruction du bloc et message « Game Over » à 0 PV.
- ✅ IA : tout `Monster` (zombie, squelette...) qui rejoint le monde reçoit un goal d'attaque
  (`ModEvents.onMonsterSpawn`, généralisé au-delà des zombies) — les archers ne visent que le
  cristal à distance, les autres passent désormais par le **système de priorité IA unifié**
  (voir plus bas et "Système de priorité IA") : Block > Corps à corps > Cristal > Tourelle,
  pas seulement le cristal.
- ✅ Onglet créatif dédié.
- ✅ Renderer de barre de vie 3D au-dessus du cristal (API `submit` de 26.1). Animée entre
  deux paliers de PV (2026-08-24, `EterniaCrystalBlockEntityRenderer.HealthLerp`, 300 ms, même
  principe que `LerpingBossEvent` vanilla — temps réel, pas `partialTicks`, puisque
  `extractRenderState` reçoit un état neuf à chaque frame et ne peut rien retenir lui-même
  d'une frame à l'autre). **Jamais vu en jeu.**
- ✅ Modèle, blockstate, loot table, tags d'outil, traductions `en_us` et `fr_fr`.
- ✅ CI GitHub Actions.
- ✅ `neoforge.mods.toml` renseigné avec les vraies métadonnées (`mod_authors`,
  `mod_description` ajoutés à `replaceProperties` dans `build.gradle`).
- ✅ Bloc `spike_blockade` ("Spike Blockade", premier vrai **tower** du mod — remplace l'ancien
  `spike_trap`, un piège de sol au mécanisme différent, supprimé) : mur avec ses propres PV
  (30 par défaut), bloque le passage, pique tout `Monster` à son contact (2 PV/s,
  `AbstractBlockadeBlockEntity#serverTick`). Hitbox custom de 1,5 bloc de haut (`getShape`/
  `getCollisionShape`, comme un mur/une barrière vanilla) plutôt que le cube plein par défaut —
  un monstre ne peut pas sauter dessus (saut ~1,25 bloc) pour continuer son chemin par-dessus,
  voir "Corrections trouvées lors des tests en jeu du 2026-08-23". Premier
  membre concret de la catégorie de code "Blockade" (voir "Système de tours" plus bas).
  `dealsContactDamage=true` lui donne la priorité IA "corps à corps" (20 — voir "Système de
  priorité IA" plus bas) : un ennemi de mêlée s'y attaque avant le cristal, tant qu'il n'est
  pas détruit — pas les archers, qui peuvent tirer par-dessus/à côté. Coûte
  30 mana à la pose, placement refusé et item rendu si mana insuffisant. Modèle, blockstate,
  loot table, tag `mineable/pickaxe`, traductions `en_us`/`fr_fr`. Détail dans
  [02-gameplay.md](02-gameplay.md#le-spike-blockade--blockspikeblockadeblockjava). **Testé en
  jeu** (2026-08-23).
- ✅ Bloc `harpoon_turret` ("Harpoon Turret") : premier membre de la catégorie "Turret" —
  tour à distance qui scanne et tire toute seule à chaque tick (pas de `Goal` porté par un
  monstre, contrairement à Blockade), dans un **cône** de 45° orienté selon
  `HORIZONTAL_FACING` (angle fixe, la largeur à l'extrémité du cône augmente avec la portée par
  trigonométrie, pas le cône lui-même), portée 12 blocs, 6 dégâts/tir toutes les 1,5 s. Flèche
  visuelle (constructeur `Arrow` sans propriétaire) + dégâts directs, même principe que le
  squelette archer sur le cristal. 20 PV, coût 50 mana — mêmes valeurs de test pas encore
  équilibrées que Spike Blockade. A des PV comme une Blockade (décidé avec le joueur), priorité
  IA la plus basse (40, "Tourelle" — voir "Système de priorité IA" plus bas) : un monstre de
  mêlée ne s'y attaque qu'en dernier recours, si rien de plus prioritaire n'est à portée — la
  toute première fois qu'un turret est réellement ciblable. A motivé l'extraction de
  `block/entity/AbstractTowerBlockEntity.java` (PV/coût mana/persistance/sync, commun aux deux
  catégories désormais) — première vraie duplication entre catégories, généralisée seulement
  maintenant qu'un second exemple concret la prouve. Modèle directionnel (texture furnace
  vanilla, `minecraft:block/orientable`) — premier bloc du mod à avoir une vraie propriété de
  `BlockState` (`HORIZONTAL_FACING`), et premier vrai consommateur de la rotation choisie dans
  la roue (`ModNetworking.handlePlaceTower` l'appliquait déjà par anticipation). Même hitbox
  custom de 1,5 bloc de haut que Spike Blockade (anti-escalade des monstres). Détail dans
  [02-gameplay.md](02-gameplay.md#le-harpoon-turret--blockharpoonturretblockjava). **Testé en
  jeu** (2026-08-23) : trois bugs trouvés et corrigés (voir "Corrections apportées") — le
  cooldown de tir ne se déclenchait jamais (overflow sur `long`), la flèche se figeait dans le
  bloc de la tourelle elle-même, et la rotation à la pose était incorrecte (voir la roue
  ci-dessous).
- ✅ Barre de vie des tours (`block/entity/TowerHealthBarRenderer.java`, 2026-08-24) :
  générique sur `AbstractTowerBlockEntity`, couvre Spike Blockade et Harpoon Turret (et toute
  future catégorie) avec un seul renderer. Cachée à PV pleins et au-delà de 16 blocs de la
  caméra — décidé avec le joueur, pour rester lisible avec potentiellement des dizaines de
  tours posées (contrairement au cristal, toujours affiché, il n'y en a jamais qu'un). Même
  animation 300 ms que le cristal (`HealthLerp`, extraite en classe partagée avec
  `HealthBarRendering` à cette occasion). Détail dans
  [02-gameplay.md](02-gameplay.md#la-barre-de-vie-des-tours--blockentitytowerhealthbarrendererjava).
  **Jamais vu en jeu.**
- ✅ Reste du roster de tours de l'Écuyer (2026-08-29, noms repris du plan Excel du joueur) :
  design de chaque tour discuté et validé une par une avec le joueur avant d'être codé.
  - **Bouncer Blockade** (`BouncerBlockadeBlockEntity`) : deuxième membre de "Blockade", dégâts
    de contact **et** repousse (`AbstractBlockadeBlockEntity` gagne un `knockbackStrength`,
    0 pour Spike Blockade) sur les monstres déjà dans sa portée de contact — décidé avec le
    joueur, les deux effets ensemble, pas l'un à la place de l'autre. 25 PV, 25 mana, 1 PV
    toutes les 10 ticks — même cooldown que les dégâts, une seule fois par intervalle par
    monstre, jamais en continu (répond à la question du joueur "a-t-il une vitesse d'attaque ?" :
    oui, `contactDamageIntervalTicks`, partagée avec les dégâts). **Testé en jeu (2026-08-29),
    trois passes** : la repousse (0.8F) était quasi imperceptible, remontée à **1.6F** — puis le
    sens du vecteur s'est révélé inversé (les monstres étaient **attirés** vers le blockade au
    lieu d'être repoussés), corrigé en passant "position de la source moins position du monstre"
    plutôt que l'inverse — une fois le sens corrigé, 1.6F s'est avérée trop forte, **remise à
    0.8F** (sa valeur d'origine, désormais fiable une fois le sens réglé) (voir 02-gameplay.md
    pour le détail de l'erreur d'interprétation initiale).
  - **Slice N Dice Blockade** (`SliceNDiceBlockadeBlockEntity`) : troisième membre de
    "Blockade", **aucun nouveau code** — `AbstractBlockadeBlockEntity#serverTick` inflige déjà
    ses dégâts à tous les monstres dans `contactRange`, pas seulement au premier ; juste un
    deuxième jeu de valeurs (cadence rapide/dégâts faibles, rayon 1,5 bloc, 35 PV, 40 mana).
    **Testé en jeu (2026-08-29) et confirmé** ("nickel"), rien à corriger.
  - **Bowling Ball Turret** (`BowlingBallTurretBlockEntity`, `entity/BowlingBallEntity.java`) :
    deuxième membre de "Turret", tire une vraie `BowlingBallEntity` (`extends Arrow`) plutôt
    qu'une flèche cosmétique — décidé avec le joueur : "continue même après avoir touché un
    ennemi". Utilise la vraie perforation d'`AbstractArrow` (niveau appliqué via une fausse arme
    enchantée de Perforation, seul point d'entrée public puisque `setPierceLevel` est privé),
    sans gravité, auto-détruite après une distance max. Reste sur `EntityType.ARROW` (pas de
    nouveau type/renderer) : apparence d'une flèche vanilla en vol, limite assumée. 20 PV,
    55 mana, 5 dégâts/tir. **Testé en jeu (2026-08-29)** : la direction visait la hauteur des
    yeux de la cible, la boule partait vers le ciel façon tir à l'arbalète — corrigé en visant
    uniquement à l'horizontale (`BowlingBallTurretBlockEntity.fireAt`), elle roule maintenant
    droit devant elle à hauteur fixe.
  - **Mortar Turret** (`MortarTurretBlockEntity`) : troisième membre de "Turret", dégâts de zone
    façon explosion à l'impact (sans dégât de terrain, décidé avec le joueur) plutôt qu'une
    seule cible, appliqués à tous les monstres dans un rayon autour de la cible. Cadence la plus
    lente et coût le plus élevé du roster (compense les dégâts de zone). 20 PV, 70 mana,
    8 dégâts/cible touchée. **Testé en jeu (2026-08-29), deux passes** : réutilisait au départ
    la flèche cosmétique de la base (gravité, comme Harpoon Turret) — signalée comme partant
    vers le ciel sans jamais visiblement redescendre, peu satisfaisant pour un impact censé être
    instantané. Remplacée par une particule `ParticleTypes.EXPLOSION_EMITTER` (demande explicite
    du joueur, "ajoute un effet visuel d'explosion") — jugée ensuite trop imposante pour un tir
    qui se répète toutes les 3s, remplacée par plusieurs `ParticleTypes.EXPLOSION` légèrement
    éparpillées, plus modestes. Toujours purement visuel (`ServerLevel#sendParticles`), aucun
    risque de dégât de terrain. Le vrai projectile (trajectoire visible avant l'impact)
    reste pour plus tard, reporté explicitement par le joueur.
  - `AbstractTurretBlockEntity.fireAt`/`spawnArrow`/`muzzlePosition` passés de `private` à
    `protected` pour permettre ces deux redéfinitions (Bowling Ball, Mortar) — même principe que
    l'extraction d'`AbstractTowerBlockEntity` en son temps : généralisé seulement une fois un
    vrai deuxième besoin concret constaté, pas deviné à l'avance.
  - Cette branche est partie de `main`, en amont des deux corrections déjà décrites ci-dessus
    pour Harpoon Turret (cooldown/flèche figée) : en reconstruisant `AbstractTurretBlockEntity`
    pour ce roster, ces deux mêmes correctifs ont été réappliqués (même valeur `-attackIntervalTicks`,
    même décalage de 0,6 bloc, centralisé dans le nouveau `muzzlePosition`) — pas une régression
    ni une redécouverte indépendante, juste la fusion de deux branches qui avaient corrigé la
    même chose chacune de leur côté.
  - Détail complet de chaque tour dans
    [02-gameplay.md](02-gameplay.md#le-reste-du-roster-de-lécuyer). **Deux tours de test en jeu
    effectués (2026-08-29)** : Slice N Dice confirmée sans souci dès le premier ; Bouncer et
    Mortar ont chacune nécessité deux passes de correction (voir ci-dessus, le premier correctif
    de chacune n'était pas encore le bon) ; Bowling Ball corrigée en une passe. Les derniers
    correctifs (sens du knockback du Bouncer, taille de l'explosion du Mortar) n'ont pas encore
    été revérifiés en jeu.
- ✅ Système de priorité IA unifié (`block/entity/AiAttackTarget.java`,
  `entity/ai/AttackPriorityTargetGoal.java`, voir "Système de priorité IA" plus bas) :
  remplace les deux anciens goals séparés (`AttackBlockadeGoal`/`AttackEterniaCrystalGoal`,
  supprimés, comme le tag `dungeon_defenders:blockades` et `init/ModBlockTags.java`) par un
  seul goal qui choisit lui-même la meilleure cible parmi Block (10) / Corps à corps (20) /
  Cristal (30) / Tourelle (40), palier par palier. Décidé avec le joueur : indices espacés
  pour laisser de la place à une future provocation. Détail dans
  [02-gameplay.md](02-gameplay.md#le-goal-de-mêlée-unifié--entityaiattackprioritytargetgoaljava-blockentityaiattacktargetjava).
  **Testé en jeu** (2026-08-23) via les tests des tours ci-dessus : les monstres priorisent
  bien les tours avant le cristal.
- ✅ Barre de vie des monstres (`entity/MobHealthBarRenderer.java`, 2026-08-24, corrigée le
  2026-08-26) : même principe et mêmes conditions que la barre des tours (endommagé + à portée
  de 16 blocs). La vie n'existant pas nativement sur un `EntityRenderState` vanilla,
  `RegisterRenderStateModifiersEvent` (NeoForge) l'y ajoute via `ContextKey` — cette partie a
  toujours fonctionné. **Bug trouvé en testant en jeu le 2026-08-26** : la première version
  utilisait un `RenderLayer` (branché via `EntityRenderersEvent.AddLayers`), qui s'exécute dans
  le mauvais repère de pose (celui, local et déjà transformé, du modèle de l'entité) pour un
  billboard caméra-face — la barre était bien soumise au rendu, juste mal placée/orientée au
  point d'être invisible en pratique. Remplacé par un handler sur
  `RenderLivingEvent.Post` (bus de jeu), qui se déclenche dans le même repère caméra-relatif
  que le nametag vanilla — voir le détail dans
  [02-gameplay.md](02-gameplay.md#la-barre-de-vie-des-monstres--entitymobhealthbarrendererjava).
  **Le correctif reste à confirmer en jeu.**
- ✅ Roue de sélection des tours (`TowerWheelScreen`, touche `R` par défaut) + mode pose en une
  seule étape (`TowerPlacementState`/`TowerPlacementClientEvents` — position et rotation
  évoluent en parallèle, un seul clic droit pose la tour, simplifié depuis un flux à deux
  étapes/deux clics) avec hologramme vert/rouge et zone de portée (cercle ou **cône**). **Testé
  en jeu** (2026-08-23) : deux bugs de rotation trouvés et corrigés (voir "Corrections
  apportées" plus bas) — cône à l'opposé de la direction de tir, puis Est/Ouest inversés dans
  l'aperçu — et un conflit de touche par défaut (`T`, déjà pris par le chat vanilla) qui
  empêchait toute rotation, désormais `G`. **Unique façon de poser
  une tour**, toute catégorie confondue : le `BlockItem` classique ne pose plus rien
  (`TowerBlockItem#useOn` renvoie systématiquement `PASS`, retiré de l'onglet créatif).
  Pas de filtrage par héros (système inexistant). Le paquet de confirmation
  (`PlaceTowerPayload`) réutilise le hook NeoForge `EventHooks.onBlockPlace` pour déclencher la
  même vérification de mana et de **phase** (Construction uniquement) que
  `ModEvents.onTowerPlace` (renommé depuis `onBlockadePlace`, généralisé aux deux catégories).
  Détail dans
  [02-gameplay.md](02-gameplay.md#la-roue-de-sélection-des-tours-et-la-pose--clientguiscreentowerwheelscreenjava).
- ✅ Cristaux de mana (`entity/ManaCrystalEntity.java`, premier `Entity` custom du mod,
  `extends ExperienceOrb`) : chaque monstre tué (toute phase) lâche un cristal ramassable au
  sol (pas un item d'inventaire), qui donne 5 mana (`ManaCrystalType.SMALL`, un seul palier
  pour l'instant, au moins 6 prévus). Vraies orbes d'XP vanilla désactivées pour tout `Monster`
  (`ModEvents.onExperienceDrop`) pour éviter qu'elles fusionnent avec un cristal de même
  valeur. Rendu = renderer vanilla de l'orbe d'XP réutilisé tel quel (vert/jaune, pas de
  couleur "mana" dédiée). **Casser sa propre tour à la pioche rembourse 50% du coût de pose**
  (`ModEvents.onTowerBreak`, `BreakBlockEvent` — jamais déclenché par une destruction en
  combat). Détail dans
  [02-gameplay.md](02-gameplay.md#les-cristaux-de-mana--entitymanacrystalentityjava-initmanacrystaltypejava).
- ✅ Mana du joueur : data attachment `mana` (persistant, synchronisé), maximum par défaut de
  100, affiché en HUD via `ManaOverlay` — losange en bas à gauche de l'écran, le plus à droite
  du groupe vie/mana (`DiamondGauge`, couleurs plates), très provisoire. Testable en jeu avec
  l'item `mana_test_wand` (clic droit = -10 mana) ou `mana_fill_wand` (clic droit = remplit au
  maximum). **Testé en jeu et confirmé** (2026-08-23) : positionnement (échange avec la vie
  compris), les deux baguettes de test, et la persistance à la reconnexion.
- ✅ Vie du joueur : maximum vanilla porté de 20 à 100 (`ModEvents.onPlayerJoin`), affichée en
  HUD via `HealthOverlay` — losange juste à gauche de celui du mana (vie à gauche, comme le jeu
  de référence). **Testé en jeu et confirmé** (2026-08-23) : positionnement (échange avec le
  mana compris), dégâts qui vident le losange, persistance de la vie perdue à la reconnexion,
  et spawn à `100/100` (pas `20/20`) pour un tout premier join.
- ✅ Expérience custom du joueur : data attachment `experience` (persistant, synchronisé),
  démarre à `0/100` (contrairement au mana/à la vie qui démarrent pleins), affichée en HUD
  via `ExperienceOverlay` — barre horizontale tout en bas, sous les losanges vie/mana. Sans
  rapport avec l'XP vanilla. Le groupe des trois est décrit dans
  [02-gameplay.md](02-gameplay.md#le-groupe-bas-gauche--mana-vie-expérience). **Positionnement
  testé en jeu** (2026-08-23).
- ✅ Expérience, score et niveau reliés entre eux (`ModEvents.awardExperienceAndScore`/
  `grantExperience`, 2026-08-27) : chaque monstre tué (toute phase, même logique que le drop de
  cristal de mana) donne du score à la carte (`ModAttachments.SCORE`) et de l'expérience à
  **tous les joueurs présents** (partagée, décidé avec le joueur — ce sont surtout les tours
  qui tuent, pas un joueur en particulier, aucune attribution de kill n'existe). Valeur par
  monstre = le champ `xp_value` de son JSON d'ennemi (zombie 10, squelette 15, valeurs de test ; data-driven depuis le 2026-09-29). L'expérience
  fait monter `ModAttachments.LEVEL` selon la courbe d'`init/ExperienceCurve` (2026-11-30 : `80·n^(2.5+0.037n)` puis `80·n^3.2`, plafond niveau 80 ;
  **les gains d'XP des monstres ne sont pas encore multipliés**, monter est donc très lent pour l'instant), avec, au passage de niveau, un message système, une bannière à l'écran, un son et des
  particules (2026-11-16, `ProgressionFeedbackOverlay`, jamais vus en jeu) ; chaque gain d'XP
  affiche aussi un « +X XP » près de la barre. `SCORE` est remis à 0 par
  `PhaseTransitions.resetGameState` à chaque nouvelle partie ; `EXPERIENCE`/`LEVEL` persistent
  au-delà d'une carte, sans changement. Pas de bonus de statistique lié au niveau pour
  l'instant (voir "Ce qui reste"). Détail dans
  [02-gameplay.md](02-gameplay.md#expérience-score-et-niveau--modeventsawardexperienceandscoregrantexperience).
  **Jamais testé en jeu.**
- ✅ Gain de score flottant, avec sa source (`client/gui/ScoreGainOverlay.java`,
  `network/ScoreGainPayload.java`, `init/ScoreSource.java`, 2026-08-27) : un "+X \<source\>"
  (ex. "+10 Ennemi tué") apparaît en bas à droite de l'écran à chaque gain de score, monte et
  s'estompe sur 1,5 seconde. Décidé avec le joueur : une première version détectait le gain par
  diff sur `ModAttachments.SCORE` (le total), mais ne pouvait pas connaître la source du gain —
  remplacée par un vrai paquet clientbound (`ScoreGainPayload`, premier de cette branche) envoyé
  par `ModEvents.grantScore` à chaque gain, en plus de la sync d'attachment habituelle. Un seul
  membre pour l'instant sur `ScoreSource` (`MONSTER_KILLED`) — les futures sources de score
  (fin de vague, fin de map, multiplicateurs) devront passer par `grantScore` et ajouter leur
  propre membre. L'œuf d'invocation de l'ennemi tué s'affiche à gauche du texte (même œuf que
  l'aperçu de composition du Spawner, transporté par un `enemyOrdinal` de plus sur
  `ScoreGainPayload`, `NO_ENEMY`/`-1` pour toute future source sans ennemi précis) — reste
  pleinement opaque tant que le popup est affiché, ne suit pas le fondu du texte (limite
  assumée, `GuiGraphicsExtractor#item` n'a pas de paramètre d'alpha exploité ici). Détail dans
  [02-gameplay.md](02-gameplay.md#le-gain-de-score-flottant--clientguiscoregainoverlayjava-networkscoregainpayloadjava).
  **Jamais testé en jeu.**
- ✅ Config CLIENT pour les options d'affichage HUD facultatives
  (`client/ClientDisplayConfig.java`, 2026-08-27) : mécanisme générique préparé sur demande du
  joueur, pour pouvoir ajouter au fil de l'eau des interrupteurs "afficher/masquer X" sans
  reconstruire la plomberie à chaque fois — voir la recette dans
  [04-guide-ajout-contenu.md](04-guide-ajout-contenu.md#ajouter-une-option-daffichage-hud-facultative-masquerafficher-un-élément).
  Type `CLIENT` (fichier local `config/dungeon_defenders-client.toml`, jamais lu côté serveur ni
  synchronisé entre joueurs) — distinct de `Config.java` (`COMMON`, valeurs de gameplay comme
  les PV du Cristal d'Eternia). Une seule option concrète pour l'instant, `showScoreGainPopup`,
  branchée dans `ScoreGainOverlay` : décochée, le popup de gain de score ne se dessine plus (la
  purge des popups expirés continue quand même de tourner en arrière-plan, pour ne pas laisser
  la liste grossir indéfiniment). **Jamais testé en jeu** — écran de config généré par NeoForge
  jamais ouvert.
- ✅ Vague en cours : data attachment `current_wave` sur la `Level` (persistant, synchronisé,
  démarre à 1), affichée en haut à droite (`Vague X/5`) via `WaveOverlay` — texte seul, pas de
  jauge. Aucun déroulement de vagues n'existe encore. **Positionnement testé en jeu**
  (2026-08-23).
- ✅ Progression de la vague : `wave_enemies_killed`/`wave_enemies_total` (mêmes garanties que
  `current_wave`), affichée en grande barre centrée tout en haut de l'écran via
  `WaveEnemiesOverlay` (jauge orange, texte `Ennemis : X/Y` superposé au centre) — la zone la
  plus visible du HUD, comme dans le jeu de référence. **Positionnement testé en jeu**
  (2026-08-23).
- ✅ Phase de la partie : data attachment `game_phase` sur la `Level` (ordinal de l'enum
  `GamePhase` : `BUILD`/`COMBAT`), démarre en `BUILD`, affichée juste sous la rangée
  vague/ennemis via `PhaseOverlay` (`Phase : Construction`). **Positionnement testé en jeu**
  (2026-08-23).
- ✅ Score de la carte : data attachment `score` sur la `Level` (persistant, synchronisé,
  démarre à 0), affiché tout en bas centre de l'écran via `ScoreOverlay` (`Score : X`, texte
  seul). Correspond à l'expérience gagnée sur la carte en cours, remis à 0 à chaque nouvelle
  partie — voir le point ci-dessous. **Positionnement testé en jeu** (2026-08-23).
- ✅ Nom et niveau du personnage : `character_name` (`String`, distinct du pseudo Minecraft
  mais initialisé avec, faute de mieux) et `level` (`Integer`, démarre à 1) — deux data
  attachments sur le joueur, persistants, synchronisés. Affichés juste au-dessus du score via
  `CharacterOverlay` (`Nom - niv X`). Le nom reste éditable nulle part encore ; le niveau monte
  désormais avec l'expérience — voir le point ci-dessous. **Positionnement testé en jeu**
  (2026-08-23).
- ✅ 4 emplacements de compétences (soin sur soi, sort 1, sort 2, réparation de tour) en bas à
  gauche via `AbilitySlotsOverlay`, juste à droite des losanges vie/mana, dans cet ordre —
  fond en rond (`CircleSlot`), purement visuel : pas de clic, pas de cooldown, pas d'icône.
  Voir "Ce qui reste" ci-dessous. **Positionnement testé en jeu** (2026-08-23).
- ✅ HUD vanilla masqué (cœurs, faim, expérience, hotbar) au profit d'une interface custom —
  voir [02-gameplay.md](02-gameplay.md#le-hud-vanilla-masqué). Décidé avec le joueur
  (2026-08-24) : pas de mécanique de faim dans ce mod (`ModEvents.onPlayerTick` la maintient au
  maximum à chaque tick serveur, quelle que soit l'activité du joueur) ; plus de hotbar non
  plus, à terme un seul item par main plutôt que 9 emplacements — les touches 1-9 et la molette
  ne changent donc plus le slot sélectionné (`DungeonDefendersModClient`, `ClientTickEvent.Pre`
  vide les touches avant que Minecraft ne les lise, `InputEvent.MouseScrollingEvent` annulé).
  **Jamais vu en jeu.**
- ✅ Bloc `spawner` : premier vrai morceau de gameplay (pas juste du HUD). Fait apparaître des
  zombies et des squelettes pendant la phase de combat via l'algorithme de spawn pondéré du
  plan Excel du joueur (voir
  [02-gameplay.md](02-gameplay.md#le-spawner--blockspawnerblockjava)). Le nombre de base de
  chaque type sert aussi de plafond pour la vague (une fois atteint, ce type est sauté), et
  est mis à l'échelle par `DifficultyScaling` (difficulté × vague). Configurable par spawner
  (intervalle, rayon de spawn, plage de vagues, nombre de base par type). Shift + clic droit =
  harnais de test qui bascule `BUILD`/`COMBAT`. Incrémente aussi
  `ModAttachments.WAVE_ENEMIES_KILLED` via un nouveau handler `LivingDeathEvent`. **Testé en
  jeu** (2026-08-23) : deux bugs trouvés et corrigés (voir "Corrections apportées") — un
  `StackOverflowError` au chargement/pose d'un spawner (récursion via
  `recomputeWaveEnemiesTotal` appelée depuis `setLevel`), et `WAVE_ENEMIES_TOTAL` qui restait
  bloqué à sa valeur par défaut (`10`) tant qu'aucune vague n'avait encore été nettoyée — se
  recalcule maintenant dès qu'un spawner apparaît/disparaît/est reconfiguré, pas seulement aux
  transitions de phase. Décidé avec le joueur (2026-08-25) : n'est plus jamais un obstacle
  physique — `getCollisionShape` toujours vide (traversable par tout le monde, toute phase),
  `getRenderShape` toujours `INVISIBLE`, `getShape` (ciblage/clic droit) plein uniquement pour
  un joueur créatif. A nécessité de corriger `findSafeSpawnPos` : le repli par défaut spawnait
  au-dessus du bloc du spawner (`pos.above()`), en comptant sur sa solidité comme sol — plus
  valable une fois le spawner intangible, corrigé pour spawn à `pos` directement (le vrai sol
  de la map, sous le marqueur). Détail dans
  [02-gameplay.md](02-gameplay.md#jamais-un-obstacle-physique--getshapegetcollisionshapegetrendershape).
  **Jamais testé en jeu** dans ce nouvel état d'intangibilité.
- ✅ Squelette ajouté comme deuxième ennemi (réutilise `EntityType.SKELETON` vanilla, comme le
  zombie) : cible le cristal comme n'importe quel `Monster`, et sort du spawner.
- ✅ Comportement d'archer pour le squelette (`entity/ai/RangedAttackEterniaCrystalGoal.java`,
  branché dans `ModEvents.onMonsterSpawn` pour tout `AbstractSkeleton`) : s'arrête à distance
  de tir (10 blocs) plutôt que de venir au corps à corps, tend l'arc (pose vanilla), puis tire
  une vraie flèche visuelle sur le cristal — les dégâts (3 PV, contre 5 au corps à corps) sont
  appliqués directement au cristal, même logique "harnais" que `AttackEterniaCrystalGoal`.
  Pensé pour être réutilisable tel quel par un futur ennemi à distance. Détail dans
  [02-gameplay.md](02-gameplay.md#le-goal-à-distance--entityairangedattacketerniacrystalgoaljava).
  **Testé en jeu** (2026-08-23).
- ✅ Difficulté de la partie : data attachment `difficulty` sur la `Level` (ordinal de l'enum
  `GameDifficulty` : `EASY`/`NORMAL`/`HARD`), démarre à `NORMAL` — censée être choisie au
  lancement de la map, mais aucun écran pour le faire n'existe encore.
- ✅ Écran de configuration du spawner (premier GUI custom du mod) : clic droit sans shift sur
  un `SpawnerBlock` ouvre `SpawnerConfigScreen`, sans slot ni item. Intervalle, rayon, vague
  de début/fin, et une **liste dynamique** de composition (ajouter/retirer un ennemi, cycler
  son type parmi les ennemis data-driven — l'ex-enum `SpawnableEnemy` jusqu'au 2026-09-29 —, régler son nombre de base) — plus la liste figée
  zombie/squelette de la première version. Réseau custom C2S (`SpawnerConfigPayload`, avec une
  liste de longueur variable via `ByteBufCodecs.collection` + `ModNetworking`), revérifié côté
  serveur (portée, existence du bloc, validité de chaque ennemi reçu — identifiant connu ou déjà présent dans ce spawner) avant
  application — appliquée **immédiatement** (pas d'attente de la prochaine vague). **Réservé
  au mode créatif** (`player.isCreative()`) : une vraie partie est censée charger des
  spawners déjà configurés, pas les reconfigurer en jouant. Détail complet dans
  [02-gameplay.md](02-gameplay.md#lécran-de-configuration--menu-network-clientguiscreenspawnerconfigscreenjava).
  **Testé en jeu** (2026-08-23) : un bug trouvé et corrigé (voir "Corrections apportées") — le
  titre et les 4 libellés (Intervalle, Rayon, Vague début/fin) étaient invisibles (couleur
  sans canal alpha), l'écran semblait n'avoir aucune indication sur les champs.
- ✅ Aperçu de composition du spawner en phase Construction (`SpawnerBlockEntityRenderer`) :
  total d'ennemis à venir + détail par type affiché au-dessus du bloc, **visible à travers les
  murs** (`Font.DisplayMode.SEE_THROUGH`), comme dans le jeu de référence. Caché en phase
  Combat ; l'œuf d'invocation vanilla de chaque ennemi s'affiche à côté du texte de sa ligne
  (`ItemStackRenderState`, jamais vu en jeu — voir "Pistes prioritaires" plus bas). Détail dans
  [02-gameplay.md](02-gameplay.md#laperçu-de-composition-en-phase-construction--spawnerblockentityrendererjava).
  **Testé en jeu** (2026-08-23).
- ✅ Une vague se déroule maintenant de bout en bout : le Combat se **déclenche** via un vote
  "prêt" (clic droit sur le Cristal d'Eternia en Construction, data attachment **joueur**
  `ready`, remis à zéro pour tout le monde une fois le combat lancé) plutôt que seulement le
  harnais de test ; `wave_enemies_total` est calculé pour de vrai (registre des spawners
  actifs, `ModAttachments.ACTIVE_SPAWNERS`, sommé à l'entrée en Construction) ; dès que
  `wave_enemies_killed` l'atteint, retour automatique en Construction
  (`ModEvents.onMonsterDeath` → `PhaseTransitions.enterBuild`) **et** `current_wave` avance de
  1 (plafonné à `MAX_WAVE`). Détail dans
  [02-gameplay.md](02-gameplay.md#le-déroulement-dune-vague--initphasetransitionsjava-modeventsonmonsterdeath).
  **Testé en jeu** (2026-08-23) : vote "prêt", dégâts au cristal en combat (mêlée et
  squelette archer), et fin de vague/retour en Construction fonctionnent. Un bug trouvé et
  corrigé au passage : `WAVE_ENEMIES_KILLED` ne se remettait pas à 0 en repassant en
  Construction (voir "Corrections apportées"). Le harnais de test qui infligeait 10 dégâts au
  clic droit en Combat a été retiré (2026-08-24, décidé avec le joueur) : maintenant que les
  monstres endommagent le cristal pour de vrai, il n'a plus lieu d'être — le clic droit ne
  fait plus rien en Combat, `useWithoutItem` ne gère plus que le vote "prêt" en Construction.
- ✅ Un ennemi ne peut plus spawn à l'intérieur d'un bloc plein (`SpawnerBlockEntity
  #findSafeSpawnPos`) : jusqu'à 8 positions aléatoires essayées dans le rayon de spawn,
  vérifiées traversables (pieds + tête), repli sur `pos.above()` sinon. Pas de vérification
  de sol en dessous — un ennemi qui spawn au-dessus d'un trou tombe simplement, ce n'est pas
  traité comme un problème.
- ✅ L'Overworld est un monde vide (`data/minecraft/dimension/overworld.json`, préréglage
  vanilla "The Void") et le point de spawn est fixé à `(0, 65, 0)` avec une plateforme
  provisoire (`TavernSpawn.java`), **reposée à chaque chargement du monde** plutôt qu'une
  seule fois — pour que le contenu de la taverne reste toujours à jour avec le mod installé,
  même après une mise à jour de sa structure (voir "Système de maps/structures" plus bas pour
  le détail du raisonnement) — premier pas vers le futur système de maps/structures : la
  taverne (hub) et chaque map seront des structures posées à coordonnées fixes, donc rien dans
  le jeu ne doit dépendre du terrain généré naturellement. Détail dans
  [02-gameplay.md](02-gameplay.md#le-monde-et-le-point-de-spawn). **Testé en jeu** (2026-08-23) :
  le monde se crée bien vide, la plateforme de la taverne apparaît et se repose correctement.
- ✅ **Chargement de la vraie structure de la taverne** (`TavernSpawn#placeTavern`, 2026-08-31) :
  la plateforme en dur est remplacée par le chargement de `dungeon_defenders:tavern`
  (`data/dungeon_defenders/structure/tavern.nbt`) via le `StructureTemplateManager` vanilla —
  **premier vrai chargement de structure du mod**, le même mécanisme servira pour les maps.
  Nettoyage de zone calculé depuis `template.getSize()` (plus une marge de 4) avant de poser,
  pour qu'une version précédente plus grande ne laisse pas de restes. **Repli sur l'ancienne
  plateforme si le fichier est absent** — un monde vide sans sol serait injouable, et le fichier
  n'est pas encore livré. Le point d'arrivée vient d'un marqueur `player_spawn` posé dans la
  structure, **non consommé** contrairement à celui d'une map (on revient à la taverne en
  permanence) ; `MapInstance.returnToTavern` et le point de respawn du monde l'utilisent tous
  les deux. `clearZone` remet à zéro **les blocs puis les entités** (joueurs exceptés), dans cet
  ordre précis : écrire les blocs force le chargement des chunks, sans quoi la recherche
  d'entités pendant `LevelEvent.Load` ne trouverait rien et la structure en poserait un
  exemplaire de plus à chaque démarrage. Les entités de la structure sont donc bien posées.
  Décidé avec le joueur (2026-08-31) : la suppression d'entités est de toute façon nécessaire
  pour le futur **mannequin d'entraînement** (PV infinis, immobile, cible des tours), qui ne
  doit pas s'accumuler. **Corrigé (2026-09-06, incident en jeu)** : le repli nettoyait lui aussi
  la zone avant de poser sa plateforme, effaçant une taverne en cours de construction à la main
  (pas encore sauvegardée en structure) au redémarrage suivant. Le repli ne nettoie plus jamais
  rien désormais ; seul le chargement d'une vraie structure le justifie encore. Détail dans
  [02-gameplay.md](02-gameplay.md#le-chargement-de-la-structure--tavernspawnplacetavern), recette
  de livraison dans [04-guide-ajout-contenu.md](04-guide-ajout-contenu.md).
- ✅ Cristal de la taverne (`TavernCrystalBlock`, distinct d'`EterniaCrystalBlock` — pas de PV,
  pas de combat) : clic droit ouvre `MapSelectionScreen`, un carrousel de maps
  (`init/GameMap.java`, extensible, chaque entrée peut être masquée du carrousel tant qu'elle
  est en cours de conception) avec image d'aperçu + nom, et un choix de difficulté
  (Facile/Normal/Difficile). Le bouton "Jouer" applique réellement la difficulté choisie
  (`ModAttachments.DIFFICULTY`, via `SetDifficultyPayload`) et téléporte tous les joueurs vers
  `MapInstance` (l'emplacement partagé de "la map en cours", voir plus bas) — le choix de map
  précis, lui, n'a encore aucun effet (une seule map placeholder générique pour l'instant).
  Détail dans [02-gameplay.md](02-gameplay.md#la-taverne--choix-de-map-et-difficulté). **Testé
  en jeu** (2026-08-23), aller-retour taverne/map inclus (`/dd_leave`) : fonctionne.
- ✅ Victoire et défaite (`PhaseTransitions.onVictory/onDefeat`) : la partie se termine
  vraiment maintenant. Nettoyer la dernière vague (`current_wave == MAX_WAVE`) diffuse un
  message de victoire ; la destruction du Cristal d'Eternia diffuse un message de défaite. Les
  deux remettent la partie à zéro (vague 1, phase Construction) et diffusent un lien cliquable
  "Retour à la taverne" (commande `/dd_leave`, `MapInstance.returnToTavern`) qui nettoie
  l'emplacement de map et téléporte tout le monde. Le cristal détruit **n'est pas replacé
  automatiquement** — voir "Ce qui reste" plus bas. Détail dans
  [02-gameplay.md](02-gameplay.md#victoire-et-défaite--phasetransitionsonvictoryondefeat).
  **Testé en jeu** (2026-08-23).
- ✅ Coffre de mana (`block/ManaChestBlock.java`, `ManaChestBlockEntity.java`, 2026-08-24,
  feuille "Idées" du plan Excel du joueur) : meuble de map, comme le Cristal d'Eternia/le
  Spawner — posé par le créateur, pas par un joueur en jeu. Donne une quantité de mana
  configurable par map au clic droit en survie, une fois par vague (comparaison à
  `CURRENT_WAVE`), **quelle que soit la phase** (2026-08-26 : la restriction "Construction
  uniquement" a été retirée, un joueur peut vouloir du mana en pleine Combat). Comme dans le
  jeu de référence, le coffre **disparaît** une fois ouvert (invisible et traversable,
  propriété de blockstate `OPENED`) et **réapparaît** à la vague suivante
  (`ManaChestBlock#respawnAll`, appelé par `PhaseTransitions#enterBuild`, via un registre
  `ACTIVE_MANA_CHESTS` — même principe qu'`ACTIVE_SPAWNERS`) — **signalé cassé en jeu**
  (2026-08-26), revu en détail sans trouver de cause, voir "Ce qui reste" ci-dessous. Clic
  droit en créatif ouvre un écran de configuration (même patron que `SpawnerConfigScreen`, un
  seul champ) — configuration figée hors créatif, comme le spawner. Distribuera aussi des
  armes plus tard, hors scope pour l'instant (voir "Ce qui reste"). Détail dans
  [02-gameplay.md](02-gameplay.md#le-coffre-de-mana--blockmanachestblockjava).
- ✅ Suppression de tour (`client/TowerRemovalState.java`,
  `client/TowerRemovalClientEvents.java`, `network/RemoveTowerPayload.java`) : décidé avec le
  joueur (2026-08-26) sur le modèle du jeu de référence — touche dédiée (`remove_tower_mode`,
  `X` par défaut) pour entrer/sortir d'un mode suppression, puis clic gauche sur une tour visée
  pour la détruire instantanément et récupérer 50% de son coût en mana
  (`TOWER_MANA_REFUND_RATIO`, valeur de test comme les coûts de pose). Symétrique à la roue de
  pose côté serveur (phase Construction uniquement, revalidation complète, aucune confiance
  dans le client). **Deux retours de test corrigés le 2026-08-26** : le mode se désactive
  maintenant après **chaque** suppression (au lieu de rester actif pour en enchaîner plusieurs
  — retour du joueur, usage réel généralement une tour à la fois) ; et l'exclusion mutuelle
  avec la roue de pose, qui ne bloquait que dans un sens, bloque maintenant les deux (ouvrir la
  roue pendant que le mode suppression est actif ne faisait rien pour l'empêcher — un clic
  gauche pendant la pose déclenchait alors à la fois l'annulation de la pose et la suppression
  de la tour visée). Détail dans
  [02-gameplay.md](02-gameplay.md#la-suppression-de-tour--clienttowerremovalstatejava-clienttowerremovalclienteventsjava-networkremovetowerpayloadjava).
- ✅ Casser un bloc est désactivé pour tout joueur non créatif (`ModEvents.onBlockBreakAttempt`,
  `BreakBlockEvent`) : décidé avec le joueur (2026-08-26), suite directe du point précédent —
  plutôt que de traiter les tours au cas par cas, plus aucun bloc ne se casse en survie, quel
  qu'il soit (terrain, taverne, tours...). Effet de bord voulu : le minage des tours à la
  pioche (qui laissait un item désormais inerte, voir plus haut) est réglé sans rien coder de
  spécifique aux tours — la touche dédiée devient de fait la seule façon de les retirer. Détail
  dans
  [02-gameplay.md](02-gameplay.md#casser-un-bloc-est-désormais-désactivé--modeventsonblockbreakattempt).
  **Jamais testé en jeu.**
- ⚠️ **Fusion locale de test (2026-08-26)** : `feature/mana-crystals` avait sa propre logique de
  remboursement au clic-pioche (`ModEvents.onTowerBreak`, même `TOWER_MANA_REFUND_RATIO`),
  écrite avant que `feature/tower-removal` n'introduise la touche dédiée. Les deux ensemble
  auraient été exploitables (`onTowerBreak` ne vérifiait pas `event.isCanceled()` avant de
  créditer le mana, donc combinable avec `onBlockBreakAttempt` pour du mana gratuit sans
  vraiment casser la tour) — `onTowerBreak` a été retiré dans cette branche de test. **À régler
  pour de vrai** avant/au moment de merger l'une des deux PR dans `main` : celle qui merge en
  second devra retirer ce handler (ou les réconcilier autrement).
- ✅ Bloc de spawn joueur (`ModBlocks.PLAYER_SPAWN`,
  `MapInstance#findAndConsumeSpawnMarker`) : décidé avec le joueur (2026-08-26), repris du plan
  Excel (feuille "Idées" > "CHOIX DE MAP") — le créateur d'une map peut poser ce bloc à
  l'endroit où les joueurs doivent apparaître ; `MapInstance.startGame` le cherche, le retire,
  et téléporte les joueurs sur sa position plutôt que sur `MAP_POS`. Retombe sur `MAP_POS`
  (comportement inchangé) si aucun n'est trouvé — **toujours le cas aujourd'hui**, le
  mécanisme n'a rien à trouver tant que `buildPlaceholderArena()` ne pose qu'un sol générique.
  **Pas concrètement testable avant qu'une vraie structure `.nbt` de map n'existe** — voir
  "Système de maps/structures" plus bas et
  [02-gameplay.md](02-gameplay.md#le-bloc-de-spawn-joueur--blockplayerspawnblockjava-mapinstancefindandconsumespawnmarker).
  **Corrigé le 2026-08-26** : la texture de l'item était cassée en main/inventaire (aucun
  `models/item/player_spawn.json`, seulement le modèle de bloc) — probablement le même souci
  sur d'autres blocs du mod, jamais vérifié pour eux, voir
  [02-gameplay.md](02-gameplay.md#texture-cassée-en-main--modelsitemplayer_spawnjson).
  **Changé le 2026-08-30** (demandé en jeu) : le marqueur est désormais **invisible et
  traversable**, ciblable en créatif uniquement — exactement le traitement déjà appliqué à
  `SpawnerBlock`. D'où une classe dédiée `block/PlayerSpawnBlock.java`, là où c'était un
  `registerSimpleBlock` sans classe. L'auto-suppression au démarrage ne suffisait pas :
  `findAndConsumeSpawnMarker` ne consomme que le **premier** marqueur trouvé (les autres restent
  posés et visibles), et le marqueur se voit de toute façon tant que la partie n'a pas démarré.
  **Jamais vérifié visuellement.**
- ✅ Écran de fin de partie (`client/gui/screen/GameOverScreen.java`,
  `network/GameOverPayload.java`) : décidé avec le joueur (2026-08-26), repris du plan Excel
  ("GUI avec rejouer ou taverne") — s'ouvre automatiquement sur chaque client à la victoire/
  défaite, titre vert/rouge + deux boutons. "Rejouer" envoie `StartGamePayload`, exactement
  comme le bouton "Jouer" de `MapSelectionScreen` (même limite : ne restaure pas le Cristal
  d'Eternia s'il a été détruit, puisque `buildPlaceholderArena()` n'en pose de toute façon
  jamais un — voir "Ce qui reste" plus bas). "Retour à la taverne" exécute la commande de
  harnais `/dd_leave`. Premier paquet **clientbound** du mod (tous les autres vont du client
  vers le serveur) — handler enregistré côté client uniquement (`DungeonDefendersModClient`),
  pas dans `ModNetworking` (chargée des deux côtés), pour ne jamais charger de classe cliente
  sur un serveur dédié. **Deux corrections le 2026-08-26**, suite à un premier test en jeu :
  le titre ne s'affichait pas du tout (couleurs écrites sans octet alpha explicite —
  `GuiGraphicsExtractor#text` ignore silencieusement tout texte à alpha 0, contrairement à
  l'ancien `GuiGraphics.drawString` qui le forçait à `0xFF` par défaut) ; et les messages
  système de victoire/défaite + le lien "Retour à la taverne" du chat ont été retirés
  (`PhaseTransitions.onVictory/onDefeat`), devenus redondants avec cet écran. Détail dans
  [02-gameplay.md](02-gameplay.md#lécran-de-fin-de-partie--clientguiscreengameoverscreenjava-networkgameoverpayloadjava).
- ✅ Contour de sélection masqué sur les tours et les cristaux
  (`client/BlockOutlineClientEvents.java`) : demandé en jeu le 2026-08-30 pour l'immersion — la
  boîte filaire noire vanilla, alignée sur `getShape` (1,5 bloc de haut pour une tour, 3 pour le
  Cristal d'Eternia), flottait visiblement autour des modèles custom au lieu de les épouser.
  Passe par `ExtractBlockOutlineRenderStateEvent`, annulé (`RenderHighlightEvent` n'existe plus
  dans cette version de NeoForge) : **seul le rendu du contour disparaît, `getShape` n'est pas
  touché** — viser, cliquer, le vote « prêt », le choix de map et le mode suppression de tour
  fonctionnent exactement comme avant. À l'opposé du choix fait pour `SpawnerBlock`, où vider
  `getShape` sert justement à rendre le bloc introuvable en survie. Reconnaissance par block
  entity (`AbstractTowerBlockEntity`, donc générique à toute tour future, et
  `EterniaCrystalBlockEntity`) plus la classe `TavernCrystalBlock`, reconnue par son bloc (son block entity, depuis le 2026-11-28, ne porte que son modèle animé).
  Option CLIENT `showTowerBlockOutline` pour remettre le contour, **décochée par défaut**.
  **Jamais vérifié visuellement.** Détail dans
  [02-gameplay.md](02-gameplay.md#le-contour-de-sélection-masqué-sur-les-tours-et-les-cristaux--clientblockoutlineclienteventsjava).

- ✅ **Repérage des blocs marqueurs en créatif** (`client/MarkerOverlayClientEvents.java`,
  2026-09-06) : demandé en jeu pendant le premier test de la pile maps/taverne — les 5 blocs
  marqueurs (spawn joueur, zone interdite, config de map, support de mannequin, spawner) sont
  tous `RenderShape.INVISIBLE`, seul repérable en créatif en visant très précisément au jugé.
  Scan périodique (1x/s, rayon 16 blocs, valeurs de test) autour du joueur créatif ; chaque
  marqueur trouvé affiche un contour coloré (une couleur par type, `LineBoxRenderer.java`,
  extrait à cette occasion de sa 3e copie entre `TowerPlacementClientEvents` et
  `TowerRemovalClientEvents`) et une étiquette de nom **à travers les murs**
  (`submitNameTag(..., seeThrough=true)`, même mécanisme que le nom d'un mob brillant). Rien en
  survie : outil d'édition de map uniquement. **Jamais vérifié en jeu**, coût du scan non
  profilé. Corrigé au passage : la texture d'item cassée (violet/noir) de `player_spawn`,
  `no_build_zone`, `map_config` et `training_dummy` — il leur manquait le modèle d'item au
  nouveau format (`assets/dungeon_defenders/items/<nom>.json`), ils n'avaient que l'ancien
  (`models/item/<nom>.json`), plus lu par cette version du jeu.

- ✅ **Plan plein écran de la zone actuelle** (`client/MapOverlay*.java`, 2026-09-07) : touche
  maintenue (`Tab` par défaut), affiche un rectangle schématique de la taverne ou de la map en
  cours avec un point par joueur connecté et un marqueur du cristal — décidé explicitement comme
  un essai expérimental ("on verra sinon on fera autrement"), en parallèle de la reconstruction
  de la taverne. A demandé trois nouveaux attachments génériques,
  `ModAttachments.PLAYFIELD_SIZE_X/Y/Z`, remplis par `MapInstance#startGame` et
  `TavernSpawn#placeTavern` — rien n'exposait la taille réelle de la zone posée au client
  jusqu'ici. Scan borné exactement à cette zone (pas un rayon deviné) pour repérer le cristal.
  `key.playerList` (liste des joueurs vanilla, aussi sur Tab par défaut) est libérée au
  démarrage du client (`DungeonDefendersModClient#onClientSetup`, `setKey(UNKNOWN)`) : le mod
  n'en a plus l'usage, demandé en jeu pour ne pas superposer les deux affichages.
  Pas d'interpolation de mouvement, pas de rendu de terrain façon carte vanilla, pas d'étiquette
  de nom (couleur fixe pour le joueur local, palette déterministe par UUID pour les autres) —
  simplifications assumées pour un premier essai. **Jamais vérifié en jeu.** Détail dans
  [02-gameplay.md](02-gameplay.md#le-plan-plein-écran--clientmapoverlayjava-mapinstancejava-tavernspawnjava).

- ✅ **Mannequin d'entraînement** (`entity/TrainingDummyEntity.java`,
  `block/TrainingDummyBlock.java`, `block/entity/TrainingDummyBlockEntity.java`, 2026-08-31) :
  cible immobile et indestructible attaquée par les tours, pour mesurer leurs dégâts sans monter
  une vraie vague. Demandé par le joueur pour la taverne. Hérite de `Zombie` par nécessité —
  les tourelles ne ciblent que des `Monster`, et ça permet de réutiliser `ZombieRenderer` sans
  créer de modèle. Tout le reste est neutralisé : aucun goal, `setNoAi`, pas de combustion au
  soleil, `KNOCKBACK_RESISTANCE` à 1.0, pas de despawn, et 1024 PV remis au maximum à chaque
  coup. Le bloc support (invisible/traversable, comme le spawner) réinvoque le mannequin s'il a
  disparu, une fois par seconde — choisi plutôt qu'une entité posée directement dans le `.nbt`
  de la taverne pour qu'aucun doublon ne puisse s'accumuler même si le nettoyage d'entités
  ratait l'ancien. **Limites assumées** : le mannequin ressemblait à un zombie jusqu'au 2026-11-27
  (c'est désormais son bloc qui le dessine, modèle `dd_dummy` de l'Atelier), et l'absence de barre de vie tient au filtre par type de
  `MobHealthBarRenderer`, pas à une exclusion explicite. **Corrigé (2026-09-06, retour en jeu)** :
  le mannequin apparaissait un bloc plus haut que le support, invoqué à `pos.above()` plutôt qu'à
  la position du bloc lui-même — même principe que `PlayerSpawnBlock` désormais, le marqueur EST
  l'emplacement visé. Détail dans
  [02-gameplay.md](02-gameplay.md#le-mannequin-dentraînement--entitytrainingdummyentityjava-blocktrainingdummyblockjava).

- ✅ **Phase Taverne** (`GamePhase.TAVERN`, 2026-09-01) : troisième phase, à côté de
  Construction et Combat. Décidée avec le joueur — plutôt qu'**interdire** la construction dans
  le hub (l'approche que j'avais proposée), elle la rend **délibérée** : la taverne devient une
  zone d'essai libre, ce qui va de pair avec le mannequin d'entraînement qui y vit. Pose et
  suppression de tours autorisées, **gratuites et sans remboursement** (aucun monstre à tuer
  dans le hub, donc aucun mana n'y rentre) ; spawners, vagues, score et XP inactifs ; HUD Vague
  et Ennemis masqués. `GamePhase#allowsTowerBuilding()`/`isInGame()` centralisent les deux tests
  au lieu de les répéter. La valeur par défaut de l'attachment passe de `BUILD` à `TAVERN`, et
  `TavernSpawn` force cette phase à chaque chargement du monde. Nouvelle
  `PhaseTransitions.startNewGame` appelée par `MapInstance.startGame` — distincte d'`enterBuild`,
  qui fait *avancer* la vague et démarrerait donc une partie à la vague 2 ; cette remise à zéro
  était implicite tant que la phase par défaut valait `BUILD`. Les tours d'essai de la taverne
  sont effacées au lancement d'une partie (`TavernSpawn.clearTestTowers`). **Jamais vérifié en
  jeu.** Détail dans [02-gameplay.md](02-gameplay.md#la-phase-taverne--gamephasetavern).

- ✅ **Zones interdites à la pose de tours** (`block/NoBuildZoneBlock.java`, 2026-09-02) :
  marqueur de map, invisible/traversable/ciblable en créatif seulement, un bloc par case
  interdite. **Liste noire** (interdit) et non liste blanche (autorisé), décidé avec le joueur —
  un oubli du mappeur autorise une pose en trop plutôt que de rendre un endroit injouable.
  Il bloque la pose simplement **en occupant la case** : un bloc normal n'est pas
  `canBeReplaced()`, ce que testent déjà le ciblage client et l'autorité serveur. Les deux
  ajoutent un test explicite du marqueur uniquement pour **expliquer** le refus
  (`dungeon_defenders.tower.no_build_zone`) — sans lui, l'hologramme devient rouge sans cause
  visible, le bloc étant invisible. Pas de marqueur de volume (deux coins), pas de surbrillance
  de la zone : volontaire, voir 02-gameplay.md. **Jamais vérifié en jeu.** Détail dans
  [02-gameplay.md](02-gameplay.md#les-zones-interdites-à-la-pose--blocknobuildzoneblockjava).

- ✅ **Bouton « Abandonner le niveau » dans le menu pause**
  (`client/PauseMenuClientEvents.java`, `network/LeaveMapPayload.java`, 2026-09-02) : choisi avec
  le joueur plutôt qu'un bloc de sortie à poser dans chaque map — ça marche sur toutes les maps
  sans que le mappeur ait quoi que ce soit à placer, y compris celles où il aurait oublié une
  sortie. Ajouté via `ScreenEvent.Init.Post`, affiché **uniquement pendant une partie**
  (`GamePhase#isInGame()`), positionné sous le widget le plus bas déjà présent plutôt qu'à des
  coordonnées en dur (la mise en page du menu pause change selon les versions, et d'autres mods
  peuvent y ajouter des boutons). Confirmation par `ConfirmScreen` avant d'agir : le menu pause
  s'ouvre par réflexe, un clic à côté ferait perdre la partie. Le message précise que **tous**
  les joueurs sont ramenés. `/dd_leave` reste en parallèle comme harnais de test. **Jamais
  vérifié en jeu.** Détail dans
  [02-gameplay.md](02-gameplay.md#abandonner-un-niveau--clientpausemenuclienteventsjava-networkleavemappayloadjava).

- ✅ **Création de map entièrement en jeu** (`init/MapRegistry.java`, `init/MapDefinition.java`,
  `block/MapConfigBlock.java`, 2026-09-02) : les maps ne sont plus une liste fermée écrite en dur
  (l'enum `GameMap` est supprimé) mais **découvertes à l'exécution** parmi les structures
  disponibles. Le gestionnaire de structures cherchant à la fois dans le dossier `generated/` de
  la sauvegarde et dans toutes les ressources chargées (datapacks et jars de mods, tous
  namespaces confondus), une map sauvegardée en jeu avec un bloc de structure est chargeable
  immédiatement, et **un pack tiers est découvert sans une ligne de code de sa part**. Le
  namespace fait office de pack. Les réglages (nom, ordre, nombre de vagues, multiplicateur de
  score) vivent dans un bloc posé DANS la map, voyagent donc dans le `.nbt`, et se lisent sans
  poser la structure. `MAX_WAVE` n'est plus qu'un repli : le nombre de vagues vient de la map
  (`ModAttachments.MAP_WAVE_COUNT`). L'écran de choix passe à trois colonnes (packs / map /
  difficulté) et reçoit sa liste du serveur. `StartGamePayload` porte enfin la map choisie — le
  carrousel n'était que décoratif jusque-là. **Jamais vérifié en jeu.** Détail dans
  [02-gameplay.md](02-gameplay.md#créer-une-map-entièrement-en-jeu--initmapregistryjava-blockmapconfigblockjava).

- ✅ **Force-chargement de la zone de map** (`init/ModChunkTickets.java`, 2026-09-02) : sans lui,
  Minecraft ne fait tourner que les chunks proches du groupe, et un spawner éloigné cesse
  simplement de fonctionner — sans erreur, avec pour seul symptôme « certains ennemis
  n'apparaissent jamais ». Passe par le système de tickets de NeoForge (propriétaire, persistance,
  revalidation au chargement du monde) plutôt que par `/forceload`. Forcé sur la même emprise que
  le nettoyage à `startGame`, relâché à `returnToTavern`, et **tout est supprimé au chargement du
  monde** : un serveur arrêté en pleine partie garderait sinon la zone chargée indéfiniment.
  **Jamais vérifié en jeu.** Détail dans
  [02-gameplay.md](02-gameplay.md#le-force-chargement-de-la-zone--initmodchunkticketsjava).

- ✅ **`/dd_export <namespace>`** (`MapExporter.java`, 2026-09-02) : emballe les maps d'un pack
  dans un jar d'extension prêt à publier — `mods.toml` généré (`modLoader = "lowcodefml"`,
  dépendance requise à `dungeon_defenders`), structures, aperçus s'ils existent, fichier de
  langue de départ. Un jar par **pack**, écrit dans
  `<dossier du serveur>/dungeon_defenders_export/`. Réservé au niveau de permission gamemaster.
  Seules les maps créées en jeu sont exportées. Le TOML et le JSON générés ont été validés hors
  jeu (analyse syntaxique), et `lowcodefml` est bien présent dans le loader de cette version —
  mais **le jar produit n'a jamais été chargé par Minecraft**. Détail dans
  [02-gameplay.md](02-gameplay.md#dd_export-namespace--le-jar-est-généré-pour-toi).

- ✅ **Pack « Maps de test » séparé de la Campagne** (namespace `dungeon_defenders_test`,
  2026-09-12, sur demande du joueur) : les maps qui ne sont pas du contenu vivent sous
  `data/dungeon_defenders_test/structure/map/` plutôt que sous `data/dungeon_defenders/` —
  `MapRegistry` les découvre pareil (le filtre porte sur le chemin `map/*`, pas le namespace),
  elles apparaissent simplement dans leur propre colonne de pack à l'écran de choix
  (`dungeon_defenders.map_pack.dungeon_defenders_test`, "Maps de test"/"Test Maps") au lieu de
  polluer « Campagne ». Aucun changement de code, juste un déplacement de fichiers + une
  traduction. Détail dans
  [02-gameplay.md](02-gameplay.md#le-pack--maps-de-test--datadungeon_defenders_test).

- ✅ **Map de test livrée** (`data/dungeon_defenders_test/structure/map/test_arena.nbt`,
  2026-09-02) : arène 49×6×49 générée hors du jeu par `tools/generer-map-de-test.py`, pour
  rendre la chaîne complète (découverte, chargement, config, vagues, force-chargement)
  exerçable avant qu'une vraie map existe. Contient cristal, spawner configuré, coffre de mana,
  marqueur de spawn, zones interdites et un bloc de config réglé sur **3 vagues** — différent du
  défaut de 5 exprès. Le fichier a été relu tag par tag après génération. **Jamais chargée par
  Minecraft.** Détail dans [02-gameplay.md](02-gameplay.md#maptest_arenanbt).

- ✅ **Map de test « écart IA » livrée**
  (`data/dungeon_defenders_test/structure/map/couloir_ecart_ia.nbt`, 2026-09-12) : couloir
  9×6×90 généré hors du jeu par `tools/generer-map-ecart-ia.py`, dédié à
  [SeekEterniaCrystalGoal](05-etat-et-problemes-connus.md#convergence-longue-distance-vers-le-cristal-seeketerniacrystalgoal) —
  74 blocs entre le spawner et le cristal, bien au-delà des 16/35 blocs qui suffisaient avant ce
  goal. Le fichier a été relu et vérifié (bornes, entités posées sur du solide, écart réel) après
  génération. **Jamais chargée par Minecraft.** Détail dans
  [02-gameplay.md](02-gameplay.md#mapcouloir_ecart_ianbt).

- ✅ **Map de test « détour IA » livrée**
  (`data/dungeon_defenders_test/structure/map/detour_ia.nbt`, 2026-09-12) : salle 13×11×34
  générée hors du jeu par `tools/generer-map-detour-ia.py`, complémentaire de
  `couloir_ecart_ia` — distance modérée (~27 blocs) mais deux obstacles qui rendent la ligne
  droite impossible (un mur avec un passage étroit sur un côté, puis une falaise de 3 blocs
  franchissable seulement via une rampe à l'opposé), pour vérifier que
  `SeekEterniaCrystalGoal` sait aussi contourner un obstacle et pas seulement foncer tout droit.
  Vérifiée hors jeu par une simulation BFS (mêmes règles de déplacement que le pathfinder
  vanilla : 1 bloc de hauteur maximum par pas) qui confirme qu'un chemin existe et passe
  obligatoirement par les deux détours — pas seulement une relecture visuelle des coordonnées.
  **Jamais chargée par Minecraft.** Détail dans
  [02-gameplay.md](02-gameplay.md#mapdetour_ianbt).

- ✅ **Ennemis data-driven, étape 1** (2026-09-29, plan :
  [data-driven/ennemis.md](data-driven/ennemis.md)) : l'enum `SpawnableEnemy` est remplacé par
  des JSON (`data/<ns>/dungeon_defenders/enemy/*.json`), rechargés par `/reload` sans redémarrer,
  synchronisés au client (`EnemyDefinitionsPayload`). Les spawners sauvegardent désormais un
  identifiant ; l'ancien format (ordinal) reste lisible, est converti et loggé une fois par
  spawner, et `/dd_export` convertit les maps qu'il publie. Ennemi inconnu : log, rien ne spawne,
  exclu du total de vague, jamais de crash. **Aucune valeur de gameplay changée** (vérifié par le
  gametest `enemy_shipped_values`, et par comparaison des trois `.nbt` de test régénérés : seul le
  champ `Enemy` diffère). 4 gametests ajoutés, les 7 passent. **Jamais testé en jeu** : voir
  [06-a-tester.md](06-a-tester.md).
  - **Gel de l'enum levé** : l'enum n'existe plus. La table `init/LegacyEnemyIds.java`
    (`0` → zombie, `1` → squelette) est, elle, figée **pour toujours**.
  - **Écarts par rapport au plan**, tous sans effet de gameplay :
    - la version du protocole réseau passe de `"1"` à `"2"`, pour qu'un client resté sur
      l'ancienne version soit refusé proprement ;
    - « Valider » dans l'écran du spawner conserve une ligne d'ennemi inconnu déjà présente, au
      lieu de la supprimer ;
    - un `/reload` recalcule le total de vague des niveaux qui ont des spawners ;
    - le registre des spawners actifs a été corrigé (voir la ligne suivante).
- ✅ **Amélioration des tours** (2026-11-10) : touche U en regardant une tour, 4 niveaux, +25 %
  de PV max et de dégâts par niveau, un niveau coûte 75 % du coût de pose ; le remboursement au
  retrait compte tout le mana investi. Réglages dans `balance/towers.json`. Formule jamais
  discutée avec le joueur : **première proposition, à ajuster**. Voir
  [02-gameplay.md](02-gameplay.md#améliorer-une-tour--abstracttowerblockentityupgrade-networkupgradetowerpayloadjava).
  Gametest `tower_upgrade`. **Jamais vu en jeu.**
- ✅ **Pose et retrait de tour au-delà de 8 blocs** (2026-11-10, bug) : le client laissait viser
  jusqu'à 20 blocs, le serveur refusait sans message au-delà de 8. Les deux partagent maintenant
  `TowerDefinition.REACH`.
- ✅ **Multiplicateur de score « aucune tour perdue »** (2026-11-10) : dernier élément de la
  feuille de route du score, `no_tower_lost_multiplier` (×1.25).
- ✅ **Variantes d'ennemis** (2026-11-10) : stats optionnelles dans le JSON d'un ennemi (PV,
  vitesse, taille, dégâts de mêlée), et plusieurs ennemis possibles sur un même type de mob grâce
  au marquage `ENEMY_ID`. Trois ennemis livrés en plus : brute, coureur, tireur d'élite. Voir
  [data-driven/ennemis.md](data-driven/ennemis.md#extension-du-2026-11-10--stats-optionnelles-et-variantes).
  Gametest `enemy_variants`. **Jamais vus en jeu** (taille, vitesse, équilibrage à juger).
- ✅ **Les monstres ne brûlent plus au soleil** (2026-11-10) : avec l'heure figée à midi, zombies
  et squelettes auraient pris feu en permanence sur une map à ciel ouvert (ils brûlaient déjà en
  journée avant). Corrigé en remplaçant la timeline vanilla `day` par une copie sans la piste
  `monsters_burn`. Voir
  [02-gameplay.md](02-gameplay.md#les-monstres-ne-brûlent-plus-au-soleil--dataminecrafttimelinedayjson).
  Gametest `monsters_do_not_burn`. **À confirmer en jeu.**
- ✅ **Bonus et multiplicateurs de score, score final, compte à rebours** (2026-11-10) : bonus
  de fin de vague et de fin de map, multiplicateurs « aucun dégât subi » et « cristal intact »,
  multiplicateur de difficulté, et le multiplicateur de score de la map (qui existait dans le
  bloc de configuration sans être lu). Score final affiché sur l'écran de fin. Compte à rebours
  de 3 s entre le vote « prêt » et le Combat. Toutes les valeurs dans `balance/score.json` et
  `balance/pacing.json`. Voir
  [02-gameplay.md](02-gameplay.md#bonus-et-multiplicateurs-de-score--initscorekeeperjava).
  Gametests `score_bonuses` et `combat_countdown`. **Jamais vu en jeu.** Reste de la feuille de
  route : le multiplicateur « aucune tour détruite ».
- ✅ **Inspection d'une tour posée + description dans la roue** (2026-11-10, issues #13, #15,
  #16) : regarder une tour affiche sa portée au sol, sa barre de vie même pleine, son nom et ses
  PV sous le viseur ; la roue affiche une phrase de description par tour. Voir
  [02-gameplay.md](02-gameplay.md#inspecter-une-tour-posée--clienttowerinspectclienteventsjava).
  Rendu jamais vu : **à tester en jeu**.
- ✅ **Heure du monde figée, heure propre à chaque map** (2026-11-10, issues #44 et #45) :
  plus de cycle jour/nuit ni de météo. La taverne est à `defaultTimeOfDay` (config, midi par
  défaut) ; une map peut fixer la sienne dans son bloc de configuration (nouveau champ dans
  l'écran). Voir [02-gameplay.md](02-gameplay.md#lheure-du-monde-figée--worldtimejava).
  Gametest `world_time_frozen`. **Jamais vu en jeu.**
- ✅ **Stats des tours data-driven, étape 2** (2026-11-10,
  [data-driven/tours.md](data-driven/tours.md)) : PV, coût en mana, dégâts, cadence, portée, cône,
  repousse, rayon de zone et projectile de chaque tour vivent dans
  `data/<ns>/dungeon_defenders/tower/<id>.json`, relus par `/reload` et appliqués aux tours déjà
  posées. La liste des tours et leur comportement restent en Java. Validation stricte ; fichier
  absent ou invalide → valeurs par défaut du code, avec un message. **Aucune valeur changée**
  (gametest `tower_shipped_values`). **Jamais testé en jeu.**
- ✅ **Réglages globaux data-driven, étape 3** (2026-11-10,
  [data-driven/equilibrage.md](data-driven/equilibrage.md)) : multiplicateurs de difficulté,
  hausse par vague, part de mana remboursée au retrait d'une tour et expérience par niveau vivent
  dans `balance/*.json` (`init/BalanceValue`, `init/GameBalance`), relus par `/reload`,
  synchronisés au client. Mécanisme générique : ajouter un réglage = une ligne d'enum + une clé
  JSON. **Aucune valeur changée** (gametest `balance_shipped_values`). **Jamais testé en jeu.**
- ✅ **Registre des spawners actifs corrigé** (2026-09-29, trouvé par le gametest
  `enemy_unknown_excluded_from_wave`) : vraie cause du « total de vague bloqué à 0 » du
  2026-09-12. `LevelChunk#setBlockEntity` appelle `setLevel()` sur le nouveau block entity puis
  `setRemoved()` sur celui qu'il remplace, à la même position. `SpawnerBlockEntity#setRemoved`
  retirait donc du registre `ACTIVE_SPAWNERS` le spawner tout juste enregistré (typiquement à la
  pose d'une structure de map). Désormais, le retrait est différé et n'a lieu que s'il n'y a plus
  de spawner à cette position. Même patron suspect pour les coffres de mana, voir « Les coffres
  ne réapparaissent pas en jeu ».

- ✅ **Deuxième map, plus travaillée** (`data/dungeon_defenders/structure/map/ruins_sanctuary.nbt`,
  2026-09-08) : « Sanctuaire en Ruines », 63×9×63, trois couloirs de monstres (compositions
  différentes) convergeant en rampe vers une plateforme centrale surélevée avec le Cristal
  d'Eternia, décor de piliers en ruine. Demandé par le joueur pour voir jusqu'où la génération
  sans passer par le jeu peut aller — **concept librement inspiré** de la structure générale des
  premières maps de la campagne du jeu de référence (couloirs multiples + salle centrale
  surélevée), explicitement **pas** une reproduction précise (ni dimensions, ni textures, ni
  tracé exact). Générée par `tools/generer-map-sanctuaire.py`, même méthode que `test_arena`.
  Un vrai bug trouvé et corrigé pendant l'écriture : une première version plaçait le cristal et
  les marqueurs **à la même hauteur** que le bloc de sol plutôt qu'un bloc au-dessus — détecté
  par un garde-fou ajouté au script (positions hors bornes refusées, décompte des écrasements
  intentionnels) puis confirmé par relecture programmatique du `.nbt` généré (rampes continues,
  aucun marqueur flottant, murs pleins). **Jamais chargée par Minecraft ni vue en jeu** — ces
  vérifications portent sur la cohérence du fichier, pas sur le rendu visuel réel. Détail dans
  [02-gameplay.md](02-gameplay.md#une-deuxième-map-plus-travaillée--mapruins_sanctuarynbt).

  **2026-11-16** : ses spawners sont régénérés au format data-driven (`dungeon_defenders:zombie`,
  `dungeon_defenders:skeleton`) — plus de ligne « converti » dans le log à chaque partie. Fait
  sur `test/tout-ensemble` seulement : la PR #41 d'origine, antérieure au data-driven, garde
  l'ancien format (toujours lisible).
- ✅ **Héros Alchimiste, six tours et deux sorts** (2026-11-16, branche
  `feature/heros-alchimiste`) : deuxième héros, **de conception propre au mod** (rien n'est repris
  du jeu de référence). Tours : Cuve instable, Alambic givrant, Projecteur d'acide, Lance-fioles,
  Pylône catalyseur, Condenseur de mana ; sorts : Fiole de givre, Catalyse. Nouvelle catégorie
  de tours « à impulsions » (`AbstractPulseTowerBlockEntity`), bonus de dégâts temporaire sur
  toute tour (`applyDamageBoost`), corrosion (`entity/Corrosion`). Détail dans
  [02-gameplay.md](02-gameplay.md#lalchimiste--deuxième-héros-herodefinitionalchemist). Couvert
  par trois gametests (`hero_rosters`, `alchemist_support_towers`, `alchemist_damage_towers`).
  **Jamais vu en jeu**, équilibrage théorique.
- ✅ **Héros Ingénieur, six tours et deux sorts** (2026-11-16, branche `feature/heros-ingenieur`) :
  troisième héros, de conception propre au mod. Tours : Barricade blindée, Tourelle à répétition,
  Tourelle longue portée, Marteau-pilon, Bobine magnétique, Station de réparation ; sorts :
  Réparation d'urgence, Champ de force. Ajoute `repair` et le bouclier temporaire à
  `AbstractTowerBlockEntity`. Détail dans
  [02-gameplay.md](02-gameplay.md#lingénieur--troisième-héros-herodefinitionengineer). Gametest
  `engineer_towers`. **Jamais vu en jeu**, équilibrage théorique.
- ✅ **Héros Géomancien, six tours et deux sorts** (2026-11-16, branche
  `feature/heros-geomancien`) : quatrième héros, de conception propre au mod. Tours : Haie de
  ronces, Totem de boue, Geyser, Lance-rochers, Flèche de cristal, Pierre de vie ; sorts : Séisme,
  Peau de pierre. Ajoute le crochet `onDamaged` à `AbstractTowerBlockEntity`. Détail dans
  [02-gameplay.md](02-gameplay.md#le-géomancien--quatrième-héros-herodefinitiongeomancer).
  Gametest `geomancer_towers` (la Pierre de vie n'est pas couverte). **Jamais vu en jeu**,
  équilibrage théorique. Le jeu compte donc **quatre héros et 24 tours**.
- ✅ **Armes de héros et bonus de niveau** (2026-11-16, branche `feature/armes-de-heros`) : une
  arme par héros, donnée automatiquement et jamais perdue (`item/HeroWeapons`) ; épée de mêlée
  pour l'Écuyer, projectile au clic droit pour les trois autres (`item/HeroWeaponItem`, vrai
  projectile depuis le 2026-11-24 : `entity/WeaponProjectileEntity`,
  chiffres dans `balance/weapons.json`) ; le niveau du personnage augmente les dégâts infligés
  par le joueur (+5 % par niveau). Détail dans
  [02-gameplay.md](02-gameplay.md#les-armes-de-héros--itemheroweaponitemjava-itemheroweaponsjava).
  Gametest `hero_weapons`. **Jamais vu en jeu.**
- ✅ **Caractéristiques à répartir** (2026-11-16, branche `feature/points-de-stats`) : un point
  par niveau, quatre caractéristiques (Vitalité, Puissance, Rapidité, Maîtrise des tours), écran
  touche K (`HeroStatsScreen`), chiffres dans `balance/progression.json`. Détail dans
  [02-gameplay.md](02-gameplay.md#les-caractéristiques--initherostatjava-clientguiscreenherostatsscreenjava).
  Gametest `hero_stat_points` ; l'écran lui-même n'a jamais été affiché. **Jamais vu en jeu.**
- ✅ **Progression conservée à la mort** (2026-11-16) : `copyOnDeath` manquait sur tous les
  attachments joueur — mourir remettait niveau, expérience et héros à zéro. Corrigé, **à
  confirmer en jeu**.
- ✅ **Butin et Forge** (2026-11-17, branche `feature/butin-et-forge`) : armes à rareté et bonus
  aléatoires lâchées par les monstres et en fin de vague ; ramassage au sol par deux touches (E
  ranger, F équiper) ; inventaire de la Forge de 100 objets propre au joueur ; une arme équipée
  par héros ; bloc Forge et son écran (onglet Inventaire paginé). Règles fixées avec le joueur.
  Détail dans
  [02-gameplay.md](02-gameplay.md#le-butin-et-la-forge--loot-blockforgeblockjava-clientguiscreenforgescreenjava).
  Gametests `loot_generation` et `loot_equipment` ; **aucune partie cliente n'a jamais tourné**
  (touches, encadré, écran). Armes seulement, pas d'armures.
- ✅ **Barre de vie sur toutes les tours** (2026-11-16) : `TowerHealthBarRenderer` n'était
  enregistré que pour Spike Blockade et Harpoon Turret ; les quatre autres tours de l'Écuyer n'en
  avaient donc jamais eu. Corrigé dans `DungeonDefendersModClient#onRegisterRenderers`.
- ✅ **Système de héros — identité et filtrage des tours** (`init/HeroDefinition.java`,
  `client/gui/screen/HeroSelectionScreen.java`, 2026-09-03) : décidé avec le joueur de construire
  **un héros complet** plutôt que les tours des quatre — la classe de base une fois, les
  différences ensuite. Un `HeroDefinition` (même rôle que `TowerDefinition`) porte l'identifiant,
  le libellé et la liste des tours du héros ; un attachment joueur `HERO`, persisté par nom, dit
  qui l'on est ; la roue ne montre plus que les tours du héros, et `handlePlaceTower` refuse
  côté serveur une tour d'une autre classe. Choix par la touche **H**, refusé en Combat. Le HUD
  affiche le héros à côté du nom et du niveau. Un seul héros (Écuyer) pour l'instant : l'écran
  n'a donc qu'une option, assumé — ça valide la plomberie avant que trois héros s'y ajoutent.
  **Ne couvre PAS** les compétences (les 4 emplacements du HUD restent vides), l'arme, ni les
  stats propres au héros : toutes demandent des décisions de conception non prises. **Jamais
  vérifié en jeu.** Détail dans
  [02-gameplay.md](02-gameplay.md#le-système-de-héros--initherodefinitionjava).
- ✅ **Les compétences** (`ability/`, 2026-09-03) : les 4 emplacements du HUD sont désormais
  fonctionnels — Heal Self et Repair Defense (génériques, maintenues, 1 mana = 1 PV/tick), plus
  les deux sorts de l'Écuyer, Circular Slice (salve, **60 mana et 3s de recharge — valeurs
  réelles du jeu de référence**, confirmées par recherche) et Blood Rage (maintenue, buff
  Speed+Strength). Décidé avec le joueur : « on fait comme le jeu de base » plutôt que
  d'inventer — les mécaniques (maintenue vs salve, interruption du soin par un coup reçu) sont
  celles du jeu de référence, vérifiées, pas reconstruites de mémoire. Le serveur est seul juge
  de la durée d'une canalisation (`ModEvents.onPlayerTick` + `ChannelAbility#canContinue`),
  jamais le client. Touches **1-4**, premier usage de `KeyMapping#isDown()` (maintenue) dans le
  mod plutôt que `consumeClick()`. **Simplifications assumées** : Circular Slice touche une
  fois au lieu de deux, la cible de Repair est fixée à l'appui (pas de re-visée en cours de
  canalisation). Le HUD affiche la recharge, la canalisation en cours et le manque de mana
  depuis le 2026-11-16 (`ClientAbilityState`, `AbilityCooldownPayload`). **Jamais vérifié en
  jeu.** Détail dans [02-gameplay.md](02-gameplay.md#les-compétences--ability-initabilityslotjava).
- ✅ **Aperçu de map capturé en jeu** (2026-11-16) : bouton « Prendre l'aperçu » de l'écran de
  choix (créatif), touche F9, image 128×72 rangée dans la sauvegarde, diffusée aux joueurs et
  embarquée par `/dd_export`. Rangement serveur couvert par le gametest `map_preview_storage` ;
  **la capture elle-même n'a jamais été vue en jeu** (code de rendu écrit sans pouvoir le
  regarder tourner). Détail dans [02-gameplay.md](02-gameplay.md).
- ✅ **Vagues périodiques** (2026-11-16) : un spawner peut ne s'activer qu'une vague sur N
  (`waveStep`), ce qui donne la vague de boss périodique sans nouveau mécanisme. Gametest
  `spawner_wave_step`. **Jamais vérifié en jeu.**

- **`engineer_towers` a de nouveau échoué une fois** (le 2026-11-29, 1 fois sur 3, puis 2 passages sans faute) :
  « monstre tiré vers la bobine (z décroissant) » au tick 0, comme avant la correction du 2026-11-28. Ce test fait
  apparaître un zombie vanilla par le helper, sans passer par `EnemyDefinition` : ce n'est donc pas le décalage hors des
  murs du même jour. Piste : un monstre d'un test voisin du même lot, plus proche de la bobine. À isoler si ça revient.
- **`atelier_capacities` échoue rarement** (vu 1 fois sur 8, le 2026-11-29) : le kobold n'a pas porté son coup, il
  était donc mort ou retiré avant l'impact de son explosion. Cause pas encore trouvée ; le message d'échec dit maintenant
  s'il est mort, retiré (et pourquoi), son dernier coup reçu et sa position. Relancer les gametests suffit en attendant.

### Outil de maps (2026-12-04)

`/dd_map` (`MapCommands`, `MapShare`) : charger, exporter la map en cours, importer un `.nbt` reçu (trié : blocs à
commandes et générateurs vanilla retirés), créer une map entre deux coins, enregistrer sous. Voir
[08-outil-maps.md](08-outil-maps.md). Limite connue : tout passe par des commandes d'opérateur, pas d'écran dédié ;
sur un serveur dédié, les dossiers d'export et d'import sont ceux du serveur.

## Corrections apportées

- **Gametests instables** (corrigé le 2026-11-28) : `engineer_towers`, `geomancer_towers` et `hero_weapons` échouaient
  de temps en temps (le zombie de test n'était ni tiré ni blessé, ou pas visé). Les tests d'un même lot tournent côte à
  côte : l'archer de `atelier_capacities` et la cible de `atelier_towers`, qui vivent plusieurs ticks, étaient pris pour
  cible par les tours des tests voisins. Ces deux tests ont maintenant chacun leur environnement (`seul_*`), donc leur
  propre lot. Règle : un test qui garde des monstres en vie plusieurs ticks va dans son propre environnement.

Les points suivants figuraient dans la première version de cette page et sont réglés.

| Problème | Correction |
|---|---|
| Le renderer ne compilait pas : `new EterniaCrystalBlockEntityRenderer()` sans argument | enregistrement via `EntityRenderersEvent.RegisterRenderers`, qui fournit le `Context` |
| L'interface `BlockEntityRenderer` avait changé (`render` → `submit`) | portage complet sur le trio `createRenderState` / `extractRenderState` / `submit` |
| `VertexConsumer.vertex(...).endVertex()` n'existe plus | `addVertex(pose, x, y, z).setColor(...)` via `submitCustomGeometry` |
| `RenderType.gui()` (type 2D) utilisé dans le monde | `RenderTypes.debugQuads()` — quads non texturés, translucides, non cullés |
| Barre de vie figée à 100 % côté client | `getUpdatePacket` + `getUpdateTag` + `sendBlockUpdated` |
| NPE potentiel : `this.level.players()` sans garde | sortie anticipée si `level == null` ou côté client |
| Chat inondé à chaque changement de PV | diffusion supprimée ; il ne reste que le message de destruction |
| PV pouvant descendre sous 0 | `Math.max(0, health)` dans le setter |
| `useWithoutItem` renvoyait toujours `SUCCESS` | `SUCCESS` côté client, `PASS` si le block entity est absent |
| Goals de zombie cumulés à chaque `EntityJoinLevelEvent` | test `anyMatch(... instanceof AttackEterniaCrystalGoal)` avant ajout |
| Cadence de frappe basée sur `mob.tickCount` | cooldown porté par le goal, remis à zéro quand le mob s'éloigne |
| Dégradé de couleur faux : jaune à 100 % de PV | `red = (1 - p) * 2` au-dessus de 50 % → vert pur à pleine vie |
| Aucun modèle, blockstate ni loot table | ajoutés ; le bloc se drope et se mine à la pioche en diamant |
| `en_us.json` ne contenait que les clés `examplemod` | remplacées par les vraies clés, plus un `fr_fr.json` |

Le goal des zombies a par ailleurs été sorti de `ModEvents` (classe anonyme) vers
`entity/ai/AttackEterniaCrystalGoal.java`, ce qui rend le test anti-doublon possible.

### Corrections trouvées lors des tests en jeu du 2026-08-23

Première vraie session de test en jeu (taverne, cristal en combat, spawners, tours, roue des
tours) — tous les points suivants ont été trouvés en jouant, pas en relisant le code.

| Problème | Correction |
|---|---|
| Tout le texte du HUD (mana/vie/vague/score/...) était invisible | `TEXT_COLOR` sans canal alpha (`0xFFFFFF`, alpha=0) dans 3 écrans + les overlays HUD — `GuiGraphicsExtractor.text()` ignore le rendu si `alpha == 0` ; corrigé en `0xFFFFFFFF` partout |
| La tourelle Harpoon ne tirait jamais | `lastFireTick` initialisé à `Long.MIN_VALUE` : `now - lastFireTick` débordait vers un nombre toujours négatif (overflow sur `long`), le cooldown ne se déclenchait jamais — remplacé par `-attackIntervalTicks` |
| La flèche de la tourelle ne partait jamais (figée sur place) | elle apparaissait au centre du bloc de la tourelle, un cube plein — `AbstractArrow#tick` fige toute flèche dont la position de spawn est déjà dans la géométrie solide du bloc sous elle ; origine décalée de 0.6 bloc devant la face avant |
| Rotation de la roue des tours impossible | touche par défaut `T`, déjà prise par le chat vanilla (`key.chat`) — changée en `G` |
| La tour tirait à l'opposé de la range affichée à la pose | le cône utilisait `Direction.toYRot()`, convention différente de celle du blockstate posé |
| Est/Ouest inversés dans l'aperçu de rotation (après le correctif précédent) | les valeurs `y` du blockstate, correctes pour Minecraft, ne le sont pas pour `Axis.YP.rotationDegrees(...)` (rotation main-droite JOML, sens inverse avec les axes de Minecraft) — vérifié par calcul, Est et Ouest inversés dans `facingYRot()` |
| Le compteur `Ennemis : X/Y` ne se remettait pas à 0 en repassant en Construction | `PhaseTransitions.enterBuild()` oubliait de remettre `WAVE_ENEMIES_KILLED` à 0 |
| `Ennemis : X/10` restait bloqué sur la valeur par défaut avant la première fin de vague | `WAVE_ENEMIES_TOTAL` ne se recalculait qu'aux transitions de phase — recalculé désormais aussi à la pose/casse/reconfiguration d'un spawner |
| `StackOverflowError` au chargement/à la pose d'un spawner | le recalcul ci-dessus, appelé directement depuis `setLevel()`, récursait via `getBlockEntity` (appelé avant l'insertion du block entity dans le chunk) — différé via `serverLevel.getServer().execute(...)` |
| Les monstres montaient sur les tours (Spike Blockade, Harpoon Turret) et continuaient leur chemin par-dessus | hitbox par défaut = cube plein de 1 bloc, sautable par n'importe quel monstre — `getCollisionShape`/`getShape` surchargés dans les deux blocs pour renvoyer une boîte de 1,5 bloc de haut (même principe que les murs/barrières vanilla) |

### Le mod ne démarrait pas du tout sur un serveur dédié (2026-08-30)

Premier déploiement du mod sur le vrai serveur dédié du joueur (homelab, NeoForge 26.1.2.100) :
le serveur refusait de démarrer, avec

```
Dungeon Defenders (dungeon_defenders) has failed to load correctly
java.lang.NoClassDefFoundError: net/minecraft/client/gui/screens/Screen
```

dès `ModLoader.constructMods` — donc avant tout enregistrement, mod totalement inutilisable en
multijoueur (le solo, lui, n'a jamais rien montré : le client embarque les deux côtés).

| Problème | Correction |
|---|---|
| `TavernCrystalBlock.useWithoutItem` ouvrait `MapSelectionScreen` via `Minecraft.getInstance().setScreen(...)` dans une branche `if (level.isClientSide())` | la branche ne s'exécutait jamais côté serveur, mais la classe la **nommait** : charger `TavernCrystalBlock` (ce que fait `ModBlocks`, donc `DungeonDefendersMod`) force la JVM à résoudre `MapSelectionScreen` → `Screen`, absent d'un serveur dédié. Remplacé par un paquet clientbound `OpenMapSelectionPayload`, dont le handler vit dans `DungeonDefendersModClient` — même patron que `GameOverPayload` |

La règle générale qui en découle (« ne jamais *nommer* une classe cliente dans une classe
chargée par le serveur ») et les deux bons patrons pour ouvrir un écran depuis un bloc sont
décrits dans
[01-architecture.md](01-architecture.md#la-règle-clientserveur--nommer-une-classe-cliente-suffit-à-casser-un-serveur-dédié).

Ni le compilateur ni `./gradlew runServer` n'attrapent ce genre de bug : l'environnement de dev
contient les classes des deux côtés. D'où `tools/verifier-dist.py`, qui analyse le *jar produit*
et refait le raisonnement de la JVM d'un serveur dédié — voir
[06-a-tester.md](06-a-tester.md#le-mod-sur-un-serveur-dédié). Passé sur la version d'avant
correction, il retrouve bien la chaîne exacte du crash
(`DungeonDefendersMod → ModBlocks → TavernCrystalBlock → Screen`) ; sur la version corrigée, le
graphe serveur est propre.

## Ce qui reste


- ~~**Entités de la taverne dupliquées (signalé le 2026-11-28)**~~ : corrigé le jour même par `ZoneReset` (voir
  [02-gameplay.md](02-gameplay.md#les-entités-aussi-sont-remises-à-zéro--clearzone)), pour la taverne et les maps. À
  confirmer en jeu.

### Pas de texture dédiée

`models/block/eternia_crystal.json` pointe sur `minecraft:block/diamond_block`. Le bloc est
donc visible et cohérent, mais ressemble à un bloc de diamant. Il faut créer
`textures/block/eternia_crystal.png` et mettre à jour le modèle — idéalement un modèle de
cristal, pas un cube plein, puisque la hitbox fait déjà 3 blocs de haut.

Même situation pour `models/block/spike_blockade.json`, qui pointe sur
`minecraft:block/dripstone_block` en attendant `textures/block/spike_blockade.png`. Même
situation encore pour `models/block/mana_chest.json`, qui pointe sur
`minecraft:block/barrel_top`.

### Les coffres ne réapparaissent pas en jeu — cause probable corrigée (2026-11-10), à confirmer en jeu

Signalé en testant en jeu (2026-08-26). Relu en détail (`ManaChestBlock#respawnAll`,
`PhaseTransitions#enterBuild`/`resetGameState`, `ModAttachments.ACTIVE_MANA_CHESTS`) sans
trouver de bug : les deux points d'entrée en Construction appellent bien `respawnAll`, le
registre suit le même patron qu'`ACTIVE_SPAWNERS` (fonctionnel, confirmé en jeu), et le
changement de blockstate utilise le mécanisme vanilla standard. Pas corrigé faute d'avoir
trouvé la vraie cause — détail dans
[02-gameplay.md](02-gameplay.md#disparition-et-réapparition-visuelles--manachestblockopened-respawnall).

**Piste sérieuse, non vérifiée (2026-09-29)** : le registre `ACTIVE_SPAWNERS`, présenté plus haut
comme « fonctionnel », avait en fait un bug, trouvé grâce à un gametest pendant la migration
data-driven des ennemis (voir « Registre des spawners actifs » plus bas). Quand un block entity
en remplace un autre à la même position, `LevelChunk#setBlockEntity` enregistre le nouveau puis
appelle `setRemoved()` sur l'ancien, qui retirait la position du registre. `ManaChestBlockEntity`
suit exactement le même patron avec `ACTIVE_MANA_CHESTS` : un coffre ainsi retiré du registre
serait ignoré par `respawnAll`, ce qui correspondrait au symptôme.

**Corrigé le 2026-11-10** (`fix/registre-coffres-mana`) : `ManaChestBlockEntity#setRemoved` ne
retire plus la position tout de suite ; le retrait est différé et n'a lieu que s'il n'y a plus
de coffre à cette position. Le gametest `mana_chest_respawn` reproduit le remplacement d'un block
entity par un autre : il échouait avant le correctif (coffre sorti du registre) et passe depuis.
**Ce qui reste incertain** : que ce remplacement soit bien ce qui se produisait en jeu le
2026-08-26. À confirmer avec la checklist de [06-a-tester.md](06-a-tester.md).
À retester avec un scénario précis (un seul coffre, harnais de test du spawner pour changer de
phase manuellement) pour resserrer le diagnostic la prochaine fois.

### Le coffre ne fait pas tomber l'excédent de mana au sol

Demandé le 2026-08-26 : si le mana du joueur est déjà proche du maximum à l'ouverture, la
partie qui dépasserait 100 devrait tomber au sol sous forme ramassable plutôt que d'être
perdue — actuellement `tryOpen` plafonne juste au maximum (`Math.min(MAX_MANA, ...)`) sans
rien faire du surplus. Pas implémenté : dépend probablement de `ManaCrystalEntity`
(`feature/mana-crystals`, PR #12, pas encore mergée dans cette branche) pour représenter le
mana qui tombe — même dépendance déjà notée plus haut pour la distribution d'armes. À reprendre
une fois #12 mergée.

### Le coffre de mana ne distribue pas encore d'armes

Décidé avec le joueur : construit maintenant pour le mana uniquement (déjà utile tel quel),
les armes suivront une fois qu'il y en aura à distribuer (feuille "Armes" du plan Excel,
actuellement vide — rien à distribuer). `ManaChestBlockEntity` n'a pour l'instant qu'un seul
champ configurable (`manaAmount`) ; ajouter des armes demandera probablement une vraie liste
de loot façon `SpawnerBlockEntity.SpawnEntry`, pas juste un champ de plus.

### Le mana du coffre est donné directement, pas sous forme de cristal ramassable

`ManaChestBlockEntity#tryOpen` fait directement `player.setData(ModAttachments.MANA, ...)` —
contrairement au mana des monstres tués, qui tombe sous forme de `ManaCrystalEntity` ramassable
au sol (voir `feature/mana-crystals`, PR #12). Décidé avec le joueur (2026-08-24) : à revoir
une fois la PR #12 mergée dans `main` — `ManaChestBlock` pourrait alors faire tomber un ou
plusieurs cristaux au lieu de donner le mana instantanément au clic, pour rester cohérent avec
le reste du système de mana. Pas fait maintenant : `ManaChestBlock` a été développé sur une
branche partie de `main`, qui ne contient pas encore `ManaCrystalEntity`.

### Le mana n'a pas encore de vraie capacité/sort qui le consomme

Le mana a désormais une vraie utilité (coût de pose des tours, voir "Ce qui est implémenté" et
[02-gameplay.md](02-gameplay.md#le-mana-du-joueur)) et remonte via les cristaux lâchés par les
monstres (voir "Les cristaux de mana" plus bas, `ManaCrystalEntity`) — **pas de régénération
passive dans le temps**, décidé avec le joueur, uniquement via les cristaux. `ManaTestWandItem`
(retire 10 de mana au clic droit) reste un harnais de test au même titre que le clic droit sur
le cristal, maintenant redondant avec la vraie dépense (pose d'une tour) mais gardé pour tester
rapidement sans avoir à poser quoi que ce soit. Aucun sort/capacité de joueur ne consomme
encore de mana (les emplacements de compétences sont toujours inertes, voir plus bas).

### Les cristaux de mana (drop des monstres, `ManaCrystalEntity`)

Décidé avec le joueur, comme le vrai Dungeon Defenders : chaque monstre tué (toute phase, pas
seulement Combat) lâche un cristal de mana, ramassé en marchant dessus — jamais un item
d'inventaire. Premier vrai `Entity` custom du mod (`extends ExperienceOrb`, réutilise sa
physique/magnétisme/fusion, réécrit seulement `playerTouch` pour donner du mana au lieu d'XP).
Un seul palier pour l'instant (`ManaCrystalType.SMALL`, 5 mana), le joueur en prévoit au moins
6 à terme (couleurs/valeurs différentes) — pas encore construit, juste la structure prête
(enum extensible). Les cristaux dans des coffres entre les vagues sont **explicitement hors
scope** pour l'instant (reporté par le joueur).

**Limite assumée** : le rendu réutilise tel quel le renderer vanilla de l'orbe d'XP — le
cristal de mana a donc l'air d'une orbe d'XP verte/jaune, pas de couleur "mana" (bleue) dédiée.
Les vraies orbes d'XP vanilla sont désactivées pour tout `Monster` du mod
(`ModEvents.onExperienceDrop`, annule `LivingExperienceDropEvent`) — nécessaire pour éviter
qu'une vraie orbe d'XP fusionne avec un cristal de mana de même valeur (`ExperienceOrb` fusionne
les orbes proches en fonction de leur seule valeur numérique, pas de leur type réel), en plus
d'être thématiquement cohérent (ce mod a son propre système `experience`, sans rapport avec
l'XP vanilla).

Détail complet dans
[02-gameplay.md](02-gameplay.md#les-cristaux-de-mana--entitymanacrystalentityjava-initmanacrystaltypejava).

### Hotbar masquée sans remplacement (la faim, elle, est définitivement abandonnée)

`FOOD_LEVEL` est masqué et n'a plus vocation à être remplacé : décidé avec le joueur, ce mod
n'a pas de mécanique de faim du tout (`ModEvents.onPlayerTick` la maintient au maximum en
permanence). `HOTBAR` reste masquée sans équivalent custom pour l'instant : le joueur ne voit
plus l'objet qu'il a en main ni sa barre d'objets, et les touches 1-9/la molette ne
sélectionnent plus rien (voir "Ce qui est implémenté" plus haut) — en attendant le futur
système "un item par main" annoncé par le joueur (pas encore conçu ni implémenté), c'est une
vraie perte d'information en jeu, pas seulement esthétique — à garder en tête en testant (voir
[06-a-tester.md](06-a-tester.md)).

### Pas moyen de changer le nom du personnage

`character_name` est bien un champ distinct du pseudo Minecraft (voir
[02-gameplay.md](02-gameplay.md)), mais aucune commande ni écran ne permet de le modifier :
en pratique, il reste égal au pseudo Minecraft du joueur pour toujours, exactement comme si
l'attachment n'existait pas. L'intérêt de l'avoir séparé du compte ne se concrétise que le
jour où une interface de renommage est ajoutée.

### Le niveau n'a pas encore de bonus de statistique

Monter de niveau (voir "Ce qui est implémenté" plus haut) incrémente `ModAttachments.LEVEL` et
prévient le joueur par un message système, mais reste pour l'instant un pur compteur affiché —
aucun effet sur le mana max, la vie max, ou quoi que ce soit d'autre. Pas tranché avec le
joueur : à revoir une fois le reste de la progression (emplacements de compétences, sorts) plus
avancé.

### Les emplacements de compétences ne font rien

`AbilitySlotsOverlay` dessine 4 ronds vides : pas d'icône, pas de clic, pas de cooldown, pas
de coût en mana, pas de lien avec un vrai sort ou une vraie action de réparation (qui
n'existent pas non plus côté gameplay). C'est un pur placeholder visuel, en attendant les
images promises pour chaque slot et la logique derrière.

### Système de tours (catégories "Blockade" et "Turret" démarrées)

Discuté avec le joueur : les tours ne seront pas toutes construites sur le même patron —
il envisage au moins 5 catégories, chacune avec ses propres règles :

1. **Blocks passifs** et **corps à corps** — **unifiées en une seule catégorie de code,
   "Blockade"** (décision explicite du joueur) : bloquent le passage, avec un booléen optionnel
   pour infliger des dégâts au contact (et, depuis Bouncer Blockade, une force de repousse
   optionnelle en plus). **Roster complet pour l'Écuyer** : Spike Blockade, Bouncer Blockade,
   Slice N Dice Blockade (voir "Ce qui est implémenté" plus haut et
   [02-gameplay.md](02-gameplay.md#la-catégorie-blockade--blockentityabstractblockadeblockentityjava-tag-dungeon_defendersblockades)).
2. **Tours à distance** — catégorie de code **"Turret"**, **roster complet pour l'Écuyer** :
   Harpoon Turret, Bowling Ball Turret, Mortar Turret (voir "Ce qui est implémenté" plus haut et
   [02-gameplay.md](02-gameplay.md#le-harpoon-turret--blockharpoonturretblockjava)) : scanne et
   tire elle-même toute seule à chaque tick, dans un cône orienté (angle fixe) — ça, c'est
   toujours la tour qui agit, pas un `Goal` porté par un monstre. Un monstre peut en revanche
   désormais **l'attaquer** en dernier recours (voir "Système de priorité IA" plus bas). Ne
   bloque pas spécialement le passage plus qu'un bloc plein normal, mais ce n'est pas son rôle
   (posée en retrait).
3. **Auras et pièges non attaquables** — pas de PV, pas destructibles par les ennemis ; juste
   une durée ou un taux d'utilisation limité (charges).
4. **Pièges de sol** — un "sur-bloc" (pas un bloc plein) posé sur le sol, non attaquable —
   c'est en fait le mécanisme de l'ancien `SpikeTrapBlock` (dégâts via `stepOn`), retiré au
   profit du vrai Spike Blockade (catégorie 1) mais qui pourrait revenir sous cette catégorie
   plus tard, sous un autre nom du plan Excel (ex. une des trap de la Huntress).
5. D'autres catégories, pas encore réfléchies par le joueur.

**Architecture de code — base commune à toutes les catégories, pas juste Blockade** : le joueur
avait explicitement demandé d'établir une base de code pour "Blockade" avant même un second
exemple de cette catégorie précise. Avec le Harpoon Turret (catégorie sœur "Turret"), une
**vraie duplication entre catégories** est apparue pour de bon (PV, coût mana, persistance,
sync) — extraite maintenant, avec deux exemples concrets pour la constater plutôt que la
deviner :

- `block/entity/AbstractTowerBlockEntity.java` (nouveau) porte ce qui est commun à **toute**
  tour, Blockade ou Turret : PV (`maxHealth`), coût en mana à la pose (`manaCost`, consommé via
  `ModEvents.onTowerPlace`), persistance et sync client. `AbstractBlockadeBlockEntity` et
  `AbstractTurretBlockEntity` en héritent, et n'ajoutent que leur spécifique (dégâts de contact
  pour l'une, portée/cône/tir pour l'autre).
- **Les catégories 3 à 5 restent sans base de code pour l'instant** : chacune sera construite
  en autonomie d'abord (comme prévu à l'origine), sauf nouvelle décision explicite du joueur au
  moment de s'y attaquer — la généralisation systématique dès le départ n'est pas la règle,
  seulement le résultat d'une vraie duplication constatée (comme ici entre Blockade et Turret).

### Système de priorité IA (Block / Corps à corps / Cristal / Tourelle)

Discuté et tranché avec le joueur : au lieu d'une priorité figée en dur entre deux cibles
(Blockade puis cristal, comme avant), un vrai système à **paliers**, commun à toute cible
attaquable — y compris les tourelles, jusque-là totalement ignorées par l'IA :

1. **Block** (mur pur, pas de dégâts actifs) — priorité 10, la plus haute.
2. **Corps à corps** — priorité 20. **Pas une nouvelle catégorie de bloc** : c'est exactement
   `dealsContactDamage=true`, déjà utilisé par Spike Blockade (dégâts périodiques dans un
   petit rayon, sa propre cadence) — confirmé avec le joueur en comparant à des tours comme
   Slice N Dice/Bouncer de son plan Excel, qui suivent le même principe.
3. **Cristal d'Eternia** — priorité 30.
4. **Tourelle** — priorité 40, la plus basse : un monstre de mêlée ne s'y attaque qu'en tout
   dernier recours, si rien de plus prioritaire n'est à portée. Nouveau comportement, jamais
   possible avant (les tourelles étaient ignorées).

Indices **espacés** (10/20/30/40, pas 1/2/3/4), sur demande du joueur, pour laisser de la place
à un futur mécanisme de provocation ou un nouveau type de tour sans décaler les valeurs
existantes.

**Architecture, décidée avec le joueur** : un seul `Goal` compare toutes les cibles à portée
selon ce chiffre, plutôt que d'empiler une classe par palier (l'approche initiale, celle
utilisée par les anciens `AttackBlockadeGoal`/`AttackEterniaCrystalGoal`, tous les deux
**supprimés**) :

- `block/entity/AiAttackTarget.java` (nouvelle interface) : contrat `getAiPriority()` +
  `damage(int)`, implémenté par `AbstractTowerBlockEntity` (donc Blockade et Turret) **et**
  indépendamment par `EterniaCrystalBlockEntity` (aucun lien de code avec les tours, mais le
  même contrat).
- `entity/ai/AttackPriorityTargetGoal.java` (nouveau, remplace les deux goals supprimés) :
  réimplémente la recherche de `MoveToBlockGoal` en **une passe par palier** (10 puis 20 puis
  30 puis 40) — le premier palier qui trouve une cible dans sa propre portée gagne, même si un
  palier suivant a une cible plus proche. Plus besoin du tag `dungeon_defenders:blockades`
  (supprimé avec `init/ModBlockTags.java`) : le filtre se fait directement sur l'interface,
  générique à toute catégorie présente ou future.
- `ModEvents.onMonsterSpawn` : les monstres non-archers reçoivent désormais un seul goal
  (`AttackPriorityTargetGoal`) au lieu de deux. Les archers sont inchangés
  (`RangedAttackEterniaCrystalGoal`, ignorent toujours Blockade/Turret).

Détail complet dans
[02-gameplay.md](02-gameplay.md#le-goal-de-mêlée-unifié--entityaiattackprioritytargetgoaljava-blockentityaiattacktargetjava).

**Reste à faire** : équilibrage réel des coûts en mana (30/50, valeurs de test, pas
réfléchies — le remboursement à la casse existe désormais, voir "Les cristaux de mana" plus
bas), indicateur visuel de PV restants (Blockade et Turret), pas de "block" pur concret pour
exercer le palier 10 (la logique le supporte, aucune tour ne l'utilise encore). Et bien sûr,
les catégories 3 à 5 n'ont aucune implémentation.

**Comment on pose les tours, décidé avec le joueur** : dans le vrai Dungeon Defenders, les
tours ne se posent pas depuis l'inventaire (la liste dépend du héros choisi) — une **roue
radiale** a donc été construite (`TowerWheelScreen`, touche dédiée), avec un mode pose en deux
étapes (viser puis orienter) affichant un hologramme (vert/rouge selon validité) et une zone de
portée (cercle ou cône) générique (voir "Ce qui est implémenté" plus haut et
[02-gameplay.md](02-gameplay.md#la-roue-de-sélection-des-tours-et-la-pose--clientguiscreentowerwheelscreenjava)
pour le détail complet). **Pas de filtrage par héros** pour l'instant (ce système n'existe pas
encore) — la roue liste toutes les tours, prête à être filtrée plus tard.

Décidé également : **la roue est l'unique façon de poser une tour**, toute catégorie confondue.
Le `BlockItem` classique a été neutralisé (`TowerBlockItem#useOn` ne fait plus rien, retiré de
l'onglet créatif) — plus de pose alternative, ni depuis l'inventaire créatif ni depuis un item
récupéré en jeu. Et **les tours ne se posent qu'en phase Construction** :
`ModEvents.onTowerPlace` (renommé depuis `onBlockadePlace`, généralisé à `AbstractTowerBlockEntity`
— point critique : sans ce renommage, un Harpoon Turret aurait échappé à la vérification de
mana/phase, "Turret" étant une catégorie sœur de "Blockade", pas descendante) refuse toute pose
hors de cette phase (message dédié, restauration du bloc précédent, même mécanisme que pour un
mana insuffisant) — vérifié une seconde fois côté client (la roue elle-même refuse de s'ouvrir
en Combat) pour éviter de faire tout le mode pose avant un refus final, mais le serveur reste
la seule autorité réelle.

### Convergence longue distance vers le cristal (`SeekEterniaCrystalGoal`)

Discuté avec le joueur (2026-09-12), en préparation du test de la première vraie map : le
système de priorité ci-dessus (`AttackPriorityTargetGoal`/`RangedAttackEterniaCrystalGoal`) ne
s'active que si une cible existe déjà dans un rayon **local et court** (16 blocs pour le
cristal, 8 pour les tours, tous deux calqués sur `MoveToBlockGoal`, qui ne cherche jamais plus
loin). Tant qu'un monstre spawné loin n'est pas par hasard entré dans ce rayon, il retombe sur
l'errance aléatoire vanilla — sur une map de 63 blocs de large comme le Sanctuaire en Ruines, ça
pouvait ne jamais converger.

Demande exacte du joueur : peu importe la distance, le monstre doit trouver un chemin vers le
cristal ; s'il croise une tour à portée sur son chemin, il la tape, puis reprend le cristal en
vue une fois la tour détruite. La deuxième moitié (tour sur le chemin) était déjà gratuite grâce
à la hiérarchie de priorité des `Goal` existants (`Flag.MOVE` partagé) — il manquait juste le
"trouve un chemin peu importe la distance" en amont.

Ajouté :

- `ModAttachments.CRYSTAL_POS` : position réelle du cristal, posée/retirée par
  `EterniaCrystalBlockEntity#setLevel`/`#setRemoved` (même patron qu'`ACTIVE_SPAWNERS`) — évite
  de re-chercher le cristal par une recherche en spirale à chaque monstre.
- `entity/ai/SeekEterniaCrystalGoal.java` : navigue vers cette position via le vrai pathfinder
  Minecraft, sans aucune limite de distance dans `canUse()`, à une priorité plus basse que les
  goals de palier existants — dès qu'une cible locale existe, ceux-ci reprennent la main sur le
  déplacement (même `Flag.MOVE`) ; une fois détruite/hors de portée, ce goal redevient seul
  éligible et reprend naturellement la direction du cristal.
- `ModEvents.onMonsterSpawn` relève aussi l'attribut vanilla `FOLLOW_RANGE` du monstre à 128
  blocs : c'est ce même attribut qui borne la recherche de chemin du pathfinder vanilla, pas
  seulement la détection de cible — sans ce relèvement, la valeur par défaut d'un zombie (35
  blocs) ne suffirait déjà plus à calculer un chemin jusqu'au bout d'une grande map.

Détail complet dans
[02-gameplay.md](02-gameplay.md#le-goal-de-longue-distance--entityaiseeketerniacrystalgoaljava-modattachmentscrystal_pos).
Jamais testé en jeu (aucune map assez grande n'a encore tourné avec des monstres vivants) — voir
[06-a-tester.md](06-a-tester.md).

**Limite connue, assumée pour l'instant** : si le cristal est totalement inaccessible (chemin
scellé sans issue), le pathfinder échoue silencieusement et le monstre retombe sur l'errance
vanilla jusqu'au prochain essai (toutes les 40 ticks) — pas de comportement de secours du genre
"attendre" ou "creuser". Pas un problème en pratique tant qu'une map garde au moins un chemin
ouvert vers le cristal en permanence, ce qui est déjà une contrainte de conception des maps.

### La partie se termine, mais sans conclusion visuelle complète

Victoire et défaite existent maintenant (voir "Ce qui est implémenté" plus haut et
[02-gameplay.md](02-gameplay.md#victoire-et-défaite--phasetransitionsonvictoryondefeat)), et
depuis `GameOverScreen` (voir "Ce qui est implémenté" plus haut), plus seulement via un message
système — mais il reste des trous :

- Le Cristal d'Eternia détruit à la défaite **n'est pas replacé automatiquement** —
  `resetGameState` remet les compteurs à zéro, mais le bloc reste absent tant que personne
  n'en repose un à la main. Ça fait partie de la future remise à neuf d'une map (structure
  reposée, tours retirées, PV du cristal restaurés), pas de ce morceau. Cliquer "Rejouer" sur
  `GameOverScreen` ne le corrige pas non plus — voir la note dans sa propre entrée.
- `Échap` ferme `GameOverScreen` sans rien faire, et rien n'empêche de continuer à jouer sur la
  vague 1 fraîchement réinitialisée sans avoir cliqué un bouton — le nouvel écran atténue la
  confusion "partie terminée vs. pause entre deux vagues" (bien plus visible qu'un message
  système), sans l'éliminer complètement.

Le registre `ModAttachments.ACTIVE_SPAWNERS` ne reflète que les spawners **actuellement
chargés** — fiable en test (le joueur est toujours à proximité), mais deviendra pleinement
correct seulement une fois qu'un système force-chargera toute la zone de jeu pendant une
partie (voir "Système de maps/structures" ci-dessous) plutôt que de compter sur le chargement
naturel autour du joueur.

### Système de maps/structures (démarré : monde vide, taverne, choix de map/difficulté, mécanisme de chargement avec placeholder — les vraies structures restent à faire)

Plan affiné au fil de plusieurs échanges avec le joueur, pas encore tout codé :

- Une map est une **structure** Minecraft (`.nbt`, comme un bloc de structure vanilla)
  construite en créatif — spawners déjà configurés inclus, puisque le format structure
  sauvegarde aussi les données NBT des block entities.
- **Une seule partie active à la fois** sur tout le monde/serveur (comme dans le vrai jeu) —
  pas plusieurs groupes qui jouent des maps différentes en parallèle. Confirmé explicitement :
  ça correspond déjà à ce qui est construit (`GAME_PHASE`, `CURRENT_WAVE`,
  `WAVE_ENEMIES_TOTAL/KILLED`, `COMBAT_SESSION` sont tous des états de la `Level` entière, pas
  par joueur/groupe).
- Conséquence directe : **toutes les maps partagent la même coordonnée fixe** plutôt que
  d'avoir chacune la leur (pas besoin d'une grille de coordonnées puisqu'il n'y en a jamais
  deux en même temps). Au choix d'une map dans `MapSelectionScreen` : téléporter les joueurs à
  cette coordonnée, poser la structure de la map choisie, avec une transition (fondu/écran de
  chargement) **fabriquée par le mod** plutôt qu'un vrai changement de dimension — choisi pour
  éviter un temps de chargement de dimension trop long. Au départ (retour à la taverne, fin de
  partie) : effacer toute la zone occupée (remplacer par de l'air) avant la prochaine map.
- Pas de dégât de terrain en jeu (confirmé par le joueur) : au sein d'une **même visite** d'une
  map, sa structure n'a besoin d'être posée **qu'une seule fois**, pas reposée à chaque
  tentative de vague. Ce qui doit se réinitialiser entre deux tentatives, ce sont les **tours
  posées par le joueur** (à retirer — prévoir un registre de tours similaire à
  `ACTIVE_SPAWNERS` quand elles existeront) et les **PV du cristal** (à remettre au max), pas
  la structure elle-même.
- Toute la zone active serait **force-chargée** (chunk tickets, indépendants de la position du
  joueur) tant qu'un joueur y est, relâchée au retour à la taverne — nécessaire parce que
  Minecraft ne charge/tick normalement que les chunks proches d'un joueur, ce qui ne suffit
  pas pour une arène fixe où plusieurs spawners peuvent être loin les uns des autres (voir
  plus haut, `ACTIVE_SPAWNERS`). Comme une seule map est active à la fois, au maximum une
  seule zone (plus la taverne) est force-chargée simultanément.
- **La taverne suit le même principe que les maps**, à un détail près : chaque **nouvelle
  visite** (choisir une map, quitter puis revenir à la taverne, etc.) repose sa structure
  depuis le fichier — jamais construite une fois pour toutes. Pour la taverne, "chaque visite"
  se traduit par "à chaque chargement du monde" (voir `TavernSpawn.java`), puisque c'est
  l'endroit où le serveur place systématiquement les joueurs par défaut. Sans ce
  rechargement, mettre à jour la structure de la taverne (ou d'une map) dans une future
  version du mod resterait invisible sur une sauvegarde existante — le joueur garderait la
  version posée lors de sa toute première visite, rien ne la reposant ensuite.

**Décidé avec le joueur (2026-08-31) sur les zones de pose de tours** : plutôt qu'une liste
blanche (« on ne peut poser que dans les zones marquées », comme le jeu de référence), ce sera
une **liste noire** — le joueur peut poser partout **sauf** dans les zones que le créateur de
map marque comme interdites. Raison donnée : c'est plus ouvert à la créativité du joueur, et si
le mappeur oublie un endroit, le pire cas est une pose autorisée en trop, pas un endroit
injouable. Rien de codé, voir le backlog dans
[07-idees-et-backlog.md](07-idees-et-backlog.md).

**Fait** :
- Monde vide + point de spawn fixe, reposé à chaque chargement du monde plutôt qu'une seule
  fois — voir plus haut.
- Le **chargement de la structure de la taverne** (`TavernSpawn#placeTavern`, 2026-08-31) : le
  mécanisme complet (lecture du `.nbt`, nettoyage de zone dimensionné sur la structure, marqueur
  d'arrivée non consommé, repli si le fichier manque). Voir "Ce qui est implémenté" plus haut.
  **Le fichier lui-même est livré depuis le 2026-09-11** (`data/dungeon_defenders/structure/tavern.nbt`,
  premier jet du joueur : 40×12×35, 16 800 blocs, cristal de la taverne + support de mannequin +
  spawn joueur + décor). Reçu via `map-handoff/`, vérifié avant intégration (un seul de chacun
  des trois blocs fonctionnels, `DataVersion` cohérent). Premier vrai test en jeu (même jour) :
  **corrigé** — un joueur qui rejoint le monde pour la toute première fois n'atterrissait pas au
  marqueur `player_spawn`, seulement au centre par défaut ; les téléports explicites (mort,
  `/dd_leave`, retour de map) le respectaient déjà correctement, ce qui a permis d'isoler le
  problème au tout premier placement uniquement. `setRespawnData` (mis à jour à chaque
  chargement du monde) ne suffit visiblement pas pour ce cas précis — particularité vanilla non
  comprise en profondeur, contournée plutôt que corrigée à la racine : `ModEvents.onPlayerLoggedIn`
  téléporte explicitement tout joueur qui se connecte sans avoir encore ce drapeau
  (`ModAttachments.FIRST_SPAWN_HANDLED`, persistant, posé une seule fois par joueur).
- L'écran de choix de map/difficulté dans la taverne (`TavernCrystalBlock`/
  `MapSelectionScreen`, voir plus haut et
  [02-gameplay.md](02-gameplay.md#la-taverne--choix-de-map-et-difficulté)) — la difficulté
  choisie s'applique réellement.
- Le **mécanisme** de chargement de map (`MapInstance.java`) : un emplacement partagé
  (`MAP_POS`, une seule map active à la fois), sa vraie structure `.nbt` chargée au clic sur
  "Jouer" (`startGame`/`placeMap`, depuis le 2026-09-02, même mécanisme que `TavernSpawn`), tout
  le monde téléporté ensemble. Retour à la taverne via la commande `/dd_leave`
  (`returnToTavern`), aussi accessible comme lien cliquable dans les messages de victoire/défaite
  (voir "Ce qui est implémenté" plus haut). **Corrigé (2026-09-06, même incident que
  `TavernSpawn`)** : le repli sur l'arène placeholder (aucune structure trouvée) nettoyait la
  zone avant de poser son sol, effaçant une map en cours de construction à la main à `MAP_POS`
  au clic suivant sur "Jouer" (même la sienne, ou celle d'une autre map elle aussi sans
  structure — même emplacement partagé). Le repli ne nettoie plus jamais rien désormais.
  Voir [02-gameplay.md](02-gameplay.md#la-map-active--mapinstancejava). **Corrigé (2026-09-12,
  retour en jeu)** : le nombre d'ennemis prévu (`WAVE_ENEMIES_TOTAL`, affiché au HUD) restait
  bloqué à 0 sur une map fraîchement posée, ce qui empêchait aussi la vague de jamais se
  terminer (la garde `total > 0 && killed >= total` d'`ModEvents.onMonsterDeath` ne se
  déclenchait donc jamais). Cause identifiée avec certitude : `MapInstance#startGame` appelle
  `PhaseTransitions.startNewGame` (qui recalcule ce total) **avant** `placeMap`, donc avec les
  spawners de la partie précédente (ou aucun, sur une toute première partie) — jamais ceux
  qu'on vient de poser. `SpawnerBlockEntity#setLevel` déclenche bien son propre recalcul
  différé au tick suivant (pour éviter la réentrance décrite plus bas), mais ça ne suffisait
  visiblement pas à corriger le total pour un spawner posé par une structure — pas identifié
  avec certitude pourquoi ce cas précis diffère d'un rechargement de chunk normal, contourné
  plutôt que compris en profondeur (même limite que le premier spawn de la taverne, voir plus
  haut). Fixé en ajoutant un recalcul explicite et synchrone juste après `placeMap`, à un point
  où tous les spawners de la structure sont garantis posés avec leur configuration réelle.
  **Vraie cause trouvée le 2026-09-29** (voir « Registre des spawners actifs » plus bas) : ce
  recalcul seul ne pouvait pas suffire, le spawner posé par la structure ayant été retiré du
  registre `ACTIVE_SPAWNERS` au moment même où il remplaçait l'ancien block entity.
- Le **mécanisme** du bloc de spawn joueur (`PLAYER_SPAWN`,
  `findAndConsumeSpawnMarker`, voir "Ce qui est implémenté" plus haut) : prêt à remplacer le
  repli sur `MAP_POS` dès qu'une vraie structure en pose un, mais rien à trouver tant que
  `buildPlaceholderArena()` ne pose qu'un sol générique.

**Reste à faire** : la taverne a désormais un premier jet réel (voir plus haut, 2026-09-11) ;
les maps, elles, n'ont encore que du contenu généré hors du jeu (`test_arena`, `ruins_sanctuary`)
comme galop d'essai, pas de vraie map de campagne construite par le joueur. Puis l'aperçu des
maps capturé en jeu (phase 2), et la réinitialisation tours/PV du cristal entre deux tentatives ;
une bordure/barrière anti-chute dans le vide en
dehors des zones bâties ; les métadonnées par map (nombre de vagues, multiplicateur de
difficulté — `MAX_WAVE` est encore global). Le point de sortie, lui, est réglé autrement que
prévu : par le bouton « Abandonner le niveau » du menu pause plutôt qu'un bloc à poser (voir
"Ce qui est implémenté"). C'est
aussi le prérequis pour que le verrou créatif du GUI de config du spawner (voir plus haut) ait
vraiment son plein effet : tant que ce système n'est pas fini, rien n'empêche techniquement de
construire et tester une map "à la main" en créatif.

### Le GUI du spawner ne choisit que parmi une liste fermée d'ennemis (les JSON d'ennemis)

`SpawnerConfigScreen` (voir [02-gameplay.md](02-gameplay.md)) permet maintenant d'ajouter et
retirer des lignes de composition librement, et de cycler le type de chaque ligne — mais
uniquement parmi les ennemis data-driven chargés (`zombie`, `skeleton` pour l'instant ; l'enum
`SpawnableEnemy` jusqu'au 2026-09-29), pas n'importe quel mob du jeu. La feuille "Idées" du plan Excel du joueur
prévoyait à l'origine des **slots d'œufs** pour choisir librement n'importe quel type de mob.
Choix assumé ici : une liste fermée plutôt qu'un `EntityType<?>` arbitraire, parce qu'il
n'existe pas de tag vanilla générique "tout ce qui est hostile" dans cette version de
Minecraft (vérifié) — il faudrait de toute façon une forme de liste blanche pour éviter
qu'un joueur puisse faire spawn n'importe quelle entité (villageois, boss, etc.) depuis ce
GUI. Ajouter un ennemi au jeu et le rendre choisissable ici se résume désormais à un fichier
JSON (voir [data-driven/ennemis.md](data-driven/ennemis.md)) — la liste reste fermée (seuls les
ennemis déclarés), mais n'importe quel pack peut l'étendre sans code.

Le seuil de déclenchement (`SPAWN_THRESHOLD = 20`) reste une constante globale non exposée
dans le GUI, comme décidé avec le joueur (son effet se règle déjà via l'intervalle et le
nombre de base, l'exposer en plus aurait été redondant).

### `game_phase` stocke un ordinal d'enum, pas un nom stable

`ModAttachments.GAME_PHASE` sérialise `GamePhase.ordinal()` (0 pour `BUILD`, 1 pour
`COMBAT`). Si l'ordre des constantes de `GamePhase` change un jour (insertion d'une phase
avant `COMBAT`, par exemple), les sauvegardes existantes se retrouveront avec la mauvaise
phase au chargement. Pas un problème tant qu'on ajoute des valeurs à la fin de l'enum, mais à
garder en tête — voir [02-gameplay.md](02-gameplay.md#la-phase-de-la-partie--clientguiphaseoverlayjava).

### Le HUD du mana, de la vie et de l'expérience n'a toujours pas de vraie texture

`ManaOverlay`/`HealthOverlay` (via `DiamondGauge`) et `ExperienceOverlay` dessinent des formes
en couleurs plates (`guiGraphics.fill` empilés), sans texture ni alignement avec le reste du
HUD (hotbar, XP, faim…). Le passage de rectangles à losanges (`DiamondGauge`) est une première
étape pour se rapprocher du jeu de référence (*Dungeon Defenders* original, voir
[02-gameplay.md](02-gameplay.md#le-groupe-bas-gauche--mana-vie-expérience)) au niveau de la
**forme**, mais ça reste un placeholder assumé côté **matière** : pas de sprite, pas de cadre
métallique, pas d'icône. Ils sont aussi positionnés en `registerAboveAll` à des coordonnées
fixes (bas gauche, via les constantes de `HudLayout`), sans tenir compte de
`Gui.leftHeight`/`rightHeight` comme le fait le HUD vanilla pour empiler les barres sans se
chevaucher.

### Gametests : deux premiers, tous deux sur de la logique pure

`./gradlew runGameTestServer` (voir [03-build-et-lancement.md](03-build-et-lancement.md))
exécute maintenant deux tests (`gametest/DungeonDefendersGameTests.java`) — vérifiés
réellement en lançant la commande, pas seulement compilés :

- `eternia_crystal_damage` : le cristal démarre à `Config.DEFAULT_HEALTH` PV, encaisse
  correctement les dégâts, et le bloc disparaît à 0 PV.
- `phase_transitions` : `PhaseTransitions.enterCombat`/`enterBuild` mettent bien à jour
  `GAME_PHASE`, et `enterBuild` remet `WAVE_ENEMIES_KILLED` à 0 (la régression corrigée le
  2026-08-23).

L'API de gametest vanilla a été entièrement refondue dans cette version (système de
"fonctions" de test enregistrées dans un registre `BuiltInRegistries.TEST_FUNCTION` bootstrapé
une seule fois au chargement du jeu, bien avant qu'un mod ait la main — pas de point
d'accroche exploitable) : `ModGameTestInstance` (dans le même package) contourne ce problème
en gardant sa propre table nom → fonction plutôt que de dépendre de ce registre, et s'enregistre
directement en code via `RegisterGameTestsEvent#registerTest` (NeoForge), sans passer par du
JSON de datapack. Structure de test partagée par les deux :
`data/dungeon_defenders/structure/gametest/empty.nbt`, un gabarit 3×3×3 sans le moindre bloc
(les deux tests posent/lisent leurs blocs eux-mêmes, pas besoin de décor).

Volontairement limité à de la logique déterministe et synchrone (pas de mob, pas de minuteur,
pas plusieurs ticks à attendre) : les scénarios les plus simples à rendre fiables. D'autres
tests (dégâts de contact d'une Blockade, tir d'une Turret, spawn effectif d'un monstre...)
demanderaient de gérer le temps qui passe et l'IA, plus sujets aux faux négatifs — pas
tentés pour l'instant.

### Les loot tables de tours sont devenues du code mort... en survie seulement

Réglé indirectement par "Casser un bloc est désormais désactivé" (voir "Ce qui est implémenté"
plus haut) : `BreakBlockEvent` étant annulé avant que le bloc ne soit retiré, un joueur non
créatif ne peut plus jamais faire tomber `data/dungeon_defenders/loot_table/blocks/
spike_blockade.json`/`harpoon_turret.json` en cassant une tour. **Un joueur créatif le peut
toujours** — vérifié dans les sources décompilées
(`ServerPlayerGameMode#destroyBlock`/`destroyAndAck`) : même la casse instantanée créative
passe par `BreakBlockEvent` (`CommonHooks.fireBlockBreak`), donc par le même handler, qui
laisse simplement passer sans l'annuler quand `player.isCreative()` est vrai — la loot table
reste donc atteignable en créatif exactement comme avant. Sans conséquence (un item créatif
n'a pas d'importance), pas supprimé pour l'instant, juste un reliquat qui pourrait être nettoyé
plus tard.

### `MapSelectionScreen` a probablement le même bug de titre invisible que `GameOverScreen` avait

Trouvé en corrigeant `GameOverScreen` (2026-08-26, voir "Ce qui est implémenté" plus haut) :
`MapSelectionScreen.TEXT_COLOR = 0xFFFFFF` est écrit sans octet alpha explicite, donc
`0x00FFFFFF` en pratique — probablement invisible pour la même raison
(`GuiGraphicsExtractor#text` ignore tout texte à alpha 0). Pas vérifié ni corrigé ici (fichier
déjà mergé dans `main`, hors scope de cette branche/PR) — à confirmer en jeu et corriger
séparément si c'est bien le cas.

## Reliquats du template

| Fichier | Reliquat |
|---|---|
| `TEMPLATE_LICENSE.txt` | licence MIT du template lui-même (fichiers de gabarit NeoForge MDK), distincte de la licence du mod (`All Rights Reserved`) — conservée volontairement, c'est une vraie mention légale, pas du code mort |

~~`README.md` encore celui du MDK~~, ~~`Config.java` spec d'exemple jamais enregistrée~~,
~~`DungeonDefendersModClient` enregistrait un écran de config pour une config inexistante~~ et
~~`accesstransformer.cfg` élargissait 3 méthodes de `Display` inutilisées depuis le retrait du
code `TextDisplay`~~ — tous résolus le 2026-08-24 : `README.md` renseigné avec les vraies
métadonnées (renvoie vers `doc/`), `Config.java` a une vraie spec (`defaultHealth`,
`damagePerHit`, `searchRange`) enregistrée via `container.registerConfig` dans
`DungeonDefendersMod` (l'écran de config du client affiche donc maintenant du contenu réel), et
`accesstransformer.cfg` supprimé (confirmé inutilisé par recherche globale).

## Pistes prioritaires

1. Créer les textures et vrais modèles du cristal et du Spike Blockade.
2. ~~Renseigner le `README.md` avec les vraies métadonnées~~ — fait (2026-08-24).
3. ~~Externaliser les constantes de gameplay (`DEFAULT_HEALTH`, `DAMAGE_PER_HIT`,
   `SEARCH_RANGE`) dans `Config`, et enregistrer la spec~~ — fait (2026-08-24). `DIFFICULTY`
   (`GameDifficulty`) partage le même genre de constantes en dur ailleurs (`DifficultyScaling`)
   si une prochaine passe veut continuer dans cette direction.
4. Retirer le harnais de test du clic droit quand une autre source de dégâts existera.
5. Donner une vraie utilité au mana côté **sorts/capacités du joueur** (la pose de tours et le
   ramassage de cristaux existent déjà), retirer `ManaTestWandItem`/`ManaFillWandItem`, puis
   habiller
   `ManaOverlay`/`HealthOverlay`/`ExperienceOverlay` de vraies textures (sprites, cadre) une
   fois disponibles — la forme (losange) se rapproche déjà du jeu de référence, il manque la
   matière.
6. ~~Faim~~ tranché (2026-08-24) : pas de mécanique de faim du tout, définitivement masquée.
   Reste la hotbar : concevoir et implémenter le futur système "un item par main" annoncé par
   le joueur, pour remplacer les 9 emplacements masqués (touches 1-9/molette déjà neutralisées,
   voir "Ce qui est implémenté").
7. Définir un vrai système d'expérience/score/niveaux : comment `EXPERIENCE`, `SCORE` et
   `LEVEL` se nourrissent l'un l'autre (aujourd'hui trois compteurs indépendants, tous
   bloqués à leur valeur par défaut, comme le mana avant `ManaTestWandItem`).
8. ~~Définir le déroulement des vagues~~ — fait : vote "prêt" pour déclencher le Combat,
   `WAVE_ENEMIES_TOTAL` juste (registre des spawners actifs), retour automatique en `BUILD`
   dès que `WAVE_ENEMIES_KILLED` l'atteint, `CURRENT_WAVE` qui avance (plafonné à `MAX_WAVE`),
   et maintenant victoire (dernière vague nettoyée) / défaite (cristal détruit) — voir "Ce qui
   est implémenté" et
   [02-gameplay.md](02-gameplay.md#le-déroulement-dune-vague--initphasetransitionsjava-modeventsonmonsterdeath).
   ~~Un vrai écran de fin de partie~~ — fait aussi : `GameOverScreen` (voir "Ce qui est
   implémenté"). Reste ouvert : remettre en jeu le cristal détruit automatiquement — voir la
   section dédiée plus haut.
9. Donner un moyen de choisir/changer `ModAttachments.CHARACTER_NAME` (commande, écran de
   création de personnage...) — sans ça, il reste égal au pseudo Minecraft en permanence.
10. Une fois les images des 4 compétences fournies : les afficher dans `AbilitySlotsOverlay`
    (probablement via `blitSprite`, une texture par `SLOT_NAMES`), puis brancher le clic, un
    cooldown, et enfin le vrai effet de chaque compétence (soin, sorts, réparation de tour —
    aucun n'existe encore côté gameplay).
11. ~~Étendre `SpawnerConfigScreen`/`SpawnerConfigPayload` d'une composition figée à une vraie
    liste~~ — fait : liste dynamique (ajouter/retirer/cycler), voir
    [02-gameplay.md](02-gameplay.md#lécran-de-configuration--menu-network-clientguiscreenspawnerconfigscreenjava).
    Reste ouvert : gérer le défilement si la liste d'ennemis grandit au point de dépasser la
    hauteur de l'écran (non géré pour l'instant, deux ennemis seulement).
12. ~~Donner au squelette un vrai comportement d'archer~~ — fait :
    `RangedAttackEterniaCrystalGoal` (voir "Ce qui est implémenté" et
    [02-gameplay.md](02-gameplay.md#le-goal-à-distance--entityairangedattacketerniacrystalgoaljava)).
13. ~~Donner un moyen de choisir la difficulté au lancement de la map~~ — fait :
    `MapSelectionScreen` (voir "Ce qui est implémenté" et
    [02-gameplay.md](02-gameplay.md#la-taverne--choix-de-map-et-difficulté)).
14. ~~Ajouter une icône par type de monstre dans l'aperçu de composition du spawner~~ — fait
    (2026-08-24) : chaque ligne de détail affiche maintenant l'œuf d'invocation vanilla de
    l'ennemi (aujourd'hui le champ `icon` de son JSON), rendu via `ItemStackRenderState`/
    `ItemModelResolver` à côté du texte. **Jamais vu en jeu** (pas d'affichage possible dans cet
    environnement de dev) : taille (`ICON_SIZE`) et décalage (`ICON_GAP`) sont une première
    estimation à ajuster une fois testé — voir la checklist dédiée dans
    [06-a-tester.md](06-a-tester.md). Limite connue : contrairement au texte (`SEE_THROUGH`),
    l'icône est bloquée par les murs — pas d'équivalent "à travers les murs" pour le rendu
    d'item trouvé dans l'API de rendu de cette version.
15. Système de maps/structures : ~~monde vide + point de spawn fixe~~, ~~écran de choix de
    map/difficulté~~ et ~~mécanisme de chargement de map (placeholder)~~ faits (voir "Ce qui
    est implémenté"). Reste : la vraie structure de la taverne (remplacer la plateforme
    provisoire), au moins une vraie map avec sa vraie structure `.nbt` (remplacerait
    `MapInstance.buildPlaceholderArena()`), la réinitialisation tours/PV du cristal entre deux
    tentatives, le force-chargement pendant une partie, une bordure anti-chute dans le vide,
    un vrai point de sortie posé dans chaque map (plutôt que la commande de harnais
    `/dd_leave`). Voir la section dédiée dans "Ce qui reste" ci-dessus — c'est aussi ce qui
    rendra `ACTIVE_SPAWNERS` pleinement fiable (indépendant de la position du joueur).
16. ~~Coffre qui donne du mana entre les vagues~~ (feuille "Idées" du plan Excel) — fait
    (2026-08-24) : `ManaChestBlock`/`ManaChestBlockEntity`, meuble de map configurable,
    voir "Ce qui est implémenté". Reste : distribuer aussi des armes une fois qu'il y en aura
    à distribuer (feuille "Armes" du plan, vide pour l'instant).

- **`map_paths_alchimie_a` instable** (2026-11-30, 1 échec sur 4 passages) : un zombie de l'entrée ouest
  (spawner −42, 5, −31) reste à 4 blocs du cristal (−27, 4, −25), au pied de l'estrade, sans doute calé contre une
  bobine. **Corrigé** le même jour par l'Atelier (bobines écartées à ±5 du cristal dans `alchimie_a` et `_b`, deux
  cases libres) ; deux passages complets sans échec depuis.

- **`map_paths_armurerie_a` instable** (2026-11-30, 1 échec sur 4 passages) : deux orcs (1,6 de large) venus des
  portes est et ouest arrivent ensemble au centre, où les voies se rejoignent en une seule de 3 de large, et restent
  côte à côte (3,2 > 3), chemins complets. Embouteillage réel possible en jeu avec des monstres larges. **Corrigé** par l'Atelier le même jour :
  jonctions élargies à 5 dans `armurerie_a`, `armurerie_b`, `communs_a`, `trone_a`, `remparts_b` (repérage
  automatique `jonctions_etroites`). Après coup, `communs_a` enfermait le zombie d'un spawner est (spawner au coin d'une rangée) ; corrigé
  (spawners en file au milieu de la voie). 68/68 sur trois passages, hors échec isolé de `training_dummy_hurt`.

- **`map_paths_puits_b` instable** (2026-12-01, 2 échecs sur 9 passages) : la brute du long chemin (spawner −23, 18, −7)
  arrive en 58,3 s pour une limite de 60 s, et elle échouait à 6 blocs du cristal. Il n'y avait pas de défaut de map.
  **Corrigé** : `MAP_PATHS_MAX_TICKS` passe de 1200 à 2400. Si un test de chemins échoue avec un chemin complet,
  comparer d'abord le temps d'arrivée du monstre (« Chemins de la map … en N s ») avec la limite.

- **Test instable `alchemist_damage_towers`** (vu une fois le 2026-12-01) : « une flaque posée sur
  la cible » attendue à 0, vue à 1 au tick 12. Sans rapport avec les maps ; à surveiller.

- **`mana_chest_respawn` instable sous charge** (2026-12-02) : « traversable à la fin de l'animation » échouait au tick 28 quand la machine
  était chargée (le tick planifié de fin d'animation arrive après le délai du test). Délai porté à 40 ticks après l'animation, limite à 120.
