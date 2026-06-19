package site.kingsfall.ui;

import org.json.JSONObject;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import site.kingsfall.Main;
import site.kingsfall.assets.Assets;
import site.kingsfall.entities.Unit;
import site.kingsfall.network.Networkmanager;
import site.kingsfall.network.Shop;

public class LootboxScreen extends ScreenAdapter implements Networkmanager.MessageI {
    private static final String ACTION = "lootbox";
    private final Main main;

    private Viewport viewport;
    private Stage stage;
    private SpriteBatch batch;

    // Lootbox Attributes
    private boolean inAnim = false;
    private float timer = 0;
    private Image base;
    private Texture baseTexture;
    private Texture itemTexture;
    private final Texture[] upperTextures = new Texture[8];

    private int amount;     // Amount of unopened Lootboxes
    private TextButton openBtn;


    public LootboxScreen(Main main) {
        this.main = main;

        main.getNetworkmanager().registerReceiver(ACTION, this);
    }
        //Request LootBox Amount
        public static JSONObject requestLootBoxAmount() {

            JSONObject msg = new JSONObject();
            msg.put("action", ACTION);

            JSONObject data = new JSONObject();
            data.put("type", "amount");

            msg.put("data", data);
            return msg;
        }    

    @Override
    public void show() {
        viewport = new FitViewport(Main.WIDTH, Main.HEIGHT);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);
        batch = new SpriteBatch();
        batch.setProjectionMatrix(viewport.getCamera().combined);

        // Load Textures
        baseTexture = new Texture(Gdx.files.internal("Lootbox/base.png"));
        for (int i = 0; i < upperTextures.length; i++) {
            upperTextures[i] = new Texture(Gdx.files.internal("Lootbox/upper%s.png".formatted(i)));
        }

        Table group = new Table();
        group.setFillParent(true);

        base = new Image(baseTexture);
        group.add(base).colspan(2).size(256, 256).padTop(150).row();

        // Open Lootbox
        openBtn = new TextButton("", main.getSkin());
        updateBoxAmount(0);
        openBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                updateBoxAmount(amount - 1);
                openBtn.setTouchable(Touchable.disabled);

                JSONObject msg = new JSONObject();
                msg.put("action", ACTION);
                JSONObject data = new JSONObject();
                data.put("type", "open");
                msg.put("data", data);

                main.getNetworkmanager().sendMsg(msg);
            }
        });
        group.add(openBtn).colspan(2).size(200, 70).padBottom(50).padTop(20).row();

        // Shop
        TextButton buyBtn = new TextButton("Buy Lootboxes", main.getSkin());
        buyBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Shop.browse();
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

        /*Request LootBox Amount
        JSONObject msg = new JSONObject();
        msg.put("action", ACTION);
        JSONObject data = new JSONObject();
        data.put("type", "amount");
        msg.put("data", data);

        main.getNetworkmanager().sendMsg(msg);
        */

        JSONObject msg =requestLootBoxAmount();
        main.getNetworkmanager().sendMsg(msg);      

        Shop.start();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();

        // Global coords of base image
        Vector2 pos = base.localToStageCoordinates(new Vector2(0, 0));      // Don't use Vector2.Zero! This method transforms the input vector!

        // Draw Upper Lootbox
        final int animSpeed = 10;    // Frames per second
        int texture = (int) Math.ceil(timer * animSpeed);
        texture = Math.min(texture, upperTextures.length - 1);  // Clamp to last frame
        if (inAnim) {
            timer += delta;
        }

        batch.draw(upperTextures[texture], pos.x, pos.y, base.getWidth(), base.getHeight());


        // Draw Item
        final float timeOffset = 2;   // Time after the item is shown
        final float itemSize = 128;
        final float speed = 80;
        final float length = 250;

        if (timer >= timeOffset) {
            float width = base.getWidth();
            float height = base.getHeight();
            float x = pos.x + (width - itemSize) / 2;
            float y = pos.y + .625f * height - itemSize;    // .625 is the line where the lower part of the lootbox end

            batch.draw(itemTexture, x, y + (timer - timeOffset) * speed, itemSize, itemSize);

            if (timer - timeOffset >= length / speed) {
                inAnim = false;
                updateBoxAmount(amount);
            }
        }


        batch.end();

        stage.act();
        stage.draw();
    }


    @Override
    public void messageReceived(JSONObject msg) {
        msg = msg.getJSONObject("data");

        switch (msg.getString("type")) {
            case "amount":
                updateBoxAmount(msg.getInt("amount"));
                break;

            case "open":
                int group = msg.getInt("group");    // 0: castle, 1: unit
                int id = msg.getInt("id");

                switch (group) {
                    case 0:
                        itemTexture = Assets.getCastleTexture(id);
                        break;
                    case 1:
                        itemTexture = Assets.getUnitTexture(Unit.State.IDLE, id);
                        break;
                }

                timer = 0;
                inAnim = true;

                break;
        }
    }

    /**
     * Sets lootbox amount and updates Button Text<br>
     * Makes button untouchable depending on amount == 0
     * @param amount new amount
     */
    private void updateBoxAmount(int amount) {
        this.amount = amount;
        openBtn.setText("Open (%s)".formatted(amount));
        openBtn.setTouchable(amount == 0 ? Touchable.disabled : Touchable.enabled);
    }


    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void dispose() {
        Shop.close();

        stage.dispose();
        batch.dispose();

        // Dispose Textures
        baseTexture.dispose();
        for (Texture t : upperTextures) {
            t.dispose();
        }
    }
}
