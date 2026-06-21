package site.kingsfall.game;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import site.kingsfall.GdxTest;
import site.kingsfall.Main;

import static org.junit.jupiter.api.Assertions.*;

public class MainGameTest extends GdxTest {
    @Test
    public void test() {
        JSONObject startMsg = new JSONObject(String.format(
            "{'startTime': %s, 'players': 5, 'id': 0, 'unitSkins': '0,0,0,0,0', 'castleSkins': '0,0,0,0,0'}"
            , System.currentTimeMillis()));

        MainGame game = new MainGame(new Main(), startMsg);
    }
}
