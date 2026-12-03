package de.hsrm.nachrichten.server;

import de.hsrm.nachrichten.codec.AtmMessage;
import de.hsrm.nachrichten.codec.MessageCodec;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TCPServer {

    private final int port;
    private ServerSocket serverSocket;
    private Socket socket;
    private BufferedReader reader;
    private BufferedWriter writer;

    public TCPServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("Bank-Server gestartet auf Port " + port);
    }

    public void accept() throws IOException {
        System.out.println("Warte auf Bankautomaten ...");
        socket = serverSocket.accept();

        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));

        System.out.println("Bankautomat verbunden!");
    }

    public void send(AtmMessage nachricht) throws IOException {
        writer.write(MessageCodec.encode(nachricht));
        writer.write("\r\n"); // CRLF laut Protokoll
        writer.flush();
    }

    // Gibt null zurück, wenn der Client die Verbindung beendet hat
    public AtmMessage receive() throws IOException {
        String nachricht = reader.readLine();
        if (nachricht == null) {
            return null;
        }
        return MessageCodec.decode(nachricht);
    }

    public void disconnect() throws IOException {
        if (socket != null && !socket.isClosed()) {
            socket.close();
            System.out.println("Client-Verbindung geschlossen.");
        }
    }

    public void stop() throws IOException {
        disconnect();
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
            System.out.println("Server beendet.");
        }
    }
}
