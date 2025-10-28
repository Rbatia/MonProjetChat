import java.io.*;
import java.net.*;

public class ClientChat {
    public static void main(String[] args) {
        String host = "localhost"; // Adresse du serveur
        int port = 1234;           // Même port que le serveur

        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader console = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("Connecté au serveur de chat !");
            Thread listener = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException e) {
                    System.out.println("Déconnecté du serveur.");
                }
            });
            listener.start();

            String userInput;
            while ((userInput = console.readLine()) != null) {
                out.println(userInput);
            }

        } catch (IOException e) {
            System.out.println("Erreur client : " + e.getMessage());
        }
    }
}
