package it.uniroma2.smashslot.view;

import java.util.Locale;

public final class Formattatore {
    private Formattatore() {
        // solo metodi statici
    }

    public static String euro(int centesimi) {
        return String.format(Locale.ITALY, "%.2f €", centesimi / 100.0);
    }
}
