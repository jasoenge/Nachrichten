package server;

public class Transaktion {

    // Mögliche Zustände einer Transaktion
    public enum Status {
        APPROVED,
        COMMITTED,
        CANCELLED
    }

    // Attribute einer Transaktion
    private final String txId;
    private final int kontoId;
    private final int betragCent;
    private Status status;

    // Konstruktor
    public Transaktion(String txId, int kontoId, int betragCent) {

        // Transaktions-ID überprüfen
        if (txId == null || txId.isBlank()) {
            throw new IllegalArgumentException(
                    "Ungültige Transaktions-ID.");
        }

        // Konto-ID überprüfen
        if (kontoId <= 0) {
            throw new IllegalArgumentException(
                    "Ungültige Konto-ID.");
        }

        // Betrag überprüfen
        if (betragCent <= 0) {
            throw new IllegalArgumentException(
                    "Betrag muss positiv sein.");
        }

        this.txId = txId;
        this.kontoId = kontoId;
        this.betragCent = betragCent;

        // Anfangszustand der Transaktion
        this.status = Status.APPROVED;
    }

    // Transaktions-ID zurückgeben
    public String getTxId() {
        return txId;
    }

    // Konto-ID zurückgeben
    public int getKontoId() {
        return kontoId;
    }

    // Abhebungsbetrag zurückgeben
    public int getBetragCent() {
        return betragCent;
    }

    // Aktuellen Status zurückgeben
    public Status getStatus() {
        return status;
    }

    // Überprüfen, ob die Transaktion noch offen ist
    public boolean istOffen() {
        return status == Status.APPROVED;
    }

    // Transaktion erfolgreich abschließen
    public boolean abschliessen() {

        // Nur offene Transaktionen abschließen
        if (!istOffen()) {
            return false;
        }

        status = Status.COMMITTED;

        return true;
    }

    // Transaktion abbrechen
    public boolean abbrechen() {

        // Nur offene Transaktionen abbrechen
        if (!istOffen()) {
            return false;
        }

        status = Status.CANCELLED;

        return true;
    }
}