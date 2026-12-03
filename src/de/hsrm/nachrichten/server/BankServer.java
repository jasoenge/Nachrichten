package de.hsrm.nachrichten.server;

import de.hsrm.nachrichten.codec.AtmMessage;
import java.util.HashMap;
import java.util.Map;

public class BankServer {

    private static final int MAX_PIN_VERSUCHE = 3;

    // Testdaten (später aus der Datenbank)
    private final String testKarte = "123456";
    private final String testPinBlock = "1234";
    private final Konto konto = new Konto(1, 50000); // 500 Euro

    // txId -> Transaktion, bleibt über mehrere Sitzungen erhalten,
    // damit eine Transaktionsnummer nicht zweimal abgebucht werden kann
    private final Map<String, Transaktion> transaktionen = new HashMap<>();

    private boolean angemeldet;
    private boolean sitzungAktiv;
    private int fehlversuche;

    public void neueSitzung() {
        angemeldet = false;
        sitzungAktiv = true;
        fehlversuche = 0;
    }

    public boolean istSitzungAktiv() {
        return sitzungAktiv;
    }

    public AtmMessage verarbeiteNachricht(AtmMessage nachricht) {
        if (nachricht instanceof AtmMessage.Auth auth) {
            return authentifizieren(auth);
        }
        if (nachricht instanceof AtmMessage.Quit) {
            sitzungAktiv = false;
            return new AtmMessage.Ok();
        }

        // BALANCE, WITHDRAW und DISPENSE erst nach erfolgreichem AUTH
        if (!angemeldet) {
            return new AtmMessage.Error("NOT_AUTHENTICATED");
        }

        if (nachricht instanceof AtmMessage.Balance) {
            return new AtmMessage.OkBalance(konto.getKontostandCent());
        }
        if (nachricht instanceof AtmMessage.Withdraw withdraw) {
            return abheben(withdraw);
        }
        if (nachricht instanceof AtmMessage.DispenseOk d) {
            return ausgabeBestaetigen(d.txId());
        }
        if (nachricht instanceof AtmMessage.DispenseFailed d) {
            return ausgabeAbbrechen(d.txId());
        }

        return new AtmMessage.Error("INVALID_MESSAGE");
    }

    private AtmMessage authentifizieren(AtmMessage.Auth auth) {
        if (testKarte.equals(auth.karte()) && testPinBlock.equals(auth.pinBlock())) {
            angemeldet = true;
            return new AtmMessage.Ok();
        }

        fehlversuche++;
        if (fehlversuche >= MAX_PIN_VERSUCHE) {
            sitzungAktiv = false; // nach drei Fehlversuchen wird die Sitzung beendet
        }
        return new AtmMessage.Error("BAD_PIN");
    }

    // Kontostand minus alle Beträge, die gerade reserviert sind
    private int verfuegbaresGuthaben() {
        int reserviert = 0;
        for (Transaktion t : transaktionen.values()) {
            if (t.getStatus() == Transaktion.Status.APPROVED) {
                reserviert += t.getBetragCent();
            }
        }
        return konto.getKontostandCent() - reserviert;
    }

    private AtmMessage abheben(AtmMessage.Withdraw withdraw) {
        if (transaktionen.containsKey(withdraw.txId())) {
            return new AtmMessage.Error("INVALID_TRANSACTION");
        }
        if (withdraw.betragCent() > verfuegbaresGuthaben()) {
            return new AtmMessage.Error("NO_FUNDS");
        }

        // Betrag wird reserviert, abgebucht wird erst bei DISPENSE OK
        transaktionen.put(withdraw.txId(), new Transaktion(withdraw.txId(), withdraw.betragCent()));
        return new AtmMessage.OkApproved();
    }

    private AtmMessage ausgabeBestaetigen(String txId) {
        Transaktion t = transaktionen.get(txId);
        if (t == null || t.getStatus() != Transaktion.Status.APPROVED) {
            return new AtmMessage.Error("INVALID_TRANSACTION");
        }

        konto.abbuchen(t.getBetragCent());
        t.setStatus(Transaktion.Status.COMMITTED);
        return new AtmMessage.OkCommitted();
    }

    private AtmMessage ausgabeAbbrechen(String txId) {
        Transaktion t = transaktionen.get(txId);
        if (t == null || t.getStatus() != Transaktion.Status.APPROVED) {
            return new AtmMessage.Error("INVALID_TRANSACTION");
        }

        // Reservierung aufheben, es wird nichts abgebucht
        t.setStatus(Transaktion.Status.CANCELLED);
        return new AtmMessage.OkCancelled();
    }
}
