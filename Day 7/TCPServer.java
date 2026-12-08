import java.io.*;
import java.net.*;

public class TCPServer {
    public static void main(String[] args) {
        int port = 5000;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server waiting for client on port " + port + "...");

            try (Socket socket = serverSocket.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                System.out.println("Client connected!");
                String clientMessage = in.readLine();
                System.out.println("Client says: " + clientMessage);

                out.println("Hello Client! Message received.");
            }
        } catch (IOException e) {
            System.out.println("TCP Server Error: " + e.getMessage());
        }
    }
}
