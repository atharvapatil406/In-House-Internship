import java.io.*;
import java.net.*;

public class TCPClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 5000;

        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            out.println("Hello Server!");
            String serverResponse = in.readLine();
            System.out.println("Server says: " + serverResponse);

        } catch (IOException e) {
            System.out.println("TCP Client Error (Start TCPServer first!): " + e.getMessage());
        }
    }
}
