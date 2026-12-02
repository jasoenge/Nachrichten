package server;

import codec.AtmMessage;
import java.io.IOException;
public class ServerMain {
public static void main(String[] args) {

        // TCP-Server auf Port 5000 erstellen
        TCPServer tcpServer = new TCPServer(5000);

        // BankServer für die Verarbeitung der Nachrichten erstellen
        BankServer bankServer = new BankServer();

        try {

            // TCP-Server starten
            tcpServer.start();

            // Server dauerhaft laufen lassen
            while (true) {

                try {

                    // Auf einen Bankautomaten warten
                    tcpServer.accept();

                    // Neue Sitzung vorbereiten
                    bankServer.neueSitzung();

                    // Nachrichten während der Sitzung verarbeiten
                    while (bankServer.istSitzungAktiv()) {

                        AtmMessage nachricht;

                        try {

                            // Nachricht vom Client empfangen
                            nachricht = tcpServer.receive();

                        } catch (IllegalArgumentException e) {

                            // Ungültige Nachricht behandeln
                            tcpServer.send(
                                    new AtmMessage.Error("INVALID_MESSAGE"));

                            continue;
                        }

                        // Überprüfen, ob der Client die Verbindung beendet hat
                        if (nachricht == null) {
                            break;
                        }

                        // Nachricht durch den BankServer verarbeiten
                        AtmMessage antwort =
                                bankServer.verarbeiteNachricht(nachricht);

                        // Antwort an den Client senden
                        tcpServer.send(antwort);
                    }

                } catch (IOException e) {

                    // Kommunikationsfehler behandeln
                    System.out.println(
                            "Kommunikationsfehler: " + e.getMessage());

                } finally {

                    // Verbindung zum aktuellen Client schließen
                    tcpServer.disconnect();
                }
            }

        } catch (IOException e) {

            // Serverfehler behandeln
            System.out.println(
                    "Serverfehler: " + e.getMessage());

        } finally {

            // Gesamten Server beenden
            try {
                tcpServer.stop();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
