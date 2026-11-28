package de.lightrixx.rulesbook;

import java.util.Locale;

/** Plattformneutrale Befehlsfreigabe vor der Regelannahme. */
public final class RegelAnnahme {
    private RegelAnnahme() {
    }

    public static boolean darfBefehlAusfuehren(boolean angenommen, String eingabe) {
        if (angenommen) {
            return true;
        }
        if (eingabe == null || eingabe.isBlank()) {
            return false;
        }
        String befehl = eingabe.strip().toLowerCase(Locale.ROOT).split("\\s+", 2)[0];
        return befehl.equals("/accept") || befehl.equals("/rulesbook:accept");
    }
}
