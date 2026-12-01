package de.lightrixx.rulesbook;

import java.util.Objects;

/** Die alte Bestätigung gilt weiter, bis der Betreiber die Regelversion ändert. */
public record RegelStand(String version, String alteVersion, int leseSekunden) {
    public RegelStand {
        Objects.requireNonNull(version);
        Objects.requireNonNull(alteVersion);
        if (!version.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,63}")
                || !alteVersion.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,63}")
                || leseSekunden < 0 || leseSekunden > 3600) {
            throw new IllegalArgumentException("Regelversionen: 1–64 Zeichen; Lesefrist: 0–3600 Sekunden.");
        }
    }

    public boolean angenommen(boolean alteBestaetigung, String gespeicherteVersion) {
        return gespeicherteVersion != null ? version.equals(gespeicherteVersion)
                : alteBestaetigung && version.equals(alteVersion);
    }

    public long restSekunden(long jetzt, Long geoeffnetAm) {
        if (leseSekunden == 0) return 0;
        if (geoeffnetAm == null || jetzt < geoeffnetAm) return leseSekunden;
        long vergangen = (jetzt - geoeffnetAm) / 1000;
        return Math.max(0, leseSekunden - vergangen);
    }
}
