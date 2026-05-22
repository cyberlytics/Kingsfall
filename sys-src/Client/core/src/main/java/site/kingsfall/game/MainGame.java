package site.kingsfall.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

import site.kingsfall.entities.Unit;
import site.kingsfall.entities.Castle;
import site.kingsfall.input.InputHandler;
import site.kingsfall.systems.MovementSystem;
import site.kingsfall.systems.SelectionSystem;
import site.kingsfall.systems.GoldSystem;

public class MainGame extends ScreenAdapter {

    private ShapeRenderer shape;
    private SpriteBatch batch;
    private BitmapFont font;

    private Array<Unit> units;
    private Array<Castle> castles;

    private MovementSystem movementSystem;
    private SelectionSystem selectionSystem;
    private InputHandler inputHandler;
    private GoldSystem goldSystem;

    private float buttonX = 20;
    private float buttonY = 80;
    private float buttonW = 140;
    private float buttonH = 40;

    @Override
    public void create() {

        shape = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();

        units = new Array<>();
        castles = new Array<>();
        goldSystem = new GoldSystem();

        movementSystem = new MovementSystem();
        selectionSystem = new SelectionSystem();

        castles.add(new Castle(400, 300, 1));

        inputHandler = new InputHandler(units, castles, selectionSystem);
        Gdx.input.setInputProcessor(inputHandler);
    }

    @Override
    public void render() {

        movementSystem.update(units);
        goldSystem.update(castles, Gdx.graphics.getDeltaTime());

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(Gdx.gl.GL_COLOR_BUFFER_BIT);

        shape.begin(ShapeRenderer.ShapeType.Filled);

        shape.setColor(0, 0, 1, 1);
        for (Castle c : castles) {
            shape.rect(c.x, c.y, 80, 80);
        }

        shape.setColor(0.2f, 0.2f, 0.2f, 1);
        shape.rect(buttonX, buttonY, buttonW, buttonH);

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

        batch.begin();

        Castle c = castles.first();

        font.draw(batch, "Gold: " + c.gold, 20, 40);
        font.draw(batch, "HP: " + c.hp, 20, 20);
        font.draw(batch, "Buy Unit (50)", 25, 105);

        batch.end();
    }

    @Override
    public void dispose() {
        shape.dispose();
        batch.dispose();
        font.dispose();
    }
}
