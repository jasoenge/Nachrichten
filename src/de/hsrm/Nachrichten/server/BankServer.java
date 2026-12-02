package server;

import codec.AtmMessage;

import java.util.HashMap;
import java.util.Map;

public class BankServer {

    // Testdaten für die Anmeldung
    private final String testKarte = "123456";
    private final String testPinBlock = "1234";

    // Testkonto mit 500 Euro Startguthaben
    private final Konto konto = new Konto(1, 50000);

    // Speicherung aller Transaktionen
    private final Map<String, Transaktion> transaktionen =
            new HashMap<>();

    // Status der aktuellen Sitzung
    private boolean angemeldet = false;
    private boolean sitzungAktiv = true;

    // Neue Sitzung vorbereiten
    public void neueSitzung() {

        angemeldet = false;
        sitzungAktiv = true;
    }

    // Überprüfen, ob die Sitzung noch aktiv ist
    public boolean istSitzungAktiv() {
        return sitzungAktiv;
    }

    // Empfangene Nachricht verarbeiten
    public AtmMessage verarbeiteNachricht(AtmMessage nachricht) {

        // Anmeldung verarbeiten
        if (nachricht instanceof AtmMessage.Auth auth) {
            return authentifizieren(auth);
        }

        // Abmeldung verarbeiten
        if (nachricht instanceof AtmMessage.Quit) {
            return abmelden();
        }

        // Anmeldung für weitere Aktionen voraussetzen
        if (!angemeldet) {
            return new AtmMessage.Error("NOT_AUTHENTICATED");
        }

        // Kontostandsabfrage verarbeiten
        if (nachricht instanceof AtmMessage.Balance) {
            return kontostandAbfragen();
        }

        // Geldabhebung verarbeiten
        if (nachricht instanceof AtmMessage.Withdraw withdraw) {
            return abhebungGenehmigen(withdraw);
        }

        // Erfolgreiche Geldausgabe verarbeiten
        if (nachricht instanceof AtmMessage.DispenseOk dispense) {
            return abhebungAbschliessen(dispense.txId());
        }

        // Fehlgeschlagene Geldausgabe verarbeiten
        if (nachricht instanceof AtmMessage.DispenseFailed dispense) {
            return abhebungAbbrechen(dispense.txId());
        }

        // Unbekannte oder unerwartete Nachricht
        return new AtmMessage.Error("INVALID_MESSAGE");
    }

    // Kartennummer und PIN-Block überprüfen
    private AtmMessage authentifizieren(AtmMessage.Auth auth) {

        if (angemeldet) {
            return new AtmMessage.Error("ALREADY_AUTHENTICATED");
        }

        if (!testKarte.equals(auth.karte())) {
            return new AtmMessage.Error("INVALID_CARD");
        }

        if (!testPinBlock.equals(auth.pinBlock())) {
            return new AtmMessage.Error("INVALID_PIN");
        }

        angemeldet = true;

        return new AtmMessage.Ok();
    }

    // Aktuellen Kontostand zurückgeben
    private AtmMessage kontostandAbfragen() {

        return new AtmMessage.OkBalance(
                konto.getKontostandCent());
    }

    // Verfügbares Guthaben berechnen
    private int verfuegbaresGuthaben() {

        int reserviert = 0;

        // Alle offenen Transaktionen berücksichtigen
        for (Transaktion transaktion : transaktionen.values()) {

            if (transaktion.getKontoId() == konto.getKontoId()
                    && transaktion.istOffen()) {

                reserviert += transaktion.getBetragCent();
            }
        }

        // Reservierte Beträge vom Guthaben abziehen
        return konto.getKontostandCent() - reserviert;
    }

    // Geldabhebung genehmigen
    private AtmMessage abhebungGenehmigen(
            AtmMessage.Withdraw withdraw) {

        int betragCent = withdraw.betragCent();
        String txId = withdraw.txId();

        // Betrag überprüfen
        if (betragCent <= 0) {
            return new AtmMessage.Error("INVALID_AMOUNT");
        }

        // Transaktions-ID überprüfen
        if (txId == null || txId.isBlank()) {
            return new AtmMessage.Error("INVALID_TRANSACTION");
        }

        // Doppelte Transaktions-ID verhindern
        if (transaktionen.containsKey(txId)) {
            return new AtmMessage.Error("DUPLICATE_TRANSACTION");
        }

        // Verfügbares Guthaben überprüfen
        if (betragCent > verfuegbaresGuthaben()) {
            return new AtmMessage.Error("INSUFFICIENT_FUNDS");
        }

        // Neue Transaktion erstellen
        Transaktion transaktion = new Transaktion(
                txId,
                konto.getKontoId(),
                betragCent);

        // Transaktion speichern und Betrag damit reservieren
        transaktionen.put(txId, transaktion);

        // Abhebung genehmigen
        return new AtmMessage.OkApproved();
    }

    // Erfolgreiche Geldabhebung abschließen
    private AtmMessage abhebungAbschliessen(String txId) {

        // Transaktion anhand ihrer ID suchen
        Transaktion transaktion = transaktionen.get(txId);

        if (transaktion == null
                || transaktion.getKontoId() != konto.getKontoId()) {

            return new AtmMessage.Error("INVALID_TRANSACTION");
        }

        // Bereits abgeschlossene Transaktion bestätigen
        if (transaktion.getStatus()
                == Transaktion.Status.COMMITTED) {

            return new AtmMessage.OkCommitted();
        }

        // Abgebrochene Transaktionen nicht erneut ausführen
        if (!transaktion.istOffen()) {
            return new AtmMessage.Error("TRANSACTION_NOT_OPEN");
        }

        // Betrag endgültig vom Konto abbuchen
        boolean erfolgreich = konto.abbuchen(
                transaktion.getBetragCent());

        if (!erfolgreich) {
            return new AtmMessage.Error("DEBIT_FAILED");
        }

        // Transaktionsstatus aktualisieren
        transaktion.abschliessen();

        return new AtmMessage.OkCommitted();
    }

    // Fehlgeschlagene Geldabhebung abbrechen
    private AtmMessage abhebungAbbrechen(String txId) {

        // Transaktion suchen
        Transaktion transaktion = transaktionen.get(txId);

        if (transaktion == null
                || transaktion.getKontoId() != konto.getKontoId()) {

            return new AtmMessage.Error("INVALID_TRANSACTION");
        }

        // Bereits abgebrochene Transaktion bestätigen
        if (transaktion.getStatus()
                == Transaktion.Status.CANCELLED) {

            return new AtmMessage.OkCancelled();
        }

        // Nur offene Transaktionen abbrechen
        if (!transaktion.istOffen()) {
            return new AtmMessage.Error("TRANSACTION_NOT_OPEN");
        }

        // Transaktion abbrechen und Reservierung aufheben
        transaktion.abbrechen();

        return new AtmMessage.OkCancelled();
    }

    // Sitzung beenden
    private AtmMessage abmelden() {

        angemeldet = false;
        sitzungAktiv = false;

        return new AtmMessage.Ok();
    }
}