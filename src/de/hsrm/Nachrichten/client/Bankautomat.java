package client;

import java.io.IOException;
import java.util.Scanner;

// Hauptklasse des Bankautomaten
public class Bankautomat {

    // TCP-Client für die Kommunikation mit dem Bank-Server
    private TCPClient client;

    // Scanner zum Einlesen der Benutzereingaben
    private Scanner scanner;

    // Konstruktor des Bankautomaten
    public Bankautomat(String host, int port) {
        client = new TCPClient(host, port);
        scanner = new Scanner(System.in);
    }

    // Bankautomaten starten
    public void start() {

        try {

            // Verbindung zum Bank-Server aufbauen
            client.connect();

            System.out.println("============================");
            System.out.println(" Willkommen bei der Bank");
            System.out.println("============================");

            // Anmeldung durchführen
            if (anmelden()) {

                // Hauptmenü bei erfolgreicher Anmeldung öffnen
                hauptmenue();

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

            // Scanner schließen
            scanner.close();
        }
    }

    // Kartennummer und PIN überprüfen lassen
    private boolean anmelden() throws IOException {

        // Kartennummer einlesen
        System.out.print("Kartennummer: ");
        String kartennummer = scanner.nextLine();

        // PIN einlesen
        System.out.print("PIN: ");
        String pin = scanner.nextLine();

        // Eingaben auf gültiges Format überprüfen
        if (!kartennummer.matches("[0-9]+")
                || !pin.matches("[0-9]+")) {

            System.out.println("Ungültige Eingabe.");
            return false;
        }

        // LOGIN-Nachricht an den Server senden
        client.send("LOGIN;" + kartennummer + ";" + pin);

        // Antwort des Servers empfangen
        String antwort = client.receive();

        // Überprüfen, ob die Anmeldung erfolgreich war
        if (antwort.equals("LOGIN_OK")) {

            System.out.println("Anmeldung erfolgreich!");
            return true;

        } else {

            return false;
        }
    }

    // Hauptmenü des Bankautomaten anzeigen
    private void hauptmenue() throws IOException {

        boolean aktiv = true;

        // Menü anzeigen, solange die Sitzung aktiv ist
        while (aktiv) {

            System.out.println("\n-------- HAUPTMENÜ --------");
            System.out.println("1. Kontostand abfragen");
            System.out.println("2. Geld abheben");
            System.out.println("3. Abmelden");
            System.out.println("---------------------------");

            System.out.print("Auswahl: ");

            // Benutzerauswahl einlesen
            String auswahl = scanner.nextLine();

            // Gewählte Aktion ausführen
            switch (auswahl) {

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
                    break;
            }
        }
    }

    // Aktuellen Kontostand vom Server abfragen
    private void kontostandAbfragen() throws IOException {

        // Anfrage an den Bank-Server senden
        client.send("BALANCE");

        // Antwort empfangen
        String antwort = client.receive();

        // Erfolgreiche Kontostandsabfrage überprüfen
        if (antwort.startsWith("BALANCE_OK;")) {

            // Nachricht in einzelne Bestandteile aufteilen
            String[] teile = antwort.split(";");

            if (teile.length == 2) {

                try {

                    // Kontostand in Cent auslesen
                    long kontostand = Long.parseLong(teile[1]);

                    // Kontostand in Euro umrechnen und ausgeben
                    System.out.printf(
                        "Kontostand: %.2f Euro%n",
                        kontostand / 100.0
                    );

                } catch (NumberFormatException e) {
                    System.out.println("Ungültiger Kontostand.");
                }

            } else {
                System.out.println("Ungültige Serverantwort.");
            }

        } else {
            System.out.println("Kontostand konnte nicht abgefragt werden.");
        }
    }

    // Geld vom Konto abheben
    private void geldAbheben() throws IOException {

        System.out.print("Gewünschter Betrag in ganzen Euro: ");

        // Betrag als String einlesen
        String eingabe = scanner.nextLine();

        long betrag;

        try {

            // Eingabe in eine Ganzzahl umwandeln
            betrag = Long.parseLong(eingabe);

        } catch (NumberFormatException e) {

            System.out.println("Bitte eine gültige Zahl eingeben.");
            return;
        }

        // Betrag auf Gültigkeit überprüfen
        if (betrag <= 0 || betrag > Long.MAX_VALUE / 100) {

            System.out.println("Ungültiger Betrag.");
            return;
        }

        // Euro in Cent umrechnen
        long betragInCent = betrag * 100;

        // Abhebungsanfrage an den Server senden
        client.send("WITHDRAW;" + betragInCent);

        // Antwort des Servers empfangen
        String antwort = client.receive();

        // Überprüfen, ob die Abhebung erfolgreich war
        if (antwort.equals("WITHDRAW_OK")) {

            System.out.println("Abhebung erfolgreich!");
            System.out.println("Bitte entnehmen Sie Ihr Geld.");

        } else if (antwort.equals("WITHDRAW_FAILED")) {

            System.out.println("Abhebung nicht möglich.");

        } else {

            System.out.println("Unerwartete Serverantwort.");
        }
    }

    // Sitzung beim Bank-Server beenden
    private void abmelden() throws IOException {

        // Abmeldenachricht senden
        client.send("LOGOUT");

        // Antwort des Servers empfangen
        String antwort = client.receive();

        if (antwort.equals("LOGOUT_OK")) {

            System.out.println("Erfolgreich abgemeldet.");
            System.out.println("Vielen Dank für Ihren Besuch!");

        } else {

            System.out.println("Abmeldung konnte nicht bestätigt werden.");
        }
    }

    // Startpunkt des Programms
    public static void main(String[] args) {

        // Bankautomaten erstellen
        Bankautomat automat = new Bankautomat("localhost", 5000);

        // Bankautomaten starten
        automat.start();
    }
}