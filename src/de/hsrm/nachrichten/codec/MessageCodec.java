package de.hsrm.nachrichten.codec;

public class MessageCodec {

    public static String encode(AtmMessage msg) {
        if (msg == null) {
            throw new IllegalArgumentException("Nachricht darf nicht null sein");
        }

        if (msg instanceof AtmMessage.Auth a) {
            pruefeFeld(a.karte());
            pruefeFeld(a.pinBlock());
            return "AUTH " + a.karte() + " " + a.pinBlock();
        }
        if (msg instanceof AtmMessage.Balance) {
            return "BALANCE";
        }
        if (msg instanceof AtmMessage.Withdraw w) {
            if (w.betragCent() <= 0) {
                throw new IllegalArgumentException("Betrag muss positiv sein");
            }
            pruefeFeld(w.txId());
            return "WITHDRAW " + w.betragCent() + " " + w.txId();
        }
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

        throw new IllegalArgumentException("Unbekannter Nachrichtentyp: " + msg);
    }

    public static AtmMessage decode(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Leere Nachricht");
        }

        String[] parts = line.trim().split(" ");
        String befehl = parts[0];

        switch (befehl) {
            case "AUTH":
                if (parts.length != 3)
                    throw new IllegalArgumentException("Ungültiges AUTH: " + line);
                return new AtmMessage.Auth(parts[1], parts[2]);

            case "BALANCE":
                if (parts.length != 1)
                    throw new IllegalArgumentException("Ungültiges BALANCE: " + line);
                return new AtmMessage.Balance();

            case "WITHDRAW":
                if (parts.length != 3)
                    throw new IllegalArgumentException("Ungültiges WITHDRAW: " + line);
                int betrag = parseZahl(parts[1], line);
                if (betrag <= 0)
                    throw new IllegalArgumentException("Betrag muss > 0 sein: " + line);
                return new AtmMessage.Withdraw(betrag, parts[2]);

            case "DISPENSE":
                if (parts.length != 3)
                    throw new IllegalArgumentException("Ungültiges DISPENSE: " + line);
                if (parts[2].equals("OK"))
                    return new AtmMessage.DispenseOk(parts[1]);
                if (parts[2].equals("FAILED"))
                    return new AtmMessage.DispenseFailed(parts[1]);
                throw new IllegalArgumentException("Ungültiger DISPENSE-Status: " + line);

            case "QUIT":
                if (parts.length != 1)
                    throw new IllegalArgumentException("Ungültiges QUIT: " + line);
                return new AtmMessage.Quit();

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

            case "ERROR":
                if (parts.length != 2)
                    throw new IllegalArgumentException("Ungültiges ERROR: " + line);
                return new AtmMessage.Error(parts[1]);

            default:
                throw new IllegalArgumentException("Unbekannter Befehl: " + line);
        }
    }

    private static int parseZahl(String text, String line) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Keine gültige Zahl in: " + line);
        }
    }

    // Felder werden durch Leerzeichen getrennt, deshalb darf ein Feld selbst keins enthalten
    private static void pruefeFeld(String feld) {
        if (feld == null || feld.isBlank() || feld.contains(" ")) {
            throw new IllegalArgumentException("Ungültiges Feld: '" + feld + "'");
        }
    }
}
