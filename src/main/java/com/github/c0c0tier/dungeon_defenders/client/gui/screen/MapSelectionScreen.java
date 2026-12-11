package com.github.c0c0tier.dungeon_defenders.client.gui.screen;

import com.github.c0c0tier.dungeon_defenders.client.ClientMapPreviews;
import com.github.c0c0tier.dungeon_defenders.client.MapPreviewCapture;
import com.github.c0c0tier.dungeon_defenders.client.gui.BoutonTableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.client.gui.TableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.init.GameDifficulty;
import com.github.c0c0tier.dungeon_defenders.init.MapDefinition;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.network.DeleteMapPayload;
import com.github.c0c0tier.dungeon_defenders.network.SetDifficultyPayload;
import com.github.c0c0tier.dungeon_defenders.network.StartGamePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Écran ouvert par TavernCrystalBlock, au style « table de guerre en chêne » (v6, textures de
// l'Atelier : voir TableDeGuerre, art/ui/choix_maps/decoupe.md et art/ui/DIRECTION_ARTISTIQUE.md) :
//
//   ┌──────────── [ Choisir une map ] ────────────┐
//   │  Packs      │ ◀ ┌ parchemin ─────────┐ ▶    │
//   │ ▸Campagne   │   │ [aperçu 192 × 108] │      │
//   │  Maps test  │   │  nom, « 2 / 5 »    │      │
//   │             │    Facile Normal Difficile    │
//   │ [Suppr.] [Aperçu]               [ Jouer ]   │
//   └─────────────────────────────────────────────┘
//
// Écran de 400 × 225 ; en dessous, aperçu en 128 × 72 et parchemin réduit (DECALAGE_*).
//
// **La liste des maps est reçue du serveur** (OpenMapSelectionPayload), elle n'est plus statique
// côté client : les maps sont découvertes parmi les structures disponibles, ce que seul le
// serveur peut faire (voir MapRegistry). Un pack tiers installé côté serveur apparaît donc ici
// sans que le client ait à le connaître.
//
// Le regroupement en packs se fait par **namespace** : `dungeon_defenders:map/*` est la campagne,
// `<autre>:map/*` un pack tiers. Aucune donnée à déclarer, l'identifiant de structure suffit.
public class MapSelectionScreen extends Screen {

    private static final int ECRAN_L = 400;
    private static final int ECRAN_H = 225;
    /** Ce que perd la version compacte (petit écran), en largeur et en hauteur. */
    private static final int DECALAGE_L = 64;
    private static final int DECALAGE_H = 36;
    private static final int TITRE_L = 146;

    /** Vrai sur un écran de moins de 400 × 225 : aperçu en 128 × 72, parchemin réduit. */
    private boolean compact;
    /** Origine du rectangle de l'écran, centré. */
    private int ox;
    private int oy;
    private int dl;
    private int dh;
    private int imageWidth;
    private int imageHeight;

    /** Maps groupées par pack, dans l'ordre reçu du serveur (campagne d'abord — voir MapRegistry). */
    private final Map<String, List<MapDefinition>> packs = new LinkedHashMap<>();
    private final List<String> packIds = new ArrayList<>();
    private BoutonTableDeGuerre deleteButton;
    private BoutonTableDeGuerre previewButton;

    private int selectedPackIndex;
    private int selectedMapIndex;
    private int packScroll;
    private GameDifficulty selectedDifficulty;
    private int imageX;
    private int imageY;

    public MapSelectionScreen(List<MapDefinition> maps) {
        super(Component.translatable("dungeon_defenders.map_selection.title"));
        this.selectedDifficulty = resolveCurrentDifficulty();
        for (MapDefinition map : maps) {
            this.packs.computeIfAbsent(map.packId(), key -> new ArrayList<>()).add(map);
        }
        this.packIds.addAll(this.packs.keySet());
    }

    private static GameDifficulty resolveCurrentDifficulty() {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return GameDifficulty.NORMAL;
        }
        return GameDifficulty.values()[level.getData(ModAttachments.DIFFICULTY)];
    }

    private List<MapDefinition> currentPackMaps() {
        if (this.packIds.isEmpty()) {
            return List.of();
        }
        return this.packs.get(this.packIds.get(this.selectedPackIndex));
    }

    private MapDefinition currentMap() {
        return currentPackMaps().get(this.selectedMapIndex);
    }

    private int maxVisiblePacks() {
        return this.compact ? 5 : 6;
    }

    @Override
    protected void init() {
        super.init();
        this.compact = this.width < ECRAN_L || this.height < ECRAN_H;
        this.dl = this.compact ? DECALAGE_L : 0;
        this.dh = this.compact ? DECALAGE_H : 0;
        this.ox = (this.width - (ECRAN_L - this.dl)) / 2;
        this.oy = Math.max(0, (this.height - (ECRAN_H - this.dh)) / 2);
        this.imageWidth = this.compact ? 128 : 192;
        this.imageHeight = this.compact ? 72 : 108;
        this.imageX = this.ox + 161;
        this.imageY = this.oy + 30;
        this.packScroll = Math.clamp(this.packScroll, 0, Math.max(0, this.packIds.size() - maxVisiblePacks()));

        buildPackButtons();

        int arrowY = this.imageY + (this.imageHeight - 18) / 2 + 1;
        this.addRenderableWidget(new BoutonTableDeGuerre(this.ox + 128, arrowY, 10, 18, Component.literal("<"),
                BoutonTableDeGuerre.Sorte.FLECHE, TableDeGuerre.FLECHE_GAUCHE, () -> false, this::onPreviousMap));
        this.addRenderableWidget(new BoutonTableDeGuerre(this.ox + 378 - this.dl, arrowY, 10, 18, Component.literal(">"),
                BoutonTableDeGuerre.Sorte.FLECHE, TableDeGuerre.FLECHE_DROITE, () -> false, this::onNextMap));

        GameDifficulty[] difficulties = GameDifficulty.values();
        TableDeGuerre.Texture[] rubans = {TableDeGuerre.RUBAN_VERT, TableDeGuerre.RUBAN_BLEU, TableDeGuerre.RUBAN_ROUGE};
        int rubanL = this.compact ? 50 : 64;
        int rubanX = this.compact ? 148 : 160;
        for (int i = 0; i < difficulties.length; i++) {
            GameDifficulty difficulty = difficulties[i];
            this.addRenderableWidget(new BoutonTableDeGuerre(this.ox + rubanX + i * (rubanL + 4), this.oy + 172 - this.dh,
                    rubanL + 2, 19, Component.translatable(difficulty.translationKey()), BoutonTableDeGuerre.Sorte.RUBAN,
                    rubans[Math.min(i, rubans.length - 1)], () -> this.selectedDifficulty == difficulty,
                    () -> this.selectedDifficulty = difficulty));
        }

        BoutonTableDeGuerre playButton = this.addRenderableWidget(new BoutonTableDeGuerre(this.ox + 296 - this.dl,
                this.oy + 195 - this.dh, 90, 24, Component.translatable("dungeon_defenders.map_selection.play"),
                BoutonTableDeGuerre.Sorte.GRANDE_PLANCHE, TableDeGuerre.BOUTON_GRAND, () -> false, this::onPlay));
        playButton.active = !this.packIds.isEmpty();

        // Suppression réservée au créatif : c'est un outil de mappeur, pas une action de joueur.
        // Le bouton n'existe donc simplement pas en survie, plutôt que d'être grisé.
        if (isCreative()) {
            this.deleteButton = this.addRenderableWidget(new BoutonTableDeGuerre(this.ox + 15, this.oy + 198 - this.dh, 112, 18,
                    Component.translatable("dungeon_defenders.map_selection.delete"), BoutonTableDeGuerre.Sorte.DANGER,
                    TableDeGuerre.BOUTON_DANGER, () -> false, this::confirmDelete));
            // Même condition que la suppression : seule une map créée en jeu peut recevoir un
            // aperçu capturé, celle d'un jar embarque déjà le sien.
            this.previewButton = this.addRenderableWidget(new BoutonTableDeGuerre(this.ox + 131, this.oy + 198 - this.dh,
                    this.compact ? 96 : 102, 18,
                    Component.translatable("dungeon_defenders.map_selection.take_preview"), BoutonTableDeGuerre.Sorte.PLANCHE,
                    TableDeGuerre.BOUTON, () -> false, this::armPreviewCapture));
            updateDeleteButton();
        }
    }

    // Arme la capture pour la map affichée et ferme l'écran : le mappeur va se placer, cadrer,
    // puis appuyer sur la touche de capture (voir MapPreviewCapture).
    private void armPreviewCapture() {
        List<MapDefinition> maps = currentPackMaps();
        if (maps.isEmpty()) {
            return;
        }
        MapDefinition map = currentMap();
        MapPreviewCapture.arm(map.structureId(), map.mapDisplayName());
        this.onClose();
    }

    private static boolean isCreative() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.isCreative();
    }

    // Actif seulement sur une map réellement supprimable, c'est-à-dire créée en jeu : une map
    // livrée dans un jar (la campagne, un pack tiers) est une ressource en lecture seule. Le
    // serveur le calcule et l'envoie avec la liste — autant griser le bouton que laisser cliquer
    // pour échouer ensuite.
    private void updateDeleteButton() {
        if (this.deleteButton != null) {
            List<MapDefinition> maps = currentPackMaps();
            this.deleteButton.active = !maps.isEmpty() && currentMap().isDeletable();
        }
        if (this.previewButton != null) {
            List<MapDefinition> maps = currentPackMaps();
            this.previewButton.active = !maps.isEmpty() && currentMap().fromWorld();
        }
    }

    private void confirmDelete() {
        List<MapDefinition> maps = currentPackMaps();
        if (maps.isEmpty()) {
            return;
        }
        MapDefinition map = currentMap();
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new ConfirmScreen(
                confirmed -> {
                    if (confirmed) {
                        sendDelete(map);
                    }
                    minecraft.setScreen(this);
                },
                Component.translatable("dungeon_defenders.map_selection.delete_confirm_title"),
                Component.translatable("dungeon_defenders.map_selection.delete_confirm_message",
                        map.mapDisplayName(), map.structureId().toString())));
    }

    // Retire la map de la liste locale en plus d'envoyer le paquet : la liste vient du serveur à
    // l'ouverture de l'écran et n'est pas rafraîchie, sans ça la map supprimée resterait affichée
    // jusqu'à la prochaine ouverture. Un pack vidé de sa dernière map disparaît avec elle.
    private void sendDelete(MapDefinition map) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            connection.send(new DeleteMapPayload(map.structureId()).toVanillaServerbound());
        }

        List<MapDefinition> maps = this.packs.get(map.packId());
        maps.remove(map);
        if (maps.isEmpty()) {
            this.packs.remove(map.packId());
            this.packIds.remove(map.packId());
            this.selectedPackIndex = Math.clamp(this.selectedPackIndex, 0, Math.max(0, this.packIds.size() - 1));
            this.packScroll = 0;
        }
        this.selectedMapIndex = 0;
        this.rebuildWidgets();
    }

    private void buildPackButtons() {
        int visible = Math.min(this.packIds.size(), maxVisiblePacks());
        for (int i = 0; i < visible; i++) {
            int packIndex = this.packScroll + i;
            if (packIndex >= this.packIds.size()) {
                break;
            }
            this.addRenderableWidget(new BoutonTableDeGuerre(this.ox + 20, this.oy + 49 + i * 20, 98, 18, packLabel(packIndex),
                    BoutonTableDeGuerre.Sorte.PLANCHE, TableDeGuerre.BOUTON, () -> packIndex == this.selectedPackIndex,
                    () -> onSelectPack(packIndex)));
        }
    }

    // Le nom du pack vient de sa propre traduction si elle existe
    // (dungeon_defenders.map_pack.<namespace>, qu'un pack tiers peut fournir dans son fichier de
    // langue), sinon du namespace brut — voir MapDefinition#packDisplayName.
    private Component packLabel(int packIndex) {
        MapDefinition sample = this.packs.get(this.packIds.get(packIndex)).getFirst();
        return sample.packDisplayName();
    }

    private void onSelectPack(int packIndex) {
        if (packIndex == this.selectedPackIndex) {
            return;
        }
        this.selectedPackIndex = packIndex;
        this.selectedMapIndex = 0;
        this.rebuildWidgets();
    }

    // Molette sur la colonne des packs : ne sert que s'il y en a plus que maxVisiblePacks().
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.packIds.size() > maxVisiblePacks()) {
            int max = this.packIds.size() - maxVisiblePacks();
            int next = Math.clamp(this.packScroll - (int) Math.signum(scrollY), 0, max);
            if (next != this.packScroll) {
                this.packScroll = next;
                this.rebuildWidgets();
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    // Le carrousel ne parcourt que les maps du pack sélectionné — c'est tout l'intérêt du
    // regroupement : on ne traverse plus la campagne entière pour atteindre la map d'un DLC.
    private void onPreviousMap() {
        List<MapDefinition> maps = currentPackMaps();
        if (maps.isEmpty()) {
            return;
        }
        this.selectedMapIndex = (this.selectedMapIndex - 1 + maps.size()) % maps.size();
        updateDeleteButton();
    }

    private void onNextMap() {
        List<MapDefinition> maps = currentPackMaps();
        if (maps.isEmpty()) {
            return;
        }
        this.selectedMapIndex = (this.selectedMapIndex + 1) % maps.size();
        updateDeleteButton();
    }

    // Le décor (panneau, colonne des packs, parchemin, aperçu, textes) se dessine avec le fond, sous les boutons.
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        int panneauL = 392 - this.dl;
        int panneauH = 217 - this.dh;
        TableDeGuerre.ombre(g, this.ox + 4, this.oy + 4, panneauL, panneauH, 4);
        TableDeGuerre.dessiner(g, TableDeGuerre.FOND_BOIS, this.ox + 4, this.oy + 4, panneauL, panneauH);
        TableDeGuerre.dessiner(g, TableDeGuerre.CADRE_LAITON, this.ox + 4, this.oy + 4, panneauL, panneauH);

        int titreX = this.ox + 4 + (panneauL - TITRE_L) / 2;
        TableDeGuerre.dessiner(g, TableDeGuerre.RUBAN_TITRE, titreX, this.oy + 3, TITRE_L, 18);
        g.text(this.font, this.getTitle(), titreX + (TITRE_L - this.font.width(this.getTitle())) / 2, this.oy + 7,
                TableDeGuerre.TEXTE_SURVOL, true);

        TableDeGuerre.dessiner(g, TableDeGuerre.CREUX, this.ox + 15, this.oy + 28, 110, 164 - this.dh);
        Component packsTitle = Component.translatable("dungeon_defenders.map_selection.packs");
        g.text(this.font, packsTitle, this.ox + 70 - this.font.width(packsTitle) / 2, this.oy + 33, TableDeGuerre.TEXTE_TITRE_BLOC, true);
        int visibles = maxVisiblePacks();
        if (this.selectedPackIndex >= this.packScroll && this.selectedPackIndex < this.packScroll + visibles) {
            int y = this.oy + 49 + (this.selectedPackIndex - this.packScroll) * 20;
            // Le fanion se dessine par-dessus le bouton : voir extractRenderState.
            this.marqueurY = y + 2;
        } else {
            this.marqueurY = -1;
        }
        if (this.packIds.size() > visibles) {
            int railH = 138 - this.dh;
            TableDeGuerre.dessiner(g, TableDeGuerre.DEFILEMENT_RAIL, this.ox + 118, this.oy + 49, 4, railH);
            int curseurH = Math.max(6, railH * visibles / this.packIds.size());
            int curseurY = (railH - curseurH) * this.packScroll / (this.packIds.size() - visibles);
            TableDeGuerre.dessiner(g, TableDeGuerre.DEFILEMENT_CURSEUR, this.ox + 118, this.oy + 49 + curseurY, 4, curseurH);
        }

        int parcheminL = 226 - this.dl;
        int parcheminH = 142 - this.dh;
        TableDeGuerre.ombre(g, this.ox + 144, this.oy + 24, parcheminL, parcheminH, 3);
        TableDeGuerre.dessiner(g, TableDeGuerre.PARCHEMIN, this.ox + 144, this.oy + 24, parcheminL, parcheminH);
        g.blit(RenderPipelines.GUI_TEXTURED, TableDeGuerre.ROSE_DES_VENTS.id(), this.ox + 345 - this.dl, this.oy + 145 - this.dh,
                0, 0, 15, 15, 15, 15);

        int centreTexte = this.ox + 257 - this.dl / 2;
        List<MapDefinition> maps = currentPackMaps();
        if (maps.isEmpty()) {
            Component none = Component.translatable("dungeon_defenders.map_selection.none");
            g.text(this.font, none, centreTexte - this.font.width(none) / 2, this.imageY + this.imageHeight / 2 - 4,
                    TableDeGuerre.ENCRE, false);
            return;
        }
        MapDefinition currentMap = currentMap();
        if (ClientMapPreviews.isCapture(currentMap)) {
            g.blit(ClientMapPreviews.textureFor(currentMap), this.imageX, this.imageY, this.imageWidth, this.imageHeight,
                    0.0F, 0.0F, 1.0F, 1.0F);
        } else {
            // La carte du pack (vue de dessus de l'Atelier) est carrée : on la pose entière au centre du cadre 16:9,
            // sur un fond sombre, au lieu de l'étirer.
            g.fill(this.imageX, this.imageY, this.imageX + this.imageWidth, this.imageY + this.imageHeight, 0xFF1E1A14);
            int side = this.imageHeight;
            g.blit(ClientMapPreviews.textureFor(currentMap), this.imageX + (this.imageWidth - side) / 2, this.imageY, side, side,
                    0.0F, 0.0F, 1.0F, 1.0F);
        }
        TableDeGuerre.dessiner(g, TableDeGuerre.CADRE_APERCU, this.imageX - 4, this.imageY - 4, this.imageWidth + 8,
                this.imageHeight + 8);
        Component name = currentMap.mapDisplayName();
        g.text(this.font, name, centreTexte - this.font.width(name) / 2, this.oy + 144 - this.dh, TableDeGuerre.ENCRE, false);
        // Position dans le pack : sans ça, rien n'indique qu'il y a d'autres maps derrière les
        // flèches quand un pack en contient plusieurs.
        Component position = Component.translatable("dungeon_defenders.map_selection.position", this.selectedMapIndex + 1, maps.size());
        g.text(this.font, position, centreTexte - this.font.width(position) / 2, this.oy + 154 - this.dh, TableDeGuerre.ENCRE_PALE, false);
    }

    /** Hauteur du fanion du pack choisi, -1 s'il est hors de la partie visible de la liste. */
    private int marqueurY = -1;

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        if (this.marqueurY >= 0) {
            g.blit(RenderPipelines.GUI_TEXTURED, TableDeGuerre.MARQUEUR_PACK.id(), this.ox + 16, this.marqueurY, 0, 0, 6, 12, 6, 12);
        }
    }

    private void onPlay() {
        List<MapDefinition> maps = currentPackMaps();
        if (maps.isEmpty()) {
            return;
        }
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            // Deux paquets distincts, envoyés l'un après l'autre sur la même connexion (donc
            // reçus et traités dans cet ordre côté serveur) : la difficulté d'abord, puis le
            // vrai déclenchement de la partie, qui porte la map choisie.
            connection.send(new SetDifficultyPayload(this.selectedDifficulty.ordinal()).toVanillaServerbound());
            connection.send(new StartGamePayload(currentMap().structureId()).toVanillaServerbound());
        }
        this.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
