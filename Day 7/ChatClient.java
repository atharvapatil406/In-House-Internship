import java.net.*;
import java.io.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) {
        String serverIP = "172.10.9.57"; 
        int port = 5000;

        try (Socket socket = new Socket(serverIP, port)) {
            System.out.println("Connected to Server at " + serverIP);

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            Scanner scanner = new Scanner(System.in);

            String msg, serverReply;
            while (true) {
                System.out.print("Atharva: ");
                msg = scanner.nextLine();
                out.println(msg);
                if (msg.equalsIgnoreCase("exit")) {
                    break;
                }
                serverReply = in.readLine();
                if (serverReply == null || serverReply.equalsIgnoreCase("exit")) {
                    System.out.println("Server closed the chat.");
                    break;
                }
                System.out.println("Ammar: " + serverReply);
            }

            scanner.close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}