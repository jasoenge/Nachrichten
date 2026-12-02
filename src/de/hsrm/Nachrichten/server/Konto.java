package server;

public class Konto {

    // Attribute des Bankkontos
    private final int kontoId;
    private int kontostandCent;

    // Konstruktor
    public Konto(int kontoId, int kontostandCent) {

        if (kontoId <= 0) {
            throw new IllegalArgumentException(
                    "Ungültige Konto-ID.");
        }

        if (kontostandCent < 0) {
            throw new IllegalArgumentException(
                    "Kontostand darf nicht negativ sein.");
        }

        this.kontoId = kontoId;
        this.kontostandCent = kontostandCent;
    }

    // Konto-ID zurückgeben
    public int getKontoId() {
        return kontoId;
    }

    // Kontostand in Cent zurückgeben
    public int getKontostandCent() {
        return kontostandCent;
    }

    // Überprüfen, ob genügend Guthaben vorhanden ist
    public boolean hatGenugGuthaben(int betragCent) {

        return betragCent > 0
                && kontostandCent >= betragCent;
    }

    // Geld vom Konto abbuchen
    public boolean abbuchen(int betragCent) {

        // Betrag und Guthaben überprüfen
        if (!hatGenugGuthaben(betragCent)) {
            return false;
        }

        // Kontostand reduzieren
        kontostandCent -= betragCent;

        return true;
    }
}