package client;

import codec.AtmMessage;
import codec.MessageCodec;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TCPClient {

    // Attribute für Serveradresse und Portnummer
    private final String host;
    private final int port;

    // Attribute für die Netzwerkkommunikation
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    // Konstruktor des TCP-Clients
    public TCPClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    // Verbindung zum Bank-Server aufbauen
    public void connect() throws IOException {

        // Socket erstellen
        socket = new Socket(host, port);

        // Timeout von 5 Sekunden festlegen
        socket.setSoTimeout(5000);

        // Eingabestrom erstellen
        reader = new BufferedReader(
                new InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8));

        // Ausgabestrom erstellen
        writer = new PrintWriter(
                socket.getOutputStream(),
                true,
                StandardCharsets.UTF_8);

        System.out.println("Mit Bank-Server verbunden!");
    }

    // Überprüfen, ob eine Verbindung besteht
    private void verbindungPruefen() throws IOException {

        if (socket == null || socket.isClosed()
                || reader == null || writer == null) {

            throw new IOException("Keine aktive Verbindung.");
        }
    }

    // Nachricht an den Bank-Server senden
    public void send(AtmMessage nachricht) throws IOException {

        // Verbindung überprüfen
        verbindungPruefen();

        // Nachrichtenobjekt in einen String umwandeln
        String encoded = MessageCodec.encode(nachricht);

        // Nachricht an den Server senden
        writer.println(encoded);

        // Überprüfen, ob ein Sendefehler aufgetreten ist
        if (writer.checkError()) {
            throw new IOException(
                    "Nachricht konnte nicht gesendet werden.");
        }
    }

    // Nachricht vom Bank-Server empfangen
    public AtmMessage receive() throws IOException {

        // Verbindung überprüfen
        verbindungPruefen();

        // Nachricht als String empfangen
        String antwort = reader.readLine();

        // Überprüfen, ob der Server die Verbindung beendet hat
        if (antwort == null) {
            throw new IOException(
                    "Server hat die Verbindung beendet.");
        }

        try {

            // String in ein Nachrichtenobjekt umwandeln
            return MessageCodec.decode(antwort);

        } catch (IllegalArgumentException e) {

            // Ungültige Serverantwort behandeln
            throw new IOException(
                    "Ungültige Serverantwort.", e);
        }
    }

    // Verbindung zum Bank-Server schließen
    public void disconnect() throws IOException {

        if (socket != null && !socket.isClosed()) {

            socket.close();

            System.out.println("Verbindung geschlossen.");
        }
    }
}