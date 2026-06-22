package site.kingsfall.network;

import org.junit.jupiter.api.Test;
import site.kingsfall.GdxTest;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLConnection;

public class ShopTest extends GdxTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        Shop.start();

        /*
        HttpURLConnection connection = (HttpURLConnection) new URI(String.format("http://localhost:%s", Shop.getPort())).toURL().openConnection();
        connection.connect();
        assertNotNull(connection);
        connection.disconnect();
         */

        Shop.close();
    }
}
