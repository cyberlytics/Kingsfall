package site.kingsfall;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

public class MainTest extends GdxTest {
    @Test
    public void MsgEndGame() {
        Main main = new Main();
        JSONObject datamsg = new JSONObject(
        "{\"data\":{\"action\":\"game_over\"}}"
    );

    /*JSONObject msg=main.messageReceivedToEnd(datamsg);
        assertEquals("game_over",msg.getString("action"));
    
        */
    }
}
