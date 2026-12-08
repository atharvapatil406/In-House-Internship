import java.net.*;

public class URLDemo {
    public static void main(String[] args) {
        try {
            URL url = new URL("https://www.example.com:8080/courses/java/index.html?module=networking#top");
            System.out.println("Full URL   : " + url.toString());
            System.out.println("Protocol   : " + url.getProtocol());
            System.out.println("Host Name  : " + url.getHost());
            System.out.println("Port       : " + url.getPort());
            System.out.println("DefaultPort: " + url.getDefaultPort());
            System.out.println("Path       : " + url.getPath());
            System.out.println("Query      : " + url.getQuery());
            System.out.println("Reference  : " + url.getRef());
        } catch (MalformedURLException e) {
            System.out.println("Invalid URL: " + e);
        }
    }
}
