package client;

import java.io.IOException; //Ermöglicht die Behandlung von Ein- und Ausgabefehlern, beispielsweise bei einem Verbindungsabbruch.
import java.net.Socket; //Ermöglicht den Aufbau einer TCP-Verbindung zwischen Client und Server.

/**
 * Repräsentiert den TCP-Client des Bankautomaten.
 * Baut eine TCP-Verbindung zum Bank-Server auf.
 */
public class TCPClient {

    /**
     * Startet den TCP-Client und stellt eine Verbindung
     * zum Bank-Server her.
     *
     * @param args Kommandozeilenargumente
     */
    public static void main(String[]args){

        // Adresse des Bank-Servers
        String host = "localhost";
        
        // Portnummer des Bank-Servers
        int port = 5000;

        //TCP Verbindung aufbauen, dabei try versucht den folgenden Code auszuführen, Socket ist der Datentyp für Netzverbindung
        try (Socket socket = new Socket(host,port)){
            
             // Erfolgreiche Verbindung ausgeben
            System.out.println("Mit Bank-server verbunden!");

        }
        // Fehler beim Verbindungsaufbau behandeln
        catch (IOException e){
            System.out.println("Verbindung fehlgeschlagen");
            System.out.println(e.getMessage());
        }
    }
}
