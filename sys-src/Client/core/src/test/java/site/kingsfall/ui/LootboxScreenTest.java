package site.kingsfall.ui;

import com.badlogic.gdx.Gdx;
import org.junit.jupiter.api.Test;
import site.kingsfall.GdxTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class LootboxScreenTest extends GdxTest {

    @Test
    public void test() {
        LootboxScreen lootboxScreen = new LootboxScreen(mainApplication);

        Gdx.app.postRunnable(() -> {
            lootboxScreen.show();
            lootboxScreen.render(0.05f);
            assertTrue(lootboxScreen.stage.getActors().size > 0);
        });
    }
}
