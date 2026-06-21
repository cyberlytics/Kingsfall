package site.kingsfall.network;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLConnection;

public class ShopTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        Shop.start();

        URLConnection connection = new URI(String.format("http://localhost:%s", Shop.getPort())).toURL().openConnection();
        assertNotNull(connection);

        Shop.close();
    }
}
