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
import site.kingsfall.entities.GoldMine;
import site.kingsfall.entities.Unit;
import site.kingsfall.input.InputHandler;
import site.kingsfall.network.Networkmanager;
import site.kingsfall.systems.*;

public class MainGame extends ScreenAdapter implements Networkmanager.MessageI {   // ✅ FIX 1

    private final Main main;

    private final int playerID;
    private final int players;
    private final long startTime;
    private final Networkmanager network;

    private Array<Unit> units;
    private Array<Castle> castles;


    private int[] unitSkins;
    private int[] castleSkins;


    private SelectionSystem selectionSystem;
    private GoldSystem goldSystem;
    private GameRulesSystem gameRulesSystem;
    private GoldMineSystem goldMineSystem;

    private Viewport viewport;
    private Stage stage;
    private ShapeRenderer shape;
    private SpriteBatch batch;
    private BitmapFont font;
    private Label timerLab;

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

        units = new Array<>();
        castles = new Array<>();

        goldSystem = new GoldSystem(main, localteam, main.getConfig().getTotalPlayers());


        selectionSystem = new SelectionSystem();

        gameRulesSystem = new GameRulesSystem();
        goldMineSystem = new GoldMineSystem(playerID, goldSystem);

        // ✅ NETWORK SNAPSHOT
        main.getNetworkmanager().registerReceiver("snapshot", this);

        castles = MapSystem.createDebug5PlayerMap(
            (int) viewport.getWorldWidth(),
            (int) viewport.getWorldHeight());

        InputHandler inputHandler = new InputHandler(this);
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, inputHandler));

        stage.addActor(createTopBar());
        stage.addActor(createBottomBar());
    }

    // =========================
    // NETWORK RECEIVE
    // =========================
    @Override
    public void messageReceived(JSONObject msg) {

        if (!msg.getString("action").equals("snapshot")) return;

        applySnapshot(msg);
    }

    // =========================
    // APPLY SNAPSHOT (FIX 2)
    // =========================
    private void applySnapshot(JSONObject snapshot) {

        units.clear();
        castles.clear();

        var unitsJson = snapshot.getJSONArray("units");
        for (int i = 0; i < unitsJson.length(); i++) {

            JSONObject u = unitsJson.getJSONObject(i);

            Unit unit = new Unit(u.getFloat("x"), u.getFloat("y"), u.getInt("team"));
            unit.targetX = u.getFloat("targetX");
            unit.targetY = u.getFloat("targetY");
            unit.hp = u.getInt("hp");
            unit.state = Unit.State.valueOf(u.getString("state"));

            units.add(unit);
        }

        var castlesJson = snapshot.getJSONArray("castles");
        for (int i = 0; i < castlesJson.length(); i++) {

            JSONObject c = castlesJson.getJSONObject(i);

            Castle castle = new Castle(c.getFloat("x"), c.getFloat("y"), c.getInt("team"));
            castle.hp = c.getInt("hp");
            castle.gold = c.getInt("gold");

            castles.add(castle);
        }
    }

    // =========================
    // RENDER
    // =========================
    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (!gameFinished) {


            gameRulesSystem.update(castles);

            if (gameRulesSystem.isFinished()) {
                gameFinished = true;
                winnerTeam = gameRulesSystem.getWinnerTeam();
            }
        }

        stage.act();
        stage.draw();

        batch.begin();

        for (Castle c : castles) {
            batch.draw(Assets.getCastleTexture(c.team), c.x, c.y, 80, 80);
        }

        for (Unit u : units) {
            Texture tex = Assets.getUnitTexture(u.state, u.team);
            batch.draw(tex, u.x - 25, u.y - 25, 50, 50);
        }

        if (gameFinished) {
            font.draw(batch, "TEAM " + winnerTeam + " WINS!", 500, 400);
        }

        batch.end();

        shape.begin(ShapeRenderer.ShapeType.Line);

        for (Unit u : units) {
            if (u.selected) {
                shape.rect(u.x - 26, u.y - 26, 50, 50);
            }
        }

        shape.end();

        int seconds = (int) ((System.currentTimeMillis() - startTime) / 1000);
        int minutes = seconds / 60;
        seconds %= 60;

        timerLab.setText(minutes + " : " + seconds);
    }

    @Override
    public void dispose() {
        shape.dispose();
        batch.dispose();
        font.dispose();
        stage.dispose();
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

    public GoldSystem getGoldSystem() {
        return goldSystem;
    }

    public Array<Unit> getUnits() {
        return units;
    }

    public Array<Castle> getCastles() {
        return castles;
    }

    public SelectionSystem getSelectionSystem() {
        return selectionSystem;
    }

    public Networkmanager getNetworkmanager() {
        return network;
    }

    // --------------
    // game rules function and keys to stop another systems
    // --------------


    // --------------
    // UI
    // --------------


    private Table createTopBar() {
        Table group = new Table();
        group.setSize(viewport.getScreenWidth(), Math.round(0.1 * viewport.getScreenHeight()));
        group.setPosition(0, Math.round(0.9 * viewport.getScreenHeight()));

        // Title
        group.add(new Label("Kingsfall", main.getSkin())).padLeft(30);

        // Timer
        timerLab = new Label("", main.getSkin());
        group.add(timerLab).padLeft(15);

        // Spacing
        group.add().grow();

        // Settings
        TextButton settingsBtn = new TextButton("Settings", main.getSkin());
        group.add(settingsBtn).padRight(30);

        return group;
    }

    private Table createBottomBar() {

        Table group = new Table();
        group.setSize(viewport.getScreenWidth(), Math.round(0.1 * viewport.getScreenHeight()));

        // Buy Units
        TextButton buyUnitBtn = new TextButton(String.format("Buy Unit - %s$", Unit.COST), main.getSkin());
        buyUnitBtn.setBounds(20, 70, 120, 40);
        buyUnitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {

                // TODO team==index of castle but if mapsystem change... go to break
                Castle c = CastleSystem.getCastleByTeam(castles, localteam);

                if (goldSystem.requestPurchase(Unit.COST)) {
                    Unit u = new Unit(c.x, c.y,c.team);

                    u.targetX = c.x;
                    u.targetY = c.y;

                    units.add(u);
                }
            }
        });
        group.add(buyUnitBtn).padLeft(50);

        // Spacing
        group.add().grow();

        // Gold
        Label goldLab = new Label(String.format("%s $", goldSystem.getGold()), main.getSkin());
        goldSystem.addGoldListener(new GoldSystem.GoldI() {
            @Override
            public void onGoldUpdate(int gold) {
                goldLab.setText(gold + " $");
            }
        });
        group.add(goldLab);

        // Health Label
        Label healthLab = new Label("Health: 100", main.getSkin());
        group.add(healthLab).padLeft(50).padRight(50);



        TextButton buyGoldMineBtn = new TextButton(String.format("Buy Goldmine - %s$", GoldMine.cost), main.getSkin());

        Label goldMineLab = new Label("", main.getSkin());

        goldMineLab.setPosition(40, 140);
        buyGoldMineBtn.setBounds(40, 80, 130, 50);

        buyGoldMineBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {

        if (goldMineSystem.hasGoldMine(getPlayerID())) {
            goldMineLab.setText("Already owns Goldmine");
            return;
        }

        if (goldMineSystem.buyGoldMine()) {
            goldMineLab.setText("Goldmine owner");
        } else {
            goldMineLab.setText("Not enough gold");
        }
            }
        });

         //group.addActor(buyGoldMineBtn);
         //group.addActor(goldMineLab);
          group.add(buyGoldMineBtn);
          group.add(goldMineLab);


         return group;


    }
}
