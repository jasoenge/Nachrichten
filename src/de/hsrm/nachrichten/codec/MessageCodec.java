package de.hsrm.nachrichten.codec;

/**
 * Wandelt Nachrichten zwischen Objekt- und Textform um.
 *
 * Das Protokoll ist textbasiert: jede Nachricht ist eine Zeile, die aus einem
 * Befehlswort und optionalen Feldern besteht, getrennt durch je ein Leerzeichen
 * (z. B. "WITHDRAW 5000 T17").
 *
 * - encode: AtmMessage-Objekt -> Textzeile (zum Senden)
 * - decode: Textzeile -> AtmMessage-Objekt (nach dem Empfangen)
 *
 * Beide Richtungen prüfen die Eingaben und werfen bei ungültigen Nachrichten
 * eine IllegalArgumentException, damit fehlerhafte Daten gar nicht erst
 * verschickt bzw. weiterverarbeitet werden.
 */
public class MessageCodec {

    /**
     * Erzeugt aus einer Nachricht die Textzeile, die über die Verbindung geschickt wird.
     *
     * Vorgehen: Mit instanceof wird der konkrete Nachrichtentyp bestimmt. Danach
     * werden die Felder geprüft (keine Leerzeichen, Beträge positiv) und
     * zusammen mit dem Befehlswort zu einem String zusammengesetzt.
     *
     * @param msg die zu kodierende Nachricht
     * @return die Nachricht als Textzeile (ohne Zeilenumbruch)
     * @throws IllegalArgumentException wenn die Nachricht null, unbekannt oder ungültig ist
     */
    public static String encode(AtmMessage msg) {
        if (msg == null) {
            throw new IllegalArgumentException("Nachricht darf nicht null sein");
        }

        // ----- Anfragen vom Geldautomaten -----

        if (msg instanceof AtmMessage.Auth a) {
            pruefeFeld(a.karte());
            pruefeFeld(a.pinBlock());
            return "AUTH " + a.karte() + " " + a.pinBlock();
        }
        if (msg instanceof AtmMessage.Balance) {
            return "BALANCE";
        }
        if (msg instanceof AtmMessage.Withdraw w) {
            // Eine Auszahlung von 0 oder weniger ergibt keinen Sinn
            if (w.betragCent() <= 0) {
                throw new IllegalArgumentException("Betrag muss positiv sein");
            }
            pruefeFeld(w.txId());
            return "WITHDRAW " + w.betragCent() + " " + w.txId();
        }
        // DispenseOk und DispenseFailed teilen sich das Befehlswort DISPENSE,
        // sie unterscheiden sich nur im Status am Ende
        if (msg instanceof AtmMessage.DispenseOk d) {
            pruefeFeld(d.txId());
            return "DISPENSE " + d.txId() + " OK";
        }
        if (msg instanceof AtmMessage.DispenseFailed d) {
            pruefeFeld(d.txId());
            return "DISPENSE " + d.txId() + " FAILED";
        }
        if (msg instanceof AtmMessage.Quit) {
            return "QUIT";
        }

        // ----- Antworten vom Server -----

        if (msg instanceof AtmMessage.Ok) {
            return "OK";
        }
        if (msg instanceof AtmMessage.OkBalance ob) {
            if (ob.kontostandCent() < 0) {
                throw new IllegalArgumentException("Kontostand darf nicht negativ sein");
            }
            return "OK " + ob.kontostandCent();
        }
        if (msg instanceof AtmMessage.OkApproved) {
            return "OK APPROVED";
        }
        if (msg instanceof AtmMessage.OkCommitted) {
            return "OK COMMITTED";
        }
        if (msg instanceof AtmMessage.OkCancelled) {
            return "OK CANCELLED";
        }
        if (msg instanceof AtmMessage.Error e) {
            pruefeFeld(e.grund());
            return "ERROR " + e.grund();
        }

        // Wird nur erreicht, wenn ein neuer Nachrichtentyp hier noch nicht behandelt wird
        throw new IllegalArgumentException("Unbekannter Nachrichtentyp: " + msg);
    }

    /**
     * Liest eine empfangene Textzeile ein und erzeugt daraus das passende Nachrichtenobjekt.
     *
     * Vorgehen:
     * 1. Leere Zeilen werden abgelehnt.
     * 2. Die Zeile wird an den Leerzeichen in Teile zerlegt; der erste Teil ist das Befehlswort.
     * 3. Je nach Befehl wird geprüft, ob die Anzahl der Teile stimmt und ob Zahlen
     *    bzw. Statuswerte gültig sind.
     * 4. Ist alles korrekt, wird der passende Record erzeugt und zurückgegeben.
     *
     * @param line die empfangene Zeile
     * @return die dekodierte Nachricht
     * @throws IllegalArgumentException wenn die Zeile leer, unbekannt oder falsch aufgebaut ist
     */
    public static AtmMessage decode(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Leere Nachricht");
        }

        // trim() entfernt Leerzeichen bzw. Zeilenumbrüche am Anfang und Ende
        String[] parts = line.trim().split(" ");
        String befehl = parts[0];

        switch (befehl) {
            // AUTH <karte> <pinBlock>
            case "AUTH":
                if (parts.length != 3)
                    throw new IllegalArgumentException("Ungültiges AUTH: " + line);
                return new AtmMessage.Auth(parts[1], parts[2]);

            // BALANCE (ohne Felder)
            case "BALANCE":
                if (parts.length != 1)
                    throw new IllegalArgumentException("Ungültiges BALANCE: " + line);
                return new AtmMessage.Balance();

            // WITHDRAW <betragCent> <txId>, Betrag muss eine positive Zahl sein
            case "WITHDRAW":
                if (parts.length != 3)
                    throw new IllegalArgumentException("Ungültiges WITHDRAW: " + line);
                int betrag = parseZahl(parts[1], line);
                if (betrag <= 0)
                    throw new IllegalArgumentException("Betrag muss > 0 sein: " + line);
                return new AtmMessage.Withdraw(betrag, parts[2]);

            // DISPENSE <txId> OK|FAILED, der Status entscheidet über den Nachrichtentyp
            case "DISPENSE":
                if (parts.length != 3)
                    throw new IllegalArgumentException("Ungültiges DISPENSE: " + line);
                if (parts[2].equals("OK"))
                    return new AtmMessage.DispenseOk(parts[1]);
                if (parts[2].equals("FAILED"))
                    return new AtmMessage.DispenseFailed(parts[1]);
                throw new IllegalArgumentException("Ungültiger DISPENSE-Status: " + line);

            // QUIT (ohne Felder)
            case "QUIT":
                if (parts.length != 1)
                    throw new IllegalArgumentException("Ungültiges QUIT: " + line);
                return new AtmMessage.Quit();

            // OK gibt es in mehreren Varianten:
            //   "OK"            -> einfache Bestätigung
            //   "OK APPROVED"   / "OK COMMITTED" / "OK CANCELLED" -> feste Schlüsselwörter
            //   "OK <zahl>"     -> Kontostand in Cent
            // Zuerst werden die Schlüsselwörter geprüft, erst danach wird versucht,
            // das zweite Feld als Zahl zu lesen.
            case "OK":
                if (parts.length == 1)
                    return new AtmMessage.Ok();
                if (parts.length == 2) {
                    if (parts[1].equals("APPROVED"))
                        return new AtmMessage.OkApproved();
                    if (parts[1].equals("COMMITTED"))
                        return new AtmMessage.OkCommitted();
                    if (parts[1].equals("CANCELLED"))
                        return new AtmMessage.OkCancelled();
                    int kontostand = parseZahl(parts[1], line);
                    if (kontostand < 0)
                        throw new IllegalArgumentException("Kontostand darf nicht < 0 sein: " + line);
                    return new AtmMessage.OkBalance(kontostand);
                }
                throw new IllegalArgumentException("Ungültiges OK: " + line);

            // ERROR <grund>
            case "ERROR":
                if (parts.length != 2)
                    throw new IllegalArgumentException("Ungültiges ERROR: " + line);
                return new AtmMessage.Error(parts[1]);

            default:
                throw new IllegalArgumentException("Unbekannter Befehl: " + line);
        }
    }

    /**
     * Wandelt einen Text in eine ganze Zahl um.
     * Die NumberFormatException wird in eine IllegalArgumentException mit der
     * ganzen Zeile umgewandelt, damit alle Fehler des Codecs gleich aussehen.
     */
    private static int parseZahl(String text, String line) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Keine gültige Zahl in: " + line);
        }
    }

    // Felder werden durch Leerzeichen getrennt, deshalb darf ein Feld selbst keins enthalten.
    // Sonst würde decode die Zeile später an der falschen Stelle aufteilen.
    // Leere Felder sind ebenfalls nicht erlaubt.
    private static void pruefeFeld(String feld) {
        if (feld == null || feld.isBlank() || feld.contains(" ")) {
            throw new IllegalArgumentException("Ungültiges Feld: '" + feld + "'");
        }
    }
}
