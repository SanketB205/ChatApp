import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public class ChatServer {
    private static final int PORT = 8080;
    
    // Thread-safe set to manage connected clients.
    // Using CopyOnWriteArraySet to allow iteration while modifying without built-in locks or ConcurrentModificationException
    private static Set<PrintWriter> clientWriters = new CopyOnWriteArraySet<>();

    public static void main(String[] args) {
        System.out.println("=== Chat Server is listening on port " + PORT + " ===");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            // Server keeps running and waiting for clients
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress().getHostAddress());

                // Pass the client socket to a new thread to handle multiple clients concurrently
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                Thread thread = new Thread(clientHandler);
                thread.start();
            }
        } catch (IOException e) {
            System.err.println("Server exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * ClientHandler implements Runnable to handle communication with a single client.
     */
    private static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                // Initialize I/O streams
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // Add client's output stream to the broadcast set
                clientWriters.add(out);

                String message;
                // Keep reading messages as long as the client is connected
                while ((message = in.readLine()) != null) {
                    System.out.println("Received: " + message);
                    // Broadcast message to all connected clients
                    broadcast(message);
                }
            } catch (IOException e) {
                System.out.println("Client handler exception: " + e.getMessage() + " (Client might have forcefully disconnected)");
            } finally {
                // Cleanup when client disconnects or an error occurs
                if (out != null) {
                    clientWriters.remove(out);
                }
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                System.out.println("A client has disconnected.");
            }
        }
    }

    /**
     * Broadcasts a message to all connected clients using their PrintWriters.
     */
    private static void broadcast(String message) {
        for (PrintWriter writer : clientWriters) {
            writer.println(message);
        }
    }
}
