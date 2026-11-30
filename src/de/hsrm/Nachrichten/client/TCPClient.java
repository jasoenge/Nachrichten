package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TCPClient {

    // Attribute für die Serveradresse und Portnummer
    private String host;
    private int port;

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

        // Maximale Wartezeit beim Empfangen: 5 Sekunden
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

    // Nachricht an den Bank-Server senden
    public void send(String nachricht) throws IOException {
        writer.println(nachricht);

        // Überprüfen, ob beim Senden ein Fehler aufgetreten ist
        if (writer.checkError()) {
            throw new IOException("Nachricht konnte nicht gesendet werden.");
        }
    }

    // Antwort vom Bank-Server empfangen
    public String receive() throws IOException {

        String antwort = reader.readLine();

        // Überprüfen, ob der Server die Verbindung beendet hat
        if (antwort == null) {
            throw new IOException("Server hat die Verbindung beendet.");
        }

        return antwort;
    }

    // Verbindung zum Bank-Server schließen
    public void disconnect() throws IOException {

        if (socket != null) {
            socket.close();
            System.out.println("Verbindung geschlossen.");
        }
    }

    // Main-Methode zum Testen des TCP-Clients
    public static void main(String[] args) {

        // TCPClient-Objekt erstellen
        TCPClient client = new TCPClient("localhost", 5000);

        try {

            // Verbindung aufbauen
            client.connect();

            // Testnachricht senden
            client.send("LOGIN;123456;1234");

            // Antwort empfangen
            String antwort = client.receive();

            // Antwort ausgeben
            System.out.println("Serverantwort: " + antwort);

        } catch (IOException e) {

            // Kommunikationsfehler behandeln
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