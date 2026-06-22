package site.kingsfall;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

/**
 * A new Window is created for each test class.
 * Apparantly the static variables of this class are resetted
 * Only God knows why :(
 */
public class GdxTest {

    private static Lwjgl3Application application;
    public static Main mainApplication;

    public static boolean visible = false;      // When set to true more tests can be executed

    @BeforeAll
    static synchronized void init() throws InterruptedException {
        if (application != null) return;
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setInitialVisible(visible);

        Object lock = new Object();

        ApplicationAdapter adapter = new ApplicationAdapter() {
            @Override
            public void create() {
                mainApplication = new Main();
                mainApplication.create();

                synchronized (lock) {
                    lock.notify();
                }
            }
        };

        new Thread(() -> {
            if (application == null) {
                application = new Lwjgl3Application(adapter, config);
            }
        }).start();

        synchronized (lock) {
            lock.wait();
        }
    }
}
