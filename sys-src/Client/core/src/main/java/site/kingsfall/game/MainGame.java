package site.kingsfall.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import org.json.JSONObject;
import site.kingsfall.Main;
import site.kingsfall.entities.Unit;
import site.kingsfall.entities.Castle;
import site.kingsfall.input.InputHandler;
import site.kingsfall.systems.MovementSystem;
import site.kingsfall.systems.SelectionSystem;
import site.kingsfall.systems.GoldSystem;

public class MainGame extends ScreenAdapter {
    private final Main main;

    private final int playerID;
    private final int players;
    private final long startTime;
    private Array<Unit> units;
    private Array<Castle> castles;

    private MovementSystem movementSystem;
    private SelectionSystem selectionSystem;
    private GoldSystem goldSystem;

    private Viewport viewport;
    private Stage stage;
    private ShapeRenderer shape;
    private SpriteBatch batch;
    private BitmapFont font;
    private Label timerLab;


    public MainGame(Main main, JSONObject startMsg) {
        this.main = main;
        this.playerID = startMsg.getInt("id");
        this.players = startMsg.getInt("players");
        this.startTime = startMsg.getLong("startTime");
    }

    public void show() {
        viewport = new FitViewport(Main.WIDTH, Main.HEIGHT);
        stage = new Stage(viewport);
        shape = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();

        units = new Array<>();
        castles = new Array<>();
        goldSystem = new GoldSystem(main);

        movementSystem = new MovementSystem();
        selectionSystem = new SelectionSystem();

        // Create Castles
        int x = viewport.getScreenWidth() / 2;
        int y = viewport.getScreenHeight() / 2;
        int radius = 200;

        for (int i = 0; i < players; i++) {
            double angle = i * 2 * Math.PI / players;
            int dx = Math.toIntExact(Math.round(Math.cos(angle) * radius));
            int dy = Math.toIntExact(Math.round(Math.sin(angle) * radius));

            castles.add(new Castle(x + dx, y + dy, i));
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

        movementSystem.update(units);

        stage.act();
        stage.draw();

        shape.begin(ShapeRenderer.ShapeType.Filled);

        shape.setColor(0, 0, 1, 1);
        for (Castle c : castles) {
            shape.rect(c.x, c.y, 80, 80);
        }

        shape.setColor(1, 1, 1, 1);
        for (Unit u : units) {
            if (u.selected) {
                shape.setColor(0, 1, 0, 1);
                shape.rect(u.x - 2, u.y - 2, 54, 54);
                shape.setColor(1, 1, 1, 1);
            }
            shape.rect(u.x, u.y, 50, 50);
        }

        shape.end();


        // Update Timer
        int seconds = Math.toIntExact((System.currentTimeMillis() - startTime) / 1000);
        int minutes = seconds / 60;
        seconds %= 60;
        timerLab.setText(String.format("%s : %02d", minutes, seconds));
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
                Castle c = castles.first();

                if (goldSystem.requestPurchase(Unit.COST)) {
                    Unit u = new Unit(c.x, c.y);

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

        return group;
    }
}
