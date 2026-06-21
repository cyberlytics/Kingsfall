package site.kingsfall.assets;

import com.badlogic.gdx.Gdx;
import org.junit.jupiter.api.Test;
import site.kingsfall.GdxTest;

import static org.junit.jupiter.api.Assertions.*;


public class AssetsTest extends GdxTest {

    @Test
    public void test() {
        Gdx.app.postRunnable(() -> {
            Assets.load();

            assertFalse(Assets.castles.isEmpty());
            assertFalse(Assets.units.isEmpty());
            assertNotNull(Assets.getMapTexture());

            Assets.dispose();
        });
    }
}
