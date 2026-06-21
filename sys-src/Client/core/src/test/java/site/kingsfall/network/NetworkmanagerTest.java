package site.kingsfall.network;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class NetworkmanagerTest {

    @Test
    public void testServerConnection() {
        Networkmanager nwm = new Networkmanager();
        assertDoesNotThrow(nwm::connect);
    }

    @Test
    public void testActionFunctionality() {
        Networkmanager nwm = new Networkmanager();
        String[] result = new String[] {"Start"};

        nwm.registerReceiver("test", (msg) -> result[0] = "works");

        nwm.onMessageReceived(new JSONObject("{'action': '.'}"));
        assertNotEquals("works", result[0]);

        nwm.onMessageReceived(new JSONObject("{'action': 'test'}"));
        assertEquals("works", result[0]);
    }

    @Test
    public void testNoAction() {
        Networkmanager nwm = new Networkmanager();
        assertThrows(RuntimeException.class, () -> nwm.sendMsg(new JSONObject()));
    }
}
