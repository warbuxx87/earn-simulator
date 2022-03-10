package simulator.util;

import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.util.Scanner;

public class NetworkingUtil {

    public static String getStringFromUrl(String url) throws IOException {
        URLConnection connection = new URL(url).openConnection();
        String response = "";
        try ( Scanner scanner = new Scanner(connection.getInputStream());) {
            response = scanner.useDelimiter("\\A").next();
        }
        return response;
    }
}
