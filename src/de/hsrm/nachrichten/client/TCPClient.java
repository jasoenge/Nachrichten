package de.hsrm.nachrichten.client;

import de.hsrm.nachrichten.codec.AtmMessage;
import de.hsrm.nachrichten.codec.MessageCodec;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TCPClient {

    private final String host;
    private final int port;

    private Socket socket;
    private BufferedReader reader;
    private BufferedWriter writer;

    public TCPClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        socket = new Socket(host, port);
        socket.setSoTimeout(5000);

        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));

        System.out.println("Mit Bank-Server verbunden!");
    }

    public void send(AtmMessage nachricht) throws IOException {
        writer.write(MessageCodec.encode(nachricht));
        writer.write("\r\n"); // CRLF laut Protokoll
        writer.flush();
    }

    public AtmMessage receive() throws IOException {
        String antwort = reader.readLine();
        if (antwort == null) {
            throw new IOException("Server hat die Verbindung beendet.");
        }

        try {
            return MessageCodec.decode(antwort);
        } catch (IllegalArgumentException e) {
            throw new IOException("Ungültige Serverantwort: " + antwort);
        }
    }

    public void disconnect() throws IOException {
        if (socket != null && !socket.isClosed()) {
            socket.close();
            System.out.println("Verbindung geschlossen.");
        }
    }
}
