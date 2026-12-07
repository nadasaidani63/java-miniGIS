package minigis.model;

import java.util.Locale;

/** Formatting helpers for lengths and areas (static utility class). */
public final class Units {

    private Units() {
    }

    public static String length(double metres) {
        if (metres >= 1000.0) {
            return String.format(Locale.ROOT, "%.2f m (%.3f km)", metres, metres / 1000.0);
        }
        return String.format(Locale.ROOT, "%.2f m", metres);
    }

    public static String area(double squareMetres) {
        if (squareMetres >= 10_000.0) {
            return String.format(Locale.ROOT, "%.2f m2 (%.3f ha)", squareMetres, squareMetres / 10_000.0);
        }
        return String.format(Locale.ROOT, "%.2f m2", squareMetres);
    }
}
