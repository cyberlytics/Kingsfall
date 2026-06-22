package site.kingsfall.ui;

import com.badlogic.gdx.Gdx;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import site.kingsfall.GdxTest;
import site.kingsfall.game.MainGame;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameUITest extends GdxTest {

    @Test
    public void test() {
        JSONObject startMsg = new JSONObject(String.format(
            "{'startTime': %s, 'players': 5, 'id': 0, 'unitSkins': '0,0,0,0,0', 'castleSkins': '0,0,0,0,0'}"
            , System.currentTimeMillis()));

        Gdx.app.postRunnable(() -> {
            GameUi gameUi = new GameUi(new MainGame(mainApplication, startMsg));
            assertTrue(gameUi.getChildren().size > 0);
        });
    }
}
