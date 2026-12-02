package server;


import codec.AtmMessage;
import codec.MessageCodec;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TCPServer {

    // Attribute
    private final int port;
    private ServerSocket serverSocket;
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    // Konstruktor
    public TCPServer(int port) {
        this.port = port;
    }

    // Server starten
    public void start() throws IOException {

        serverSocket = new ServerSocket(port);

        System.out.println("Bank-Server gestartet.");
        System.out.println("Port: " + port);
    }

    // Auf eine Client-Verbindung warten
    public void accept() throws IOException {

        System.out.println("Warte auf Bankautomaten ...");

        socket = serverSocket.accept();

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

        System.out.println("Bankautomat verbunden!");
    }

    // Verbindung überprüfen
    private void verbindungPruefen() throws IOException {

        if (socket == null || socket.isClosed()
                || reader == null || writer == null) {

            throw new IOException("Keine aktive Verbindung.");
        }
    }

    // Nachricht an den Client senden
    public void send(AtmMessage nachricht) throws IOException {

        verbindungPruefen();

        // Nachrichtenobjekt in String umwandeln
        String encoded = MessageCodec.encode(nachricht);

        // Nachricht senden
        writer.println(encoded);

        // Sendefehler überprüfen
        if (writer.checkError()) {
            throw new IOException(
                    "Nachricht konnte nicht gesendet werden.");
        }
    }

    // Nachricht vom Client empfangen
    public AtmMessage receive() throws IOException {

        verbindungPruefen();

        // Nachricht einlesen
        String nachricht = reader.readLine();

        // Client hat die Verbindung beendet
        if (nachricht == null) {
            return null;
        }

        // String in Nachrichtenobjekt umwandeln
        return MessageCodec.decode(nachricht);
    }

    // Verbindung zum Client schließen
    public void disconnect() throws IOException {

        if (socket != null && !socket.isClosed()) {

            socket.close();

            System.out.println("Client-Verbindung geschlossen.");
        }
    }

    // Gesamten Server beenden
    public void stop() throws IOException {

        try {

            disconnect();

        } finally {

            if (serverSocket != null
                    && !serverSocket.isClosed()) {

                serverSocket.close();

                System.out.println("Server beendet.");
            }
        }
    }
}