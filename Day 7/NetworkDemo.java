import java.net.*;

public class NetworkDemo {
    public static void main(String[] args) {
        System.out.println("Java Networking Package");
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            System.out.println("Machine Name : " + localHost.getHostName());
            System.out.println("Loopback Addr: " + InetAddress.getLoopbackAddress());
        } catch (UnknownHostException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
