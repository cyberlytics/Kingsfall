package site.kingsfall.ui;

import com.badlogic.gdx.Gdx;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import site.kingsfall.GdxTest;

public class LoginScreenTest extends GdxTest {

    @Test
    public void test() {
        LoginScreen loginScreen = new LoginScreen(mainApplication);

        Gdx.app.postRunnable(() -> {
            loginScreen.show();
            assertTrue(loginScreen.stage.getActors().size > 0);
        });
    }
}
