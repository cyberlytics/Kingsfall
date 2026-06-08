package site.kingsfall.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import org.json.JSONObject;
import site.kingsfall.Main;
import site.kingsfall.network.Networkmanager;

public class LootboxScreen extends ScreenAdapter implements Networkmanager.MessageI {
    private final Main main;

    private Viewport viewport;
    private Stage stage;
    private SpriteBatch batch;

    // Lootbox Attributes
    private static final int animSpeed = 18;    // Frames per second
    private boolean inAnim = false;
    private float timer = 0;
    private Image base;
    private Texture baseTexture;
    private final Texture[] upperTextures = new Texture[8];

    private int amount;     // Amount of unopened Lootboxes
    private TextButton openBtn;


    public LootboxScreen(Main main) {
        this.main = main;

        main.getNetworkmanager().registerReceiver("lootbox", this);
    }

    @Override
    public void show() {
        viewport = new FitViewport(Main.WIDTH, Main.HEIGHT);
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        batch = new SpriteBatch();

        // Load Textures
        baseTexture = new Texture(Gdx.files.internal("Lootbox/base.png"));
        for (int i = 0; i < upperTextures.length; i++) {
            upperTextures[i] = new Texture(Gdx.files.internal("Lootbox/upper%s.png".formatted(i)));
        }

        Table group = new Table();
        group.setFillParent(true);

        base = new Image(baseTexture);
        group.add(base).colspan(2).size(256, 256).row();

        // Open Lootbox
        openBtn = new TextButton("Open (0)", main.getSkin());
        openBtn.setDisabled(true);
        // TODO Disabled doesn't work
        openBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                amount -= 1;
                // TODO write updateAmount(amount) -> amount = amount; btn.setText
                openBtn.setDisabled(true);

                // TODO {"action: lootbox", "data: ..."}
            }
        });
        group.add(openBtn).colspan(2).size(200, 70).padBottom(50).padTop(20).row();

        // Shop
        TextButton buyBtn = new TextButton("Buy Lootboxes", main.getSkin());
        buyBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // TODO
            }
        });
        group.add(buyBtn).colspan(1).size(160, 50).pad(15);

        // Okay / Return
        TextButton okBtn = new TextButton("Okay", main.getSkin());
        okBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                main.setScreen(new SkinsScreen(main));
            }
        });
        group.add(okBtn).colspan(1).size(160, 50).pad(15).row();

        stage.addActor(group);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();

        stage.act();
        stage.draw();

        // Draw Upper Lootbox
        Vector2 pos = base.localToStageCoordinates(new Vector2(0, 0));      // Don't use Vector2.Zero! This method transforms the input vector!

        int texture = (int) Math.ceil(timer * animSpeed);
        if (inAnim) {
            timer += delta;

            if (texture >= upperTextures.length - 1) {
                inAnim = false;
                openBtn.setDisabled(false);
            }
        }

        batch.draw(upperTextures[texture], pos.x, pos.y, base.getWidth(), base.getHeight());

        batch.end();
    }


    @Override
    public void messageReceived(JSONObject msg) {
        msg = msg.getJSONObject("data");

        switch (msg.getString("type")) {
            case "amount":
                amount = msg.getInt("amount");
                openBtn.setText("Open (%s)".formatted(amount));
                openBtn.setDisabled(amount == 0);
                break;

            case "skin":
                int obj = msg.getInt("obj");
                int id = msg.getInt("id");


                timer = 0;
                inAnim = true;
                // TODO Show Item
                break;
        }
    }


    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void dispose() {
        stage.dispose();
        batch.dispose();

        // Dispose Textures
        baseTexture.dispose();
        for (Texture t : upperTextures) {
            t.dispose();
        }
    }
}
