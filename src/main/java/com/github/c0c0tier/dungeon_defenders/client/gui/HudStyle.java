package com.github.c0c0tier.dungeon_defenders.client.gui;

import com.github.c0c0tier.dungeon_defenders.client.gui.TableDeGuerre.Texture;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;

/**
 * Les textures du HUD en jeu (style « table de guerre en chêne », v6) et leur disposition. Plan de découpe et positions :
 * {@code art/ui/hud/decoupe.md}. Un texel = un pixel d'interface ; aucun texte dans les textures.
 */
final class HudStyle {
    static final Texture LOSANGE_FOND = new Texture("hud", "losange_fond", 48, 48, 0, 0, 0, 0);
    static final Texture LOSANGE_VIE = new Texture("hud", "losange_vie", 48, 48, 0, 0, 0, 0);
    static final Texture LOSANGE_MANA = new Texture("hud", "losange_mana", 48, 48, 0, 0, 0, 0);
    static final Texture LOSANGE_CADRE = new Texture("hud", "losange_cadre", 48, 48, 0, 0, 0, 0);
    static final Texture COMPETENCE_NORMAL = new Texture("hud", "emplacement_competence_normal", 28, 28, 0, 0, 0, 0);
    static final Texture COMPETENCE_CANALISATION = new Texture("hud", "emplacement_competence_canalisation", 28, 28, 0, 0, 0, 0);
    static final Texture COMPETENCE_GRISE = new Texture("hud", "emplacement_competence_grise", 28, 28, 0, 0, 0, 0);
    static final Texture XP_CADRE = new Texture("hud", "barre_xp_cadre", 16, 10, 3, 3, 3, 3);
    static final Texture XP_PLEIN = new Texture("hud", "barre_xp_plein", 100, 6, 0, 0, 0, 0);
    static final Texture VAGUE_CADRE = new Texture("hud", "barre_vague_cadre", 32, 18, 4, 4, 4, 4);
    static final Texture VAGUE_EMBOUT_GAUCHE = new Texture("hud", "barre_vague_embout_gauche", 8, 18, 0, 0, 0, 0);
    static final Texture VAGUE_EMBOUT_DROITE = new Texture("hud", "barre_vague_embout_droite", 8, 18, 0, 0, 0, 0);
    static final Texture VAGUE_PLEIN = new Texture("hud", "barre_vague_plein", 32, 12, 0, 0, 0, 0);
    static final Texture PLAQUE = new Texture("hud", "plaque_hud", 24, 16, 4, 4, 4, 4);
    static final Texture RUBAN_COMPTE_A_REBOURS = new Texture("hud", "ruban_compte_a_rebours", 50, 17, 10, 0, 10, 0);
    static final Texture RUBAN_NIVEAU = new Texture("hud", "ruban_niveau", 50, 28, 10, 0, 10, 0);
    static final Texture TOUCHE = new Texture("commun", "touche", 16, 12, 4, 3, 4, 4);

    /** Couleurs du texte du HUD (ARGB). */
    static final int CREME = TableDeGuerre.TEXTE_NORMAL;
    static final int OR = TableDeGuerre.TEXTE_CHOISI;
    static final int BLANC = 0xFFFFFFFF;
    static final int COMBAT = 0xFFFF8A5A;
    static final int CONSTRUCTION = 0xFF9AF07A;
    static final int GAIN_XP = 0xFF9AF07A;
    static final int COMPTE_A_REBOURS = 0xFFFFD24A;

    private HudStyle() {
    }

    /**
     * Un losange de jauge (48 × 48) en (x, y) : fond, remplissage coupé depuis le bas selon {@code part}, puis cadre.
     * Les lignes gardées sont y ≥ 45 − 42·part (la pointe basse est à la ligne 45, la haute à la ligne 3).
     */
    static void losange(GuiGraphicsExtractor g, Texture remplissage, int x, int y, double part) {
        TableDeGuerre.dessiner(g, LOSANGE_FOND, x, y, 48, 48);
        double clamp = Math.clamp(part, 0.0D, 1.0D);
        if (clamp > 0.0D) {
            int premiereLigne = (int) Math.ceil(45 - 42 * clamp);
            premiereLigne = Math.clamp(premiereLigne, 0, 47);
            g.blit(RenderPipelines.GUI_TEXTURED, remplissage.id(), x, y + premiereLigne, 0, premiereLigne, 48, 48 - premiereLigne, 48, 48);
        }
        TableDeGuerre.dessiner(g, LOSANGE_CADRE, x, y, 48, 48);
    }

    /** Dessine le début de {@code texture} (ses {@code largeur} premiers texels) à (x, y), pour une jauge coupée à droite. */
    static void coupeeADroite(GuiGraphicsExtractor g, Texture texture, int x, int y, int largeur) {
        if (largeur <= 0) {
            return;
        }
        // Répétée si la jauge est plus longue que la texture (barre des ennemis), sinon coupée.
        for (int dx = 0; dx < largeur; dx += texture.largeur()) {
            g.blit(RenderPipelines.GUI_TEXTURED, texture.id(), x + dx, y, 0, 0,
                    Math.min(texture.largeur(), largeur - dx), texture.hauteur(), texture.largeur(), texture.hauteur());
        }
    }
}
