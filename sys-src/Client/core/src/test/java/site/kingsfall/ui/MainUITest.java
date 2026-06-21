package site.kingsfall.ui;

import org.json.JSONObject;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import site.kingsfall.ui.MainUI;

public class MainUITest {

@Test
void testCreatStartGameMessage() {

    JSONObject msg = MainUI.creatStartMsg(2,5);

    assertEquals("start_game",msg.getString("action"));

    assertEquals( 2,msg.getJSONObject("data").getInt("castleSkin"));

    assertEquals(5,msg.getJSONObject("data").getInt("unitSkin"));
    }
}
