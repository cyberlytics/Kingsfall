package site.kingsfall;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import site.kingsfall.network.Networkmanager;
import site.kingsfall.ui.LoginScreen;

/**
 * Login Page
 */
public class Main extends Game {
    public static final int WIDTH = 1200, HEIGHT = 675;

    private Networkmanager networkmanager;
    private Skin skin;

    @Override
    public void create() {
        networkmanager = new Networkmanager();
        skin = new Skin(Gdx.files.internal("skin\\uiskin.json"));

        setScreen(new LoginScreen(this));
    }

    public Networkmanager getNetworkmanager() {
        return networkmanager;
    }

    public Skin getSkin() {
        return skin;
    }
}
