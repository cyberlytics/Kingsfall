package site.kingsfall.game;

import java.util.Arrays;

import org.json.JSONObject;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import site.kingsfall.Main;
import site.kingsfall.assets.Assets;
import site.kingsfall.entities.Castle;
import site.kingsfall.entities.Unit;
import site.kingsfall.input.InputHandler;
import site.kingsfall.network.Networkmanager;
import site.kingsfall.network.SnapshotMessage;
import site.kingsfall.systems.*;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class MainGame extends ScreenAdapter implements Networkmanager.MessageI {   // ✅ FIX 1

    private final Main main;

    private final int playerID;
    private final int players;
    private final long startTime;
    private final Networkmanager network;
    private GameState gameState;
    private GameUi ui;


    private int[] unitSkins;
    private int[] castleSkins;


    private SelectionSystem selectionSystem;
    private InterpolationSystem interpolationSystem;

    private Viewport viewport;
    private Stage stage;
    private ShapeRenderer shape;
    private SpriteBatch batch;
    private BitmapFont font;

    private int localteam;
    private boolean gameFinished = false;
    private int winnerTeam = -1;

    // =========================
    // CONSTRUCTOR
    // =========================
    public MainGame(Main main, JSONObject startMsg, int localteam) {
        this.main = main;
        this.playerID = startMsg.getInt("id");
        this.players = main.getConfig().getTotalPlayers();
        this.startTime = startMsg.getLong("startTime");
        this.localteam = localteam;
        this.network = main.getNetworkmanager();

        unitSkins = Arrays.stream(startMsg.getString("unitSkins").split(","))
            .mapToInt(Integer::parseInt).toArray();

        castleSkins = Arrays.stream(startMsg.getString("castleSkins").split(","))
            .mapToInt(Integer::parseInt).toArray();

        //TODO DEBUG JUST TO CHECK SKINS -REMOVE LATER
        System.out.println(
            "Unit skins: " +
                Arrays.toString(unitSkins)
        );

        System.out.println(
            "Castle skins: " +
                Arrays.toString(castleSkins)
        );
        //----------------------------------------------------
    }

    // =========================
    // SHOW
    // =========================
    public void show() {

        viewport = new FitViewport(Main.WIDTH, Main.HEIGHT);
        stage = new Stage(viewport);
        shape = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();

        gameState = new GameState();
        selectionSystem = new SelectionSystem();
        interpolationSystem = new InterpolationSystem();

        ui = new GameUi(this);
        stage.addActor(ui);


        // ✅ NETWORK SNAPSHOT
        main.getNetworkmanager().registerReceiver("snapshot", this);


        InputHandler inputHandler = new InputHandler(this);
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, inputHandler));


    }

    // =========================
    // NETWORK RECEIVE
    // =========================
    @Override
    public void messageReceived(JSONObject msg) {

        if (!msg.getString("action").equals("snapshot")) return;

        SnapshotMessage snapshot = new SnapshotMessage(msg);

        snapshot.applyTo(gameState);
    }

    // =========================
    // APPLY SNAPSHOT (FIX 2)
    // =========================

    // =========================
    // RENDER
    // =========================
    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);


        Array<Unit> unitsToRender = new Array<>(gameState.getUnits());
        Array<Castle> castlesToRender = new Array<>(gameState.getCastles());

        interpolationSystem.update(unitsToRender);


        batch.setProjectionMatrix(viewport.getCamera().combined);

        batch.begin();

        //-------------
        //     MAP
        //-------------

        Texture map = Assets.getMapTexture();
        if (map!= null){

            batch.draw(map,0,0,1024,1024);
        }
        //-------------
        //     Castle
        //-------------
        for (Castle c : castlesToRender) {

            Texture texture = Assets.getCastleTexture(getCastleSkin(c.team));


            if (texture != null) {
                batch.draw(texture, c.x-40, c.y-40, 80, 80);
            }
        }

        //-------------
        //     Units
        //-------------
        for (Unit u : unitsToRender) {

            Texture tex = Assets.getUnitTexture(
                u.state,
                getUnitSkin(u.team)
            );



            if (tex != null) {
                batch.draw(tex, u.renderX - 25, u.renderY - 25, 50, 50);
            }
        }
        if (gameFinished) {
            font.draw(batch, "TEAM " + winnerTeam + " WINS!", 500, 400);
        }

        batch.end();

        //-------------
        //     selection
        //-------------
        shape.setProjectionMatrix(viewport.getCamera().combined);
        shape.begin(ShapeRenderer.ShapeType.Line);

        for (Unit u : unitsToRender) {
            if (u.selected) {
                shape.rect(u.renderX - 26, u.renderY - 26, 50, 50);
            }
        }

        shape.end();

        //-------------
        //     UI
        //-------------

        stage.act();
        ui.update();
        stage.draw();


    }

    @Override
    public void dispose() {
        shape.dispose();
        batch.dispose();
        font.dispose();
        stage.dispose();
    }

    //display ohne stoerung wenn es change
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }


    public boolean canInput() {
        return !gameFinished;
    }

    // UI methods remain unchanged (TOP BAR / BOTTOM BAR)


    // Getter
    public int getPlayerID() {
        return playerID;
    }

    public int getLocalTeam() {
        return localteam;
    }

    public int getPlayers() {
        return players;
    }

    public long getStartTime() {
        return startTime;
    }

    public Array<Unit> getUnits() {
        return gameState.getUnits();
    }

    public Array<Castle> getCastles() {
        return gameState.getCastles();
    }

    public SelectionSystem getSelectionSystem() {
        return selectionSystem;
    }

    public Networkmanager getNetworkmanager() {
        return network;
    }

    public GameState getGameState() {
        return gameState;
    }
    public Skin getSkin() {
        return main.getSkin();
    }

    public int getUnitSkin(int team) {
        return unitSkins[team];
    }

    public int getCastleSkin(int team) {
        return castleSkins[team];
    }
}
