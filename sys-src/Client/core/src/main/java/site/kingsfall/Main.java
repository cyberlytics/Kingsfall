package site.kingsfall;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import org.json.JSONObject;
import site.kingsfall.assets.Assets;
import site.kingsfall.game.MainGame;
import site.kingsfall.network.Networkmanager;
import site.kingsfall.ui.LoginScreen;

/**
 * Login Page
 */
public class Main extends Game implements Networkmanager.MessageI {
    public static final int WIDTH = 1200, HEIGHT = 675;
    private static final String StartAction = "start";

    private Networkmanager networkmanager;
    private MainGame game;
    private Skin skin;
    private GameConfig config;

    @Override
    public void create() {
        networkmanager = new Networkmanager();
        networkmanager.registerReceiver(StartAction, this);
        networkmanager.connect();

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

        int players = msg.getInt("players");

        config = new GameConfig(players, 1);

        int playerID = msg.getInt("id");

        // TEMPORARY (no server)
        int localteam = playerID;

        //Scripts PNG
        Assets.load();

        game = new MainGame(this, msg, localteam);
        setScreen(game);
    }

    public GameConfig getConfig() {
        return config;
    }


    @Override
    public void dispose() {
        networkmanager.close();
    }
}
