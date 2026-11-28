package de.lightrixx.rulesbook;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RegelStandTest {
    @Test void alteAnnahmenGeltenBisZurBewusstenVersionsaenderung() {
        var stand = new RegelStand("1", "1", 0);
        assertTrue(stand.angenommen(true, null));
        assertFalse(stand.angenommen(false, null));
        assertTrue(stand.angenommen(true, "1"));
        assertFalse(new RegelStand("2", "1", 0).angenommen(true, null));
        assertFalse(new RegelStand("2", "1", 0).angenommen(true, "1"));
        assertTrue(new RegelStand("2", "1", 0).angenommen(true, "2"));
    }

    @Test void lesefristBeginntMitDemOeffnen() {
        var stand = new RegelStand("1", "1", 10);
        assertEquals(10, stand.restSekunden(1000, null));
        assertEquals(10, stand.restSekunden(1000, 1000L));
        assertEquals(1, stand.restSekunden(10_999, 1000L));
        assertEquals(0, stand.restSekunden(11_000, 1000L));
        assertEquals(0, stand.restSekunden(12_000, 1000L));
        assertEquals(10, stand.restSekunden(500, 1000L));
    }

    @Test void prueftVersionUndGrenzen() {
        for (String version : new String[]{"", "has space", "../1", "x".repeat(65)}) {
            assertThrows(IllegalArgumentException.class, () -> new RegelStand(version, "1", 0));
        }
        assertThrows(IllegalArgumentException.class, () -> new RegelStand("1", "1", -1));
        assertThrows(IllegalArgumentException.class, () -> new RegelStand("1", "1", 3601));
        assertEquals(0, new RegelStand("1", "1", 0).restSekunden(0, null));
    }
}
