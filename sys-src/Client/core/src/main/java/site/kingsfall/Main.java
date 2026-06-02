package site.kingsfall;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import org.json.JSONObject;
import site.kingsfall.game.MainGame;
import site.kingsfall.network.Networkmanager;
import site.kingsfall.ui.LoginScreen;

/**
 * Login Page
 */
public class Main extends Game implements Networkmanager.MessageI {
    public static final int WIDTH = 1200, HEIGHT = 675;

    private Networkmanager networkmanager;
    private MainGame game;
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

    /**
     * Start Game
     */
    @Override
    public void messageReceived(JSONObject msg) {
        game = new MainGame(this, msg);
        setScreen(game);
    }

    public MainGame getGame() {
        return game;
    }
}
