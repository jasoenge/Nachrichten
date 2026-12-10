package de.hsrm.nachrichten.codec;

/**
 * Alle Nachrichten des Protokolls zwischen Geldautomat (Client) und Bankserver.
 *
 * Jede Nachricht ist ein eigener Record, der dieses Interface implementiert.
 * So kann der Codec mit instanceof erkennen, um welche Nachricht es sich handelt,
 * und die Felder typsicher auslesen. Records liefern equals() automatisch mit,
 * deshalb lassen sich Nachrichten in den Tests direkt vergleichen.
 *
 * Beträge werden in Cent als int übertragen, damit keine Rundungsfehler
 * wie bei Kommazahlen entstehen.
 */
public interface AtmMessage {

    // ---------- Anfragen: Geldautomat -> Server ----------

    /** Anmeldung mit Kartennummer und verschlüsseltem PIN-Block. Text: "AUTH <karte> <pinBlock>" */
    record Auth(String karte, String pinBlock) implements AtmMessage {
    }

    /** Abfrage des Kontostands. Text: "BALANCE" */
    record Balance() implements AtmMessage {
    }

    /** Auszahlungswunsch über einen Betrag in Cent mit eindeutiger Transaktions-ID. Text: "WITHDRAW <betragCent> <txId>" */
    record Withdraw(int betragCent, String txId) implements AtmMessage {
    }

    /** Meldung, dass das Geld für die Transaktion ausgegeben wurde. Text: "DISPENSE <txId> OK" */
    record DispenseOk(String txId) implements AtmMessage {
    }

    /** Meldung, dass die Geldausgabe fehlgeschlagen ist (Server soll stornieren). Text: "DISPENSE <txId> FAILED" */
    record DispenseFailed(String txId) implements AtmMessage {
    }

    /** Beenden der Sitzung. Text: "QUIT" */
    record Quit() implements AtmMessage {
    }

    // ---------- Antworten: Server -> Geldautomat ----------

    /** Allgemeine Bestätigung, z. B. nach erfolgreichem AUTH oder QUIT. Text: "OK" */
    record Ok() implements AtmMessage {
    }

    /** Antwort auf BALANCE mit dem Kontostand in Cent. Text: "OK <kontostandCent>" */
    record OkBalance(int kontostandCent) implements AtmMessage {
    }

    /** Antwort auf WITHDRAW: Auszahlung ist genehmigt, Geld darf ausgegeben werden. Text: "OK APPROVED" */
    record OkApproved() implements AtmMessage {
    }

    /** Antwort auf DISPENSE OK: Buchung ist endgültig durchgeführt. Text: "OK COMMITTED" */
    record OkCommitted() implements AtmMessage {
    }

    /** Antwort auf DISPENSE FAILED: Buchung wurde zurückgenommen. Text: "OK CANCELLED" */
    record OkCancelled() implements AtmMessage {
    }

    /** Fehlermeldung mit Grund, z. B. BAD_PIN oder NO_FUNDS. Text: "ERROR <grund>" */
    record Error(String grund) implements AtmMessage {
    }
}
