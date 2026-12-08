import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatServer {
    public static void main(String[] args) {
        int port = 8722;
        try (ServerSocket serverSocket = new ServerSocket(port);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Chat Server started on port " + port + ". Waiting for client...");
            try (Socket socket = serverSocket.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                System.out.println("Client connected! Type 'quit' to exit.");
                String incoming;
                while ((incoming = in.readLine()) != null) {
                    System.out.println("Client: " + incoming);
                    if ("quit".equalsIgnoreCase(incoming.trim())) {
                        out.println("Goodbye!");
                        break;
                    }
                    System.out.print("You (Server): ");
                    String reply = scanner.nextLine();
                    out.println(reply);
                    if ("quit".equalsIgnoreCase(reply.trim())) {
                        break;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Chat Server Error: " + e.getMessage());
        }
    }
}
