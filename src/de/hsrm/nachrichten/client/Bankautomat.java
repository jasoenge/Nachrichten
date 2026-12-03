package de.hsrm.nachrichten.client;

import de.hsrm.nachrichten.codec.AtmMessage;
import java.io.IOException;
import java.util.Scanner;

public class Bankautomat {

    private static final int MAX_PIN_VERSUCHE = 3;
    private static final int MAX_BETRAG_EURO = 1000;

    private final TCPClient client;
    private final Scanner scanner = new Scanner(System.in);

    public Bankautomat(String host, int port) {
        client = new TCPClient(host, port);
    }

    public void start() {
        try {
            client.connect();

            System.out.println("============================");
            System.out.println(" Willkommen bei der Bank");
            System.out.println("============================");

            if (anmelden()) {
                hauptmenue();
            } else {
                System.out.println("Karte wird einbehalten. Bitte wenden Sie sich an Ihre Bank.");
            }
        } catch (IOException e) {
            System.out.println("Kommunikationsfehler: " + e.getMessage());
        } finally {
            try {
                client.disconnect();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
            scanner.close();
        }
    }

    private boolean anmelden() throws IOException {
        System.out.print("Kartennummer: ");
        String karte = scanner.nextLine().trim();

        for (int versuch = 1; versuch <= MAX_PIN_VERSUCHE; versuch++) {
            System.out.print("PIN: ");
            String pin = scanner.nextLine().trim();

            // Im Lehrbeispiel wird die PIN direkt als PIN-Block geschickt (eigentlich verschlüsselt)
            client.send(new AtmMessage.Auth(karte, pin));
            AtmMessage antwort = client.receive();

            if (antwort instanceof AtmMessage.Ok) {
                System.out.println("Anmeldung erfolgreich!");
                return true;
            }
            if (antwort instanceof AtmMessage.Error error) {
                System.out.println("Fehler: " + error.grund() + " (Versuch " + versuch + " von " + MAX_PIN_VERSUCHE + ")");
            }
        }
        return false;
    }

    private void hauptmenue() throws IOException {
        boolean aktiv = true;

        while (aktiv) {
            System.out.println("\n-------- HAUPTMENÜ --------");
            System.out.println("1. Kontostand abfragen");
            System.out.println("2. Geld abheben");
            System.out.println("3. Abmelden");
            System.out.print("Auswahl: ");

            switch (scanner.nextLine().trim()) {
                case "1":
                    kontostandAbfragen();
                    break;
                case "2":
                    geldAbheben();
                    break;
                case "3":
                    abmelden();
                    aktiv = false;
                    break;
                default:
                    System.out.println("Ungültige Auswahl.");
            }
        }
    }

    private void kontostandAbfragen() throws IOException {
        client.send(new AtmMessage.Balance());
        AtmMessage antwort = client.receive();

        if (antwort instanceof AtmMessage.OkBalance balance) {
            System.out.printf("Kontostand: %.2f Euro%n", balance.kontostandCent() / 100.0);
        } else if (antwort instanceof AtmMessage.Error error) {
            System.out.println("Fehler: " + error.grund());
        }
    }

    private void geldAbheben() throws IOException {
        System.out.print("Betrag in ganzen Euro (max. " + MAX_BETRAG_EURO + "): ");

        int betrag;
        try {
            betrag = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Ungültiger Betrag.");
            return;
        }
        if (betrag <= 0 || betrag > MAX_BETRAG_EURO) {
            System.out.println("Ungültiger Betrag.");
            return;
        }

        int betragCent = betrag * 100;
        String txId = "T" + System.currentTimeMillis();

        client.send(new AtmMessage.Withdraw(betragCent, txId));
        AtmMessage antwort = client.receive();

        if (antwort instanceof AtmMessage.Error error) {
            System.out.println("Abhebung nicht möglich: " + error.grund());
            return;
        }
        if (!(antwort instanceof AtmMessage.OkApproved)) {
            System.out.println("Unerwartete Antwort: " + antwort);
            return;
        }

        System.out.println("Abhebung genehmigt.");

        if (geldAusgeben(betrag)) {
            client.send(new AtmMessage.DispenseOk(txId));
        } else {
            client.send(new AtmMessage.DispenseFailed(txId));
        }

        AtmMessage ergebnis = client.receive();
        if (ergebnis instanceof AtmMessage.OkCommitted) {
            System.out.println("Transaktion abgeschlossen.");
        } else if (ergebnis instanceof AtmMessage.OkCancelled) {
            System.out.println("Transaktion abgebrochen, es wurde nichts abgebucht.");
        } else {
            System.out.println("Fehler bei der Transaktion: " + ergebnis);
        }
    }

    // Simuliert die Geldausgabe, da wir keine echte Hardware haben
    private boolean geldAusgeben(int betrag) {
        System.out.println("\n--- Simulation der Geldausgabe ---");
        System.out.println("1. Geldausgabe erfolgreich");
        System.out.println("2. Geldausgabe fehlgeschlagen");

        while (true) {
            System.out.print("Auswahl: ");
            String auswahl = scanner.nextLine().trim();

            if (auswahl.equals("1")) {
                System.out.println(betrag + " Euro wurden ausgegeben.");
                return true;
            }
            if (auswahl.equals("2")) {
                System.out.println("Fehler bei der Geldausgabe.");
                return false;
            }
            System.out.println("Ungültige Auswahl.");
        }
    }

    private void abmelden() throws IOException {
        client.send(new AtmMessage.Quit());
        AtmMessage antwort = client.receive();

        if (antwort instanceof AtmMessage.Ok) {
            System.out.println("Erfolgreich abgemeldet. Vielen Dank für Ihren Besuch!");
        } else {
            System.out.println("Fehler beim Abmelden: " + antwort);
        }
    }

    public static void main(String[] args) {
        new Bankautomat("localhost", 5000).start();
    }
}
