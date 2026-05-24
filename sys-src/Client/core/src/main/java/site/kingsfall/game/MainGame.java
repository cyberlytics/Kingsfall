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
import site.kingsfall.Main;
import site.kingsfall.entities.Unit;
import site.kingsfall.entities.Castle;
import site.kingsfall.input.InputHandler;
import site.kingsfall.systems.MovementSystem;
import site.kingsfall.systems.SelectionSystem;
import site.kingsfall.systems.GoldSystem;

public class MainGame extends ScreenAdapter {
    private final Main main;
    private Viewport viewport;
    private Stage stage;
    private ShapeRenderer shape;
    private SpriteBatch batch;
    private BitmapFont font;

    private Array<Unit> units;
    private Array<Castle> castles;

    private MovementSystem movementSystem;
    private SelectionSystem selectionSystem;
    private InputHandler inputHandler;
    private GoldSystem goldSystem;

    public MainGame(Main main) {
        this.main = main;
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

        castles.add(new Castle(400, 300, 1));

        inputHandler = new InputHandler(units, castles, selectionSystem);

        InputMultiplexer multiInput = new InputMultiplexer(stage, inputHandler);
        Gdx.input.setInputProcessor(multiInput);

        Table group = new Table();
        group.setSize(viewport.getScreenWidth(), Math.round(0.1 * viewport.getScreenHeight()));


        // --------------
        // UI
        // --------------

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
        group.add(buyUnitBtn);

        // Divider
        group.add().grow();

        // Gold
        Label goldLab = new Label("0 $", main.getSkin());
        goldSystem.addGoldListener(new GoldSystem.GoldI() {
            @Override
            public void onGoldUpdate(int gold) {
                goldLab.setText(gold + " $");
            }
        });
        group.add(goldLab);

        // Health Label
        Label healthLab = new Label("Health: 100", main.getSkin());
        group.add(healthLab).padLeft(50);


        stage.addActor(group);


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
        goldSystem.update(Gdx.graphics.getDeltaTime());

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
    }

    @Override
    public void dispose() {
        shape.dispose();
        batch.dispose();
        font.dispose();
        stage.dispose();
    }
}
