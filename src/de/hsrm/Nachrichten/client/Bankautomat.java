package client;

import codec.AtmMessage;
import java.io.IOException;
import java.util.Scanner;
import java.util.UUID;

// Hauptklasse des Bankautomaten
public class Bankautomat {

    // Attribute
    private final TCPClient client;
    private final Scanner scanner;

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

                // Hauptmenü öffnen
                hauptmenue();

            } else {
                System.out.println("Anmeldung fehlgeschlagen.");
            }

        } catch (IOException e) {

            // Kommunikationsfehler behandeln
            System.out.println("Kommunikationsfehler.");
            System.out.println(e.getMessage());

        } finally {

            // Verbindung zum Server schließen
            try {
                client.disconnect();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }

            // Scanner schließen
            scanner.close();
        }
    }

    // Anmeldung beim Bank-Server
    private boolean anmelden() throws IOException {

        // Kartennummer einlesen
        System.out.print("Kartennummer: ");
        String karte = scanner.nextLine();

        // PIN einlesen
        System.out.print("PIN: ");
        String pin = scanner.nextLine();

        // Eingaben überprüfen
        if (!karte.matches("[0-9]+")
                || !pin.matches("[0-9]+")) {

            System.out.println("Ungültige Eingabe.");
            return false;
        }

        // Vorläufiger PIN-Block für Testzwecke
        String pinBlock = pin;

        // Authentifizierungsnachricht senden
        client.send(new AtmMessage.Auth(karte, pinBlock));

        // Antwort des Servers empfangen
        AtmMessage antwort = client.receive();

        // Erfolgreiche Anmeldung überprüfen
        if (antwort instanceof AtmMessage.Ok) {

            System.out.println("Anmeldung erfolgreich!");
            return true;

        } else if (antwort instanceof AtmMessage.Error error) {

            System.out.println("Fehler: " + error.grund());
            return false;
        }

        throw new IOException("Unerwartete Serverantwort.");
    }

    // Hauptmenü anzeigen
    private void hauptmenue() throws IOException {

        boolean aktiv = true;

        // Menü wiederholen, solange die Sitzung aktiv ist
        while (aktiv) {

            System.out.println("\n-------- HAUPTMENÜ --------");
            System.out.println("1. Kontostand abfragen");
            System.out.println("2. Geld abheben");
            System.out.println("3. Abmelden");
            System.out.println("---------------------------");

            System.out.print("Auswahl: ");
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

    // Kontostand vom Bank-Server abfragen
    private void kontostandAbfragen() throws IOException {

        // Kontostandsanfrage senden
        client.send(new AtmMessage.Balance());

        // Serverantwort empfangen
        AtmMessage antwort = client.receive();

        // Antwort überprüfen
        if (antwort instanceof AtmMessage.OkBalance balance) {

            // Kontostand in Euro umrechnen
            double kontostand = balance.kontostandCent() / 100.0;

            System.out.printf(
                    "Kontostand: %.2f Euro%n", kontostand);

        } else if (antwort instanceof AtmMessage.Error error) {

            System.out.println("Fehler: " + error.grund());

        } else {

            throw new IOException("Unerwartete Serverantwort.");
        }
    }

    // Geldabhebung durchführen
    private void geldAbheben() throws IOException {

        System.out.print("Gewünschter Betrag in ganzen Euro: ");

        String eingabe = scanner.nextLine();

        int betrag;

        try {

            // Eingabe in eine Ganzzahl umwandeln
            betrag = Integer.parseInt(eingabe);

        } catch (NumberFormatException e) {

            System.out.println("Ungültiger Betrag.");
            return;
        }

        // Betrag überprüfen und Zahlenüberlauf verhindern
        if (betrag <= 0 || betrag > Integer.MAX_VALUE / 100) {

            System.out.println("Ungültiger Betrag.");
            return;
        }

        // Betrag in Cent umrechnen
        int betragCent = betrag * 100;

        // Eindeutige Transaktions-ID erstellen
        String txId = UUID.randomUUID().toString();

        // Abhebungsanfrage senden
        client.send(new AtmMessage.Withdraw(betragCent, txId));

        // Antwort des Servers empfangen
        AtmMessage antwort = client.receive();

        // Überprüfen, ob die Abhebung genehmigt wurde
        if (antwort instanceof AtmMessage.OkApproved) {

            System.out.println("Abhebung genehmigt.");

            // Geldausgabe simulieren
            boolean erfolgreich = geldAusgeben(betragCent);

            try {

                // Ergebnis der Geldausgabe an Server senden
                if (erfolgreich) {

                    client.send(new AtmMessage.DispenseOk(txId));

                } else {

                    client.send(new AtmMessage.DispenseFailed(txId));
                }

                // Abschließende Serverantwort empfangen
                AtmMessage ergebnis = client.receive();

                // Ergebnis der Transaktion überprüfen
                if (erfolgreich
                        && ergebnis instanceof AtmMessage.OkCommitted) {

                    System.out.println("Transaktion abgeschlossen.");

                } else if (!erfolgreich
                        && ergebnis instanceof AtmMessage.OkCancelled) {

                    System.out.println("Transaktion abgebrochen.");
                    System.out.println("Es wurde kein Geld ausgegeben.");

                } else if (ergebnis instanceof AtmMessage.Error error) {

                    throw new IOException(
                            "Transaktionsfehler: " + error.grund());

                } else {

                    throw new IOException(
                            "Unerwartete Transaktionsantwort.");
                }

            } catch (IOException e) {

                // Unklaren Transaktionsstatus behandeln
                System.out.println("Transaktionsstatus unklar.");
                System.out.println("Transaktions-ID: " + txId);
                System.out.println("Abhebung nicht erneut ausführen.");

                throw e;
            }

        } else if (antwort instanceof AtmMessage.Error error) {

            System.out.println("Abhebung nicht möglich.");
            System.out.println("Grund: " + error.grund());

        } else {

            throw new IOException("Unerwartete Serverantwort.");
        }
    }

    // Geldausgabe simulieren
    private boolean geldAusgeben(int betragCent) {

        System.out.println("\n--- Simulation der Geldausgabe ---");
        System.out.println("1. Erfolgreiche Geldausgabe");
        System.out.println("2. Fehlgeschlagene Geldausgabe");

        while (true) {

            System.out.print("Auswahl: ");
            String auswahl = scanner.nextLine();

            if (auswahl.equals("1")) {

                System.out.printf(
                        "%.2f Euro wurden ausgegeben.%n",
                        betragCent / 100.0);

                return true;

            } else if (auswahl.equals("2")) {

                System.out.println("Fehler bei der Geldausgabe.");

                return false;

            } else {

                System.out.println("Ungültige Auswahl.");
            }
        }
    }

    // Sitzung beim Bank-Server beenden
    private void abmelden() throws IOException {

        // Abmeldenachricht senden
        client.send(new AtmMessage.Quit());

        // Serverantwort empfangen
        AtmMessage antwort = client.receive();

        if (antwort instanceof AtmMessage.Ok) {

            System.out.println("Erfolgreich abgemeldet.");
            System.out.println("Vielen Dank für Ihren Besuch!");

        } else if (antwort instanceof AtmMessage.Error error) {

            System.out.println("Fehler: " + error.grund());

        } else {

            throw new IOException("Unerwartete Serverantwort.");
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