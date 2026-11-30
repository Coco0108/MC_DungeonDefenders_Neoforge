package com.github.c0c0tier.dungeon_defenders.init;

/**
 * Courbe d'expérience du joueur (choisie par le joueur le 2026-11-30) : XP nécessaire pour
 * passer du niveau n au niveau n+1. Les paramètres sont dans balance/progression.json (voir
 * {@link BalanceValue#XP_BASE} et suivants).
 *
 * <pre>
 *   n &lt; xp_curve_switch_level : xp_base · n^(xp_early_exponent + xp_early_exponent_per_level · n)
 *   sinon                      : xp_base · n^xp_exponent
 * </pre>
 *
 * Avec les valeurs par défaut : 80 XP au niveau 1, ~59 k au niveau 10, ~1,17 M au niveau 20
 * (raccord sans marche avec la seconde formule), ~94,5 M au niveau 79. Le niveau
 * {@link BalanceValue#MAX_LEVEL} (80) est un plafond : on n'y gagne plus d'XP. Tout tient dans
 * un int (le plus gros palier, niveau 79, est loin des 2,1 milliards) ; à revoir si le plafond
 * monte nettement (le palier dépasse l'int vers le niveau 140 avec ces exposants).
 */
public final class ExperienceCurve {

    private ExperienceCurve() {
    }

    public static int maxLevel(boolean clientSide) {
        return Math.max(1, GameBalance.getInt(BalanceValue.MAX_LEVEL, clientSide));
    }

    public static boolean isMaxLevel(int level, boolean clientSide) {
        return level >= maxLevel(clientSide);
    }

    /** XP pour passer du niveau {@code level} au suivant ; 0 au plafond (et au-delà). */
    public static int required(int level, boolean clientSide) {
        if (isMaxLevel(level, clientSide)) {
            return 0;
        }
        int n = Math.max(1, level);
        double exponent = n < GameBalance.getInt(BalanceValue.XP_CURVE_SWITCH_LEVEL, clientSide)
                ? GameBalance.get(BalanceValue.XP_EARLY_EXPONENT, clientSide)
                        + GameBalance.get(BalanceValue.XP_EARLY_EXPONENT_PER_LEVEL, clientSide) * n
                : GameBalance.get(BalanceValue.XP_EXPONENT, clientSide);
        double xp = GameBalance.get(BalanceValue.XP_BASE, clientSide) * Math.pow(n, exponent);
        return (int) Math.max(1L, Math.min(Integer.MAX_VALUE, Math.round(xp)));
    }

    /** XP totale des paliers franchis en passant de {@code from} à {@code to} (to ≥ from). */
    public static long between(int from, int to, boolean clientSide) {
        long total = 0L;
        for (int level = from; level < to; level++) {
            total += required(level, clientSide);
        }
        return total;
    }

    /** Affichage compact : 950, 12,3 k, 4,26 M. */
    public static String compact(long xp) {
        if (xp < 10_000L) {
            return Long.toString(xp);
        }
        if (xp < 1_000_000L) {
            return trim(xp / 1_000D) + " k";
        }
        return trim(xp / 1_000_000D) + " M";
    }

    private static String trim(double value) {
        String text = value >= 100 ? String.format(java.util.Locale.ROOT, "%.0f", value)
                : value >= 10 ? String.format(java.util.Locale.ROOT, "%.1f", value)
                : String.format(java.util.Locale.ROOT, "%.2f", value);
        if (text.contains(".")) {
            text = text.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return text;
    }
}
