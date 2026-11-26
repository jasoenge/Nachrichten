package client;

import java.io.IOException;
import java.net.Socket;

public class TCPClient {
    
    public static void main(String[]args){
        String host = "localhost";
        int port = 5000;

        try (Socket socket = new Socket(host,port)){
            System.out.println("Mit Bank-server verbunden!");

        } 
        catch (IOException e){
            System.out.println("Verbindung fehlgeschlagen");
        }
    }
}
