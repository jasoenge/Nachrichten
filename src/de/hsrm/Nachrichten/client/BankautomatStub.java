package client;

import codec.AtmMessage;
import java.io.IOException;
import java.util.UUID;

// Testprogramm für die Kommunikation mit dem Bank-Server
public class BankautomatStub {

    public static void main(String[] args) {

        // TCP-Client erstellen
        TCPClient client = new TCPClient("localhost", 5000);

        try {

            // Verbindung zum Bank-Server aufbauen
            client.connect();

            // Test 1: Anmeldung
            System.out.println("\n--- Test 1: Anmeldung ---");

            client.send(new AtmMessage.Auth("123456", "1234"));

            AtmMessage antwort = client.receive();

            System.out.println("Serverantwort: " + antwort);

            // Weitere Tests nur bei erfolgreicher Anmeldung
            if (antwort instanceof AtmMessage.Ok) {

                // Test 2: Kontostand abfragen
                System.out.println("\n--- Test 2: Kontostand ---");

                client.send(new AtmMessage.Balance());

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

                // Test 3: Erfolgreiche Geldabhebung
                System.out.println("\n--- Test 3: Geld abheben ---");

                // Eindeutige Transaktions-ID erstellen
                String txId = UUID.randomUUID().toString();

                // Abhebung von 100 Euro beantragen
                client.send(new AtmMessage.Withdraw(10000, txId));

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

                // Überprüfen, ob die Abhebung genehmigt wurde
                if (antwort instanceof AtmMessage.OkApproved) {

                    // Erfolgreiche Geldausgabe simulieren
                    client.send(new AtmMessage.DispenseOk(txId));

                    antwort = client.receive();

                    System.out.println("Serverantwort: " + antwort);
                }

                // Test 4: Neuen Kontostand abfragen
                System.out.println("\n--- Test 4: Neuer Kontostand ---");

                client.send(new AtmMessage.Balance());

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

                // Test 5: Fehlgeschlagene Geldausgabe
                System.out.println("\n--- Test 5: Ausgabefehler ---");

                // Neue Transaktions-ID erstellen
                String txId2 = UUID.randomUUID().toString();

                // Abhebung von 50 Euro beantragen
                client.send(new AtmMessage.Withdraw(5000, txId2));

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

                if (antwort instanceof AtmMessage.OkApproved) {

                    // Fehlgeschlagene Geldausgabe simulieren
                    client.send(new AtmMessage.DispenseFailed(txId2));

                    antwort = client.receive();

                    System.out.println("Serverantwort: " + antwort);
                }

                // Test 6: Kontostand nach Ausgabefehler
                System.out.println("\n--- Test 6: Kontostand ---");

                client.send(new AtmMessage.Balance());

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

                // Test 7: Nicht genügend Guthaben
                System.out.println("\n--- Test 7: Zu wenig Guthaben ---");

                String txId3 = UUID.randomUUID().toString();

                client.send(new AtmMessage.Withdraw(100000000, txId3));

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

                // Falls die Abhebung unerwartet genehmigt wird,
                // wird keine Geldausgabe durchgeführt
                if (antwort instanceof AtmMessage.OkApproved) {

                    client.send(new AtmMessage.DispenseFailed(txId3));

                    antwort = client.receive();

                    System.out.println("Serverantwort: " + antwort);
                }

                // Test 8: Abmeldung
                System.out.println("\n--- Test 8: Abmeldung ---");

                client.send(new AtmMessage.Quit());

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

            } else {

                System.out.println("Anmeldung fehlgeschlagen.");
            }

        } catch (IOException e) {

            // Kommunikationsfehler behandeln
            System.out.println("Kommunikationsfehler.");
            System.out.println(e.getMessage());

        } finally {

            // Verbindung zum Bank-Server schließen
            try {
                client.disconnect();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}