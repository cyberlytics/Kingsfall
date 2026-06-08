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
import site.kingsfall.systems.CastleSystem;
import site.kingsfall.systems.CombatSystem;
import site.kingsfall.systems.GameRulesSystem;
import site.kingsfall.systems.GoldMineSystem;
import site.kingsfall.systems.GoldSystem;
import site.kingsfall.systems.MapSystem;
import site.kingsfall.systems.MovementSystem;
import site.kingsfall.systems.SelectionSystem;

public class MainGame extends ScreenAdapter {
    private final Main main;

    private final int playerID;
    private final int players;
    private final long startTime;
    private Array<Unit> units;
    private Array<Castle> castles;
    private int[] unitSkins;    // unitSkins[playerID] = skinID
    private int[] castleSkins;  // castleSkins[playerID] = skinID

    private MovementSystem movementSystem;
    private SelectionSystem selectionSystem;
    private GoldSystem goldSystem;
    private CombatSystem combatSystem;
    private CastleSystem castleSystem;
    private GameRulesSystem gameRulesSystem;
    private GoldMineSystem goldMineSystem;

    private Viewport viewport;
    private Stage stage;
    private ShapeRenderer shape;
    private SpriteBatch batch;
    private BitmapFont font;
    private Label timerLab;

    private boolean[] isBot;
    private int localteam;

    //keys for gamerules
    private boolean gameFinished = false;
    private int winnerTeam = -1;


    public MainGame(Main main, JSONObject startMsg, int localteam) {
        this.main = main;
        this.playerID = startMsg.getInt("id");
        this.players = main.getConfig().getTotalPlayers();
        this.startTime = startMsg.getLong("startTime");
        this.localteam = localteam;


        // Skins
        unitSkins = Arrays.stream(
            startMsg.getString("unitSkins").split(","))
            .mapToInt(Integer::parseInt).toArray();
        castleSkins = Arrays.stream(
            startMsg.getString("castleSkins").split(","))
            .mapToInt(Integer::parseInt).toArray();
    }

    public void show() {
        viewport = new FitViewport(Main.WIDTH, Main.HEIGHT);
        stage = new Stage(viewport);
        shape = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        

        units = new Array<>();
        castles = new Array<>();

        goldSystem = new GoldSystem(main, localteam, main.getConfig().getTotalPlayers());
        movementSystem = new MovementSystem();
        selectionSystem = new SelectionSystem();
        combatSystem = new CombatSystem();
        castleSystem = new CastleSystem();
        gameRulesSystem = new GameRulesSystem();
        goldMineSystem = new GoldMineSystem(playerID, goldSystem);

        // Create Castles

        castles = MapSystem.createDebug5PlayerMap(
            (int) viewport.getWorldWidth(),
            (int) viewport.getWorldHeight());

        //TODO remove-- just to test the gold for bots
        for (Castle c : castles) {
            goldSystem.addGold(c.team, 500);
        }


        InputHandler inputHandler = new InputHandler(this);

        InputMultiplexer multiInput = new InputMultiplexer(stage, inputHandler);
        Gdx.input.setInputProcessor(multiInput);


        // UI
        stage.addActor(createTopBar());
        stage.addActor(createBottomBar());
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // -----------------------------
        // UPDATE
        // -----------------------------
        if (!gameFinished) {

            movementSystem.update(units);
            combatSystem.update(units, castles);
            castleSystem.update(castles);
            gameRulesSystem.update(castles);

            if (gameRulesSystem.isFinished()) {
                gameFinished = true;
                winnerTeam = gameRulesSystem.getWinnerTeam();
            }
        }

        // -----------------------------
        // UI
        // -----------------------------
        stage.act();
        stage.draw();

        // -----------------------------
        // WORLD RENDER
        // -----------------------------
        batch.begin();

        // CASTLES
        for (Castle c : castles) {
            batch.draw(Assets.getCastleTexture(c.team), c.x, c.y, 80, 80);
        }

        // UNITS
        for (Unit u : units) {

            Texture tex = Assets.getUnitTexture(u.state, u.team);

            batch.draw(tex, u.x-25, u.y-25, 50, 50);
        }

        batch.end();

        // -----------------------------
        // DEBUG OVERLAY (Selection)
        // -----------------------------
        shape.begin(ShapeRenderer.ShapeType.Line);

        for (Unit u : units) {

            if (u.selected) {
                shape.setColor(0, 1, 0, 0.5f);
                shape.rect(u.x - 26, u.y - 26, 50,50);
            }
        }

        shape.end();

        // -----------------------------
        // TIMER
        // -----------------------------
        int seconds = Math.toIntExact((System.currentTimeMillis() - startTime) / 1000);
        int minutes = seconds / 60;
        seconds %= 60;

        timerLab.setText(String.format("%d : %02d", minutes, seconds));

        // -----------------------------
        // END GAME TEXT
        // -----------------------------
        batch.begin();

        if (gameFinished) {
            font.draw(batch,
                "TEAM " + winnerTeam + " WINS!",
                500, 400
            );
        }

        batch.end();
    }

    @Override
    public void dispose() {
        shape.dispose();
        batch.dispose();
        font.dispose();
        stage.dispose();
    }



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

    // --------------
    // game rules function and keys to stop another systems
    // --------------

    public boolean canInput() {
        return !gameFinished;
    }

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
