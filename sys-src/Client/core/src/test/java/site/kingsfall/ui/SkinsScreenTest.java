package site.kingsfall.ui;

import com.badlogic.gdx.Gdx;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import site.kingsfall.GdxTest;

import static org.junit.jupiter.api.Assertions.*;

public class SkinsScreenTest extends GdxTest {

    @Test
    public void test() {
        SkinsScreen skinsScreen = new SkinsScreen(mainApplication);

        Gdx.app.postRunnable(() -> {
            skinsScreen.show();
            assertTrue(skinsScreen.stage.getActors().size > 0);

            skinsScreen.messageReceived(new JSONObject("{'data': {'castleSkins': 10, 'unitSkins': 5}}"));
        });
    }
}
