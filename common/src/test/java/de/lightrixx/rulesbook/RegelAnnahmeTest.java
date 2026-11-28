package de.lightrixx.rulesbook;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegelAnnahmeTest {
    @Test
    void nimmtNurDenEchtenAnnahmebefehlAn() {
        assertTrue(RegelAnnahme.darfBefehlAusfuehren(false, "/ACCEPT"));
        assertTrue(RegelAnnahme.darfBefehlAusfuehren(false, "/rulesbook:accept"));
        assertFalse(RegelAnnahme.darfBefehlAusfuehren(false, "/acceptall"));
        assertFalse(RegelAnnahme.darfBefehlAusfuehren(false, "/other:accept"));
        assertFalse(RegelAnnahme.darfBefehlAusfuehren(false, null));
        assertFalse(RegelAnnahme.darfBefehlAusfuehren(false, " "));
    }

    @Test
    void angenommeneRegelnSperrenKeineBefehle() {
        assertTrue(RegelAnnahme.darfBefehlAusfuehren(true, "/spawn"));
    }
}
