import java.io.*;
import java.net.*;
import java.util.*;

public class ServeurChat {
    private static final int PORT = 1234; // Port du serveur
    private static List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("Serveur en attente de connexions sur le port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            int clientId = 1;
            while (true) {
                Socket socket = serverSocket.accept(); // attendre un client
                System.out.println("Nouveau client connecté : " + socket);
                ClientHandler clientHandler = new ClientHandler(socket, clientId++);
                clients.add(clientHandler);
                new Thread(clientHandler).start(); // Thread pour ce client
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Classe interne pour gérer chaque client
    static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private int id;

        public ClientHandler(Socket socket, int id) {
            this.socket = socket;
            this.id = id;
        }

        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out.println("Bienvenue ! Vous êtes le client n°" + id);
                String message;
                while ((message = in.readLine()) != null) {
                    if (message.contains(":")) {
                        // message direct
                        String[] parts = message.split(":", 2);
                        try {
                            int targetId = Integer.parseInt(parts[0]);
                            String msg = parts[1];
                            sendToClient(targetId, "Client " + id + " → " + msg);
                        } catch (Exception e) {
                            out.println("Format invalide. Utilisez N:message");
                        }
                    } else {
                        // broadcast
                        broadcast("Client " + id + " → " + message, id);
                    }
                }
            } catch (IOException e) {
                System.out.println("Client " + id + " déconnecté.");
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        private void broadcast(String message, int senderId) {
            for (ClientHandler c : clients) {
                if (c.id != senderId) {
                    c.out.println(message);
                }
            }
        }

        private void sendToClient(int targetId, String message) {
            for (ClientHandler c : clients) {
                if (c.id == targetId) {
                    c.out.println(message);
                }
            }
        }
    }
}
