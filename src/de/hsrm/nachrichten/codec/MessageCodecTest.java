package de.hsrm.nachrichten.codec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Unit-Tests für den MessageCodec.
 *
 * Für jeden Nachrichtentyp wird geprüft, dass encode den erwarteten Text erzeugt
 * und decode daraus wieder genau dasselbe Objekt macht (Hin- und Rückweg).
 * Zusätzlich wird getestet, dass ungültige Eingaben mit einer
 * IllegalArgumentException abgelehnt werden.
 */
public class MessageCodecTest {

    // encode muss den erwarteten Text liefern und decode wieder dasselbe Objekt
    private void pruefeHinUndZurueck(AtmMessage nachricht, String text) {
        assertEquals(text, MessageCodec.encode(nachricht));
        assertEquals(nachricht, MessageCodec.decode(text));
    }

    // ---------- Anfragen des Geldautomaten ----------

    @Test
    void auth() {
        pruefeHinUndZurueck(new AtmMessage.Auth("Karte123", "PIN_BLOCK_ABC"), "AUTH Karte123 PIN_BLOCK_ABC");
    }

    @Test
    void balance() {
        pruefeHinUndZurueck(new AtmMessage.Balance(), "BALANCE");
    }

    @Test
    void withdraw() {
        pruefeHinUndZurueck(new AtmMessage.Withdraw(5000, "T17"), "WITHDRAW 5000 T17");
    }

    // Beide Varianten von DISPENSE (erfolgreich und fehlgeschlagen)
    @Test
    void dispense() {
        pruefeHinUndZurueck(new AtmMessage.DispenseOk("T17"), "DISPENSE T17 OK");
        pruefeHinUndZurueck(new AtmMessage.DispenseFailed("T17"), "DISPENSE T17 FAILED");
    }

    @Test
    void quit() {
        pruefeHinUndZurueck(new AtmMessage.Quit(), "QUIT");
    }

    // ---------- Antworten des Servers ----------

    // Alle OK-Varianten und Fehlermeldungen
    @Test
    void antworten() {
        pruefeHinUndZurueck(new AtmMessage.Ok(), "OK");
        pruefeHinUndZurueck(new AtmMessage.OkBalance(25000), "OK 25000");
        pruefeHinUndZurueck(new AtmMessage.OkApproved(), "OK APPROVED");
        pruefeHinUndZurueck(new AtmMessage.OkCommitted(), "OK COMMITTED");
        pruefeHinUndZurueck(new AtmMessage.OkCancelled(), "OK CANCELLED");
        pruefeHinUndZurueck(new AtmMessage.Error("BAD_PIN"), "ERROR BAD_PIN");
        pruefeHinUndZurueck(new AtmMessage.Error("NO_FUNDS"), "ERROR NO_FUNDS");
    }

    // ---------- Fehlerfälle ----------

    // decode muss fehlerhafte Zeilen ablehnen:
    // leere Zeile, unbekannter Befehl, fehlendes Feld, negativer Betrag,
    // keine Zahl, unbekannter Status, negativer Kontostand
    @Test
    void ungueltigeNachrichten() {
        assertThrows(IllegalArgumentException.class, () -> MessageCodec.decode(""));
        assertThrows(IllegalArgumentException.class, () -> MessageCodec.decode("UNBEKANNT"));
        assertThrows(IllegalArgumentException.class, () -> MessageCodec.decode("AUTH Karte123"));
        assertThrows(IllegalArgumentException.class, () -> MessageCodec.decode("WITHDRAW -500 T17"));
        assertThrows(IllegalArgumentException.class, () -> MessageCodec.decode("WITHDRAW abc T17"));
        assertThrows(IllegalArgumentException.class, () -> MessageCodec.decode("DISPENSE T17 MAYBE"));
        assertThrows(IllegalArgumentException.class, () -> MessageCodec.decode("OK -100"));
    }

    // encode muss Felder mit Leerzeichen ablehnen, weil sie das Textformat zerstören würden
    @Test
    void feldMitLeerzeichen() {
        assertThrows(IllegalArgumentException.class,
                () -> MessageCodec.encode(new AtmMessage.Auth("Karte 123", "1234")));
        assertThrows(IllegalArgumentException.class,
                () -> MessageCodec.encode(new AtmMessage.Withdraw(5000, "T 17")));
    }
}
