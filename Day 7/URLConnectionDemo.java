import java.io.*;
import java.net.*;
import java.util.Date;

public class URLConnectionDemo {
    public static void main(String[] args) {
        try {
            URL url = new URL("https://www.example.com");
            URLConnection conn = url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            System.out.println("Content Type   : " + conn.getContentType());
            System.out.println("Content Length : " + conn.getContentLength());
            System.out.println("Date           : " + new Date(conn.getDate()));
            System.out.println("Last Modified  : " + new Date(conn.getLastModified()));
            System.out.println("\n--- Page Content Preview (First 10 Lines) ---");

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                String line;
                int count = 0;
                while ((line = reader.readLine()) != null && count < 10) {
                    System.out.println(line);
                    count++;
                }
            }
        } catch (Exception e) {
            System.out.println("Connection Error (Check Internet connection): " + e);
        }
    }
}
