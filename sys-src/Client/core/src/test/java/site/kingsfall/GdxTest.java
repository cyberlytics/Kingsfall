package site.kingsfall;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import org.junit.jupiter.api.BeforeAll;

public class GdxTest {

    private static Lwjgl3Application application;

    @BeforeAll
    static void init() throws InterruptedException {
        if (application != null) return;
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setInitialVisible(false);

        ApplicationAdapter adapter = new ApplicationAdapter() {};

        new Thread(() -> application = new Lwjgl3Application(adapter, config)).start();
        Thread.sleep(500);

        new Thread(() -> {
            try {
                Thread.sleep(800);
            } catch (InterruptedException e) {}
            if (application != null) {
                adapter.dispose();
                application.exit();
            }
        }).start();
    }
}
