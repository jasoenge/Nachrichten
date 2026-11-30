package client;

import java.io.IOException;

// Testprogramm für die Kommunikation mit dem Bank-Server
public class BankautomatStub {

    public static void main(String[] args) {

        // TCP-Client mit Serveradresse und Port erstellen
        TCPClient client = new TCPClient("localhost", 5000);

        try {

            // Verbindung zum Bank-Server aufbauen
            client.connect();

            // Test 1: Anmeldung mit Kartennummer und PIN
            System.out.println("\n--- Test 1: Anmeldung ---");

            client.send("LOGIN;123456;1234");

            String antwort = client.receive();

            System.out.println("Serverantwort: " + antwort);

            // Weitere Tests nur bei erfolgreicher Anmeldung
            if (antwort.equals("LOGIN_OK")) {

                // Test 2: Kontostand abfragen
                System.out.println("\n--- Test 2: Kontostand ---");

                client.send("BALANCE");

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

                // Test 3: 100 Euro abheben
                System.out.println("\n--- Test 3: Geld abheben ---");

                client.send("WITHDRAW;10000");

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

                // Test 4: Kontostand erneut abfragen
                System.out.println("\n--- Test 4: Neuer Kontostand ---");

                client.send("BALANCE");

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

                // Test 5: Abhebung eines sehr hohen Betrags
                System.out.println("\n--- Test 5: Zu wenig Guthaben ---");

                client.send("WITHDRAW;100000000");

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

                // Test 6: Abmeldung
                System.out.println("\n--- Test 6: Abmeldung ---");

                client.send("LOGOUT");

                antwort = client.receive();

                System.out.println("Serverantwort: " + antwort);

            } else {

                // Weitere Tests bei fehlgeschlagener Anmeldung abbrechen
                System.out.println("Anmeldung fehlgeschlagen.");
            }

        } catch (IOException e) {

            // Fehler bei der Kommunikation behandeln
            System.out.println("Kommunikationsfehler.");
            System.out.println(e.getMessage());

        } finally {

            // Verbindung auch bei einem Fehler schließen
            try {
                client.disconnect();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}