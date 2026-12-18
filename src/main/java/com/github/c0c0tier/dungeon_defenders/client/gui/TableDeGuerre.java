package com.github.c0c0tier.dungeon_defenders.client.gui;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Les textures du style « table de guerre en chêne » (v6, livrée par l'Atelier) et leur dessin en 9 parties : coins
 * fixes, bords et centre <b>répétés</b> (jamais étirés), 1 texel = 1 pixel d'interface. Plan de découpe :
 * {@code art/ui/choix_maps/decoupe.md} ; direction artistique : {@code art/ui/DIRECTION_ARTISTIQUE.md}.
 */
public final class TableDeGuerre {
    /** Couleurs du texte (ARGB) : sur le bois avec ombre, sur le parchemin sans. */
    public static final int TEXTE_NORMAL = 0xFFF0E4C8;
    public static final int TEXTE_SURVOL = 0xFFFFFFFF;
    public static final int TEXTE_CHOISI = 0xFFFFD86B;
    public static final int TEXTE_GRISE = 0xFF8C8478;
    public static final int TEXTE_TITRE_BLOC = 0xFFFFD86B;
    public static final int ENCRE = 0xFF3B2412;
    public static final int ENCRE_PALE = 0xFF7A5634;

    /**
     * Une texture et ses marges en 9 parties (gauche, haut, droite, bas ; 0 partout : dessinée telle quelle). {@code dossier}
     * est le sous-dossier de {@code textures/gui/} (choix_maps par défaut).
     */
    public record Texture(String dossier, String nom, int largeur, int hauteur, int gauche, int haut, int droite, int bas) {
        public Texture(String nom, int largeur, int hauteur, int gauche, int haut, int droite, int bas) {
            this("choix_maps", nom, largeur, hauteur, gauche, haut, droite, bas);
        }

        public Identifier id() {
            return Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "textures/gui/" + dossier + "/" + nom + ".png");
        }

        public Texture etat(String etat) {
            return new Texture(dossier, nom + "_" + etat, largeur, hauteur, gauche, haut, droite, bas);
        }
    }

    public static final Texture FOND_BOIS = new Texture("fond_bois", 64, 48, 0, 0, 0, 0);
    public static final Texture CADRE_LAITON = new Texture("cadre_laiton", 48, 48, 8, 8, 8, 8);
    public static final Texture CREUX = new Texture("creux", 16, 16, 2, 2, 2, 2);
    public static final Texture PARCHEMIN = new Texture("parchemin", 48, 48, 12, 12, 12, 12);
    public static final Texture CADRE_APERCU = new Texture("cadre_apercu", 16, 16, 6, 6, 6, 6);
    public static final Texture BOUTON = new Texture("bouton", 50, 18, 5, 5, 7, 7);
    public static final Texture BOUTON_GRAND = new Texture("bouton_grand", 50, 24, 5, 5, 7, 7);
    public static final Texture BOUTON_DANGER = new Texture("bouton_danger", 50, 18, 5, 5, 7, 7);
    public static final Texture RUBAN_VERT = new Texture("ruban_vert", 50, 19, 10, 0, 8, 0);
    public static final Texture RUBAN_BLEU = new Texture("ruban_bleu", 50, 19, 10, 0, 8, 0);
    public static final Texture RUBAN_ROUGE = new Texture("ruban_rouge", 50, 19, 10, 0, 8, 0);
    public static final Texture RUBAN_TITRE = new Texture("ruban_titre", 50, 18, 10, 0, 10, 0);
    public static final Texture FLECHE_GAUCHE = new Texture("fleche_gauche", 10, 18, 0, 0, 0, 0);
    public static final Texture FLECHE_DROITE = new Texture("fleche_droite", 10, 18, 0, 0, 0, 0);
    public static final Texture MARQUEUR_PACK = new Texture("marqueur_pack", 6, 12, 0, 0, 0, 0);
    public static final Texture DEFILEMENT_RAIL = new Texture("defilement_rail", 4, 16, 0, 2, 0, 2);
    public static final Texture DEFILEMENT_CURSEUR = new Texture("defilement_curseur", 4, 12, 0, 3, 0, 3);
    public static final Texture ROSE_DES_VENTS = new Texture("rose_des_vents", 15, 15, 0, 0, 0, 0);

    private TableDeGuerre() {
    }

    /** Dessine {@code texture} sur le rectangle donné, en 9 parties (ou répétée en entier si elle n'a pas de marges). */
    public static void dessiner(GuiGraphicsExtractor g, Texture t, int x, int y, int l, int h) {
        dessiner(g, t, x, y, l, h, 0xFFFFFFFF);
    }

    /** Comme {@link #dessiner(GuiGraphicsExtractor, Texture, int, int, int, int)}, teintée (ARGB) : l'alpha sert au fondu. */
    public static void dessiner(GuiGraphicsExtractor g, Texture t, int x, int y, int l, int h, int couleur) {
        Identifier id = t.id();
        int gauche = Math.min(t.gauche(), l / 2);
        int droite = Math.min(t.droite(), l - gauche);
        int haut = Math.min(t.haut(), h / 2);
        int bas = Math.min(t.bas(), h - haut);
        int centreU = t.largeur() - t.gauche() - t.droite();
        int centreV = t.hauteur() - t.haut() - t.bas();
        int milieuL = l - gauche - droite;
        int milieuH = h - haut - bas;
        // Coins.
        repeter(g, t, id, x, y, gauche, haut, 0, 0, gauche, haut, couleur);
        repeter(g, t, id, x + l - droite, y, droite, haut, t.largeur() - droite, 0, droite, haut, couleur);
        repeter(g, t, id, x, y + h - bas, gauche, bas, 0, t.hauteur() - bas, gauche, bas, couleur);
        repeter(g, t, id, x + l - droite, y + h - bas, droite, bas, t.largeur() - droite, t.hauteur() - bas, droite, bas, couleur);
        // Bords.
        repeter(g, t, id, x + gauche, y, milieuL, haut, t.gauche(), 0, centreU, haut, couleur);
        repeter(g, t, id, x + gauche, y + h - bas, milieuL, bas, t.gauche(), t.hauteur() - bas, centreU, bas, couleur);
        repeter(g, t, id, x, y + haut, gauche, milieuH, 0, t.haut(), gauche, centreV, couleur);
        repeter(g, t, id, x + l - droite, y + haut, droite, milieuH, t.largeur() - droite, t.haut(), droite, centreV, couleur);
        // Centre.
        repeter(g, t, id, x + gauche, y + haut, milieuL, milieuH, t.gauche(), t.haut(), centreU, centreV, couleur);
    }

    /** Répète la région (u, v, lu, hv) de la texture sur le rectangle, la dernière copie coupée. */
    private static void repeter(GuiGraphicsExtractor g, Texture t, Identifier id, int x, int y, int l, int h,
            int u, int v, int lu, int hv, int couleur) {
        if (l <= 0 || h <= 0 || lu <= 0 || hv <= 0) {
            return;
        }
        for (int dx = 0; dx < l; dx += lu) {
            for (int dy = 0; dy < h; dy += hv) {
                g.blit(RenderPipelines.GUI_TEXTURED, id, x + dx, y + dy, u, v, Math.min(lu, l - dx), Math.min(hv, h - dy),
                        t.largeur(), t.hauteur(), couleur);
            }
        }
    }

    /** Ombre portée en dégradé, à droite et en bas d'un rectangle (le panneau, le parchemin). */
    public static void ombre(GuiGraphicsExtractor g, int x, int y, int l, int h, int epaisseur) {
        for (int i = 1; i <= epaisseur; i++) {
            int alpha = 0x80 * (epaisseur - i + 1) / epaisseur / 2 + 0x18;
            int couleur = alpha << 24;
            g.fill(x + l + i - 1, y + i, x + l + i, y + h + i, couleur);
            g.fill(x + i, y + h + i - 1, x + l + i - 1, y + h + i, couleur);
        }
    }
}
