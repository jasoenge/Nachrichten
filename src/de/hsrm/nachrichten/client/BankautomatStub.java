package de.hsrm.nachrichten.client;

import de.hsrm.nachrichten.codec.AtmMessage;
import java.io.IOException;

// Spielt einen festen Ablauf gegen den Bank-Server ab (ohne Benutzereingaben)
public class BankautomatStub {

    private static final TCPClient client = new TCPClient("localhost", 5000);

    private static AtmMessage sende(AtmMessage nachricht) throws IOException {
        System.out.println("GA -> ZR: " + nachricht);
        client.send(nachricht);
        AtmMessage antwort = client.receive();
        System.out.println("ZR -> GA: " + antwort);
        return antwort;
    }

    public static void main(String[] args) {
        try {
            client.connect();

            System.out.println("\n--- Falsche PIN ---");
            sende(new AtmMessage.Auth("123456", "0000"));

            System.out.println("\n--- Anmeldung ---");
            AtmMessage antwort = sende(new AtmMessage.Auth("123456", "1234"));
            if (!(antwort instanceof AtmMessage.Ok)) {
                System.out.println("Anmeldung fehlgeschlagen.");
                return;
            }

            System.out.println("\n--- Kontostand ---");
            sende(new AtmMessage.Balance());

            System.out.println("\n--- 100 Euro abheben ---");
            String txId1 = "T" + System.currentTimeMillis();
            antwort = sende(new AtmMessage.Withdraw(10000, txId1));
            if (antwort instanceof AtmMessage.OkApproved) {
                sende(new AtmMessage.DispenseOk(txId1));
            }
            sende(new AtmMessage.Balance());

            System.out.println("\n--- 50 Euro abheben, Ausgabe schlägt fehl ---");
            String txId2 = "T" + (System.currentTimeMillis() + 1);
            antwort = sende(new AtmMessage.Withdraw(5000, txId2));
            if (antwort instanceof AtmMessage.OkApproved) {
                sende(new AtmMessage.DispenseFailed(txId2));
            }
            sende(new AtmMessage.Balance());

            System.out.println("\n--- Zu wenig Guthaben ---");
            sende(new AtmMessage.Withdraw(10000000, "T" + (System.currentTimeMillis() + 2)));

            System.out.println("\n--- Gleiche Transaktion nochmal bestätigen ---");
            sende(new AtmMessage.DispenseOk(txId1));

            System.out.println("\n--- Abmelden ---");
            sende(new AtmMessage.Quit());

        } catch (IOException e) {
            System.out.println("Kommunikationsfehler: " + e.getMessage());
        } finally {
            try {
                client.disconnect();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
