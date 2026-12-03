package de.hsrm.nachrichten.server;

import de.hsrm.nachrichten.codec.AtmMessage;
import java.io.IOException;

public class ServerMain {

    public static void main(String[] args) {
        TCPServer tcpServer = new TCPServer(5000);
        BankServer bankServer = new BankServer();

        try {
            tcpServer.start();

            // Der Server bedient nacheinander beliebig viele Bankautomaten
            while (true) {
                try {
                    tcpServer.accept();
                    bankServer.neueSitzung();

                    while (bankServer.istSitzungAktiv()) {
                        AtmMessage nachricht;
                        try {
                            nachricht = tcpServer.receive();
                        } catch (IllegalArgumentException e) {
                            tcpServer.send(new AtmMessage.Error("INVALID_MESSAGE"));
                            continue;
                        }

                        if (nachricht == null) {
                            break; // Client hat die Verbindung beendet
                        }

                        System.out.println("Empfangen: " + nachricht);
                        AtmMessage antwort = bankServer.verarbeiteNachricht(nachricht);
                        tcpServer.send(antwort);
                        System.out.println("Gesendet:  " + antwort);
                    }
                } catch (IOException e) {
                    System.out.println("Kommunikationsfehler: " + e.getMessage());
                } finally {
                    tcpServer.disconnect();
                }
            }
        } catch (IOException e) {
            System.out.println("Serverfehler: " + e.getMessage());
        } finally {
            try {
                tcpServer.stop();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
