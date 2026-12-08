import java.net.*;

public class UDPServer {
    public static void main(String[] args) {
        int port = 6000;
        try (DatagramSocket serverSocket = new DatagramSocket(port)) {
            byte[] receiveBuffer = new byte[1024];
            System.out.println("UDP Server Waiting on port " + port + "...");

            DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
            serverSocket.receive(receivePacket);

            String clientMsg = new String(receivePacket.getData(), 0, receivePacket.getLength());
            System.out.println("Client says: " + clientMsg);

            String reply = "Hello Client!";
            byte[] sendBuffer = reply.getBytes();
            InetAddress clientAddress = receivePacket.getAddress();
            int clientPort = receivePacket.getPort();

            DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, clientAddress, clientPort);
            serverSocket.send(sendPacket);
        } catch (Exception e) {
            System.out.println("UDP Server Error: " + e.getMessage());
        }
    }
}
