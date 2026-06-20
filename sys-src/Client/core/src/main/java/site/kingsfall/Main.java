package site.kingsfall;

import org.json.JSONObject;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

import site.kingsfall.assets.Assets;
import site.kingsfall.game.MainGame;
import site.kingsfall.network.Networkmanager;
import site.kingsfall.ui.LoginScreen;
import site.kingsfall.ui.LoserScreen;
import site.kingsfall.ui.WinerScreen;

/**
 * Login Page
 */
public class Main extends Game implements Networkmanager.MessageI {
    public static final int WIDTH = 1200, HEIGHT = 675;
    private static final String StartAction = "start";

    private Networkmanager networkmanager;
    private MainGame game;
    private Skin skin;
    JSONObject msg;
    

    public int[] skinSelection;


    @Override
    public void create() {
        networkmanager = new Networkmanager();
        networkmanager.registerReceiver(StartAction, this);
        networkmanager.connect();

        skinSelection = new int[] {0, 0};

        Assets.load();

        skin = new Skin(Gdx.files.internal("skin//uiskin.json"));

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
        JSONObject datamsg = msg.getJSONObject("data");

        int players = datamsg.getInt("players");

        Gdx.app.postRunnable(() -> {
            game = new MainGame(this, datamsg);
            setScreen(game);
        });
    }


    /**
     * End Game
     */
    public JSONObject messageReceivedToEnd(JSONObject msg) {
        JSONObject datamsg = msg.getJSONObject("data");

        if (datamsg.getString("action").equals("game_over")) {
            
        Gdx.app.postRunnable(() -> {
            setScreen(new LoserScreen(game));
        });
        return datamsg;            
        }

        else{
        Gdx.app.postRunnable(() -> {
            setScreen(new WinerScreen(game));
        });       
        return datamsg;     
        }
    }    




    @Override
    public void dispose() {
        networkmanager.close();
        Assets.dispose();
    }
}
