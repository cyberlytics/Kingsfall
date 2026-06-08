package site.kingsfall.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.SnapshotArray;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import org.json.JSONObject;
import site.kingsfall.Main;
import site.kingsfall.assets.Assets;
import site.kingsfall.entities.Unit;
import site.kingsfall.network.Networkmanager;

public class SkinsScreen extends ScreenAdapter implements Networkmanager.MessageI {
    private static final String ACTION = "skin";
    private final Main main;

    private Viewport viewport;
    private Stage stage;
    private Texture selectionTexture;
    private Table castlesTable;
    private Table unitsTable;

    private int selectedCastle = 0;
    private int selectedUnit = 0;
    private Image unitSelBox;
    private Image castleSelBox;

    private long[] unlockedSkins;    // {castleSkins, unitSkins}


    public SkinsScreen(Main main) {
        this.main = main;

        if (main.skinSelection != null) {
            selectedCastle = main.skinSelection[0];
            selectedUnit = main.skinSelection[1];
        }

        unlockedSkins = new long[] {0, 0};

        main.getNetworkmanager().registerReceiver(ACTION, this);
    }

    @Override
    public void show() {
        viewport = new FitViewport(Main.WIDTH, Main.HEIGHT);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);
        selectionTexture = new Texture(Gdx.files.internal("selectionbox.png"));

        // Shop
        TextButton lootboxBtn = new TextButton("Lootboxes", main.getSkin());
        lootboxBtn.setSize(.09f * Main.WIDTH, .05f * Main.HEIGHT);
        lootboxBtn.setPosition(Main.WIDTH - 10, Main.HEIGHT - 10, Align.topRight);
        lootboxBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                main.setScreen(new LootboxScreen(main));
            }
        });
        stage.addActor(lootboxBtn);

        int castlesAmount = Math.toIntExact(Gdx.files.internal("GameSkins/castles/").list().length);
        int unitsAmount = Math.toIntExact(Gdx.files.internal("GameSkins/units/").list().length);

        Table group = new Table();
        group.setPosition((float) Main.WIDTH / 2, (float) Main.HEIGHT / 2, Align.center);

        // Castles
        castlesTable = new Table();
        Label castlesLab = new Label("Castle", main.getSkin());
        castlesTable.add(castlesLab).colspan(3).padBottom(10).row();
        for (int i = 0; i < castlesAmount; i++) {
            Image img = new Image(Assets.getCastleTexture(i));
            int finalI = i;
            img.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if ((unlockedSkins[0] & (1L << finalI)) != 0) {
                        selectedCastle = finalI;
                        updateSelectionPosition();
                    }
                }
            });
            Cell<Image> cell = castlesTable.add(img).size(75, 75).pad(10);
            if (i % 3 == 2) {
                cell.row();
            }
        }
        group.add(castlesTable).align(Align.top).pad(15);

        // Units
        unitsTable = new Table();
        Label unitsLab = new Label("Unit", main.getSkin());
        unitsTable.add(unitsLab).colspan(3).padBottom(10).row();
        for (int i = 0; i < unitsAmount; i++) {
            Image img = new Image(Assets.getUnitTexture(Unit.State.IDLE, i));
            int finalI = i;
            img.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if ((unlockedSkins[1] & (1L << finalI)) != 0) {
                        selectedUnit = finalI;
                        updateSelectionPosition();
                    }
                }
            });
            Cell<Image> cell = unitsTable.add(img).size(75, 75).pad(10);
            if (i % 3 == 2) {
                cell.row();
            }
        }
        group.add(unitsTable).align(Align.top).pad(15).row();

        // Select Button
        TextButton selectBtn = new TextButton("Select", main.getSkin());
        selectBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                main.skinSelection = new int[] {selectedCastle, selectedUnit};
                main.setScreen(new MainUI(main));
            }
        });
        group.add(selectBtn).size(180, 60).colspan(2).row();


        stage.addActor(group);


        // Send Network Request
        JSONObject msg = new JSONObject();
        msg.put("action", ACTION);
        main.getNetworkmanager().sendMsg(msg);

        // TODO Delete
        // Simulate Server Response
        messageReceived(new JSONObject("{'data': {'unitSkins': 11, 'castleSkins': 51}}"));

        // Selection Boxes
        unitSelBox = new Image(selectionTexture);
        unitSelBox.setSize(85, 85);
        unitSelBox.setZIndex(100);
        castleSelBox = new Image(selectionTexture);
        castleSelBox.setSize(85, 85);
        castleSelBox.setZIndex(100);
        stage.addActor(unitSelBox);
        stage.addActor(castleSelBox);

        render(0);
        updateSelectionPosition();
    }


    /**
     * Updates the position of the Selection-Boxes
     */
    private void updateSelectionPosition() {
        // Update Castle Selection
        Image img = (Image) castlesTable.getChild(selectedCastle + 1);      // +1 because of Label
        Vector2 coords = castlesTable.localToStageCoordinates(new Vector2(img.getX(), img.getY()));
        castleSelBox.setPosition(coords.x - 5, coords.y - 5);

        // Update Unit Slection
        img = (Image) unitsTable.getChild(selectedUnit + 1);              // +1 because of Label
        coords = unitsTable.localToStageCoordinates(new Vector2(img.getX(), img.getY()));
        unitSelBox.setPosition(coords.x - 5, coords.y - 5);
    }


    @Override
    public void messageReceived(JSONObject msg) {
        msg = msg.getJSONObject("data");
        long castleSkins = msg.getLong("castleSkins");
        long unitSkins = msg.getLong("unitSkins");
        unlockedSkins = new long[] {castleSkins, unitSkins};

        // Grayscale locked castles
        SnapshotArray<Actor> children = castlesTable.getChildren();
        for (int i = 0; i < children.size - 1; i++) {
            if ((castleSkins & (1L << i)) == 0) {
                Image img = (Image) children.get(i + 1);    // Skip Label
                Texture grayscaled = grayscaleTexture(Assets.getCastleTexture(i));
                img.setDrawable(new SpriteDrawable(new Sprite(grayscaled)));
            }
        }

        // Grayscale locked units
        children = unitsTable.getChildren();
        for (int i = 0; i < children.size - 1; i++) {
            if ((unitSkins & (1L << i)) == 0) {
                Image img = (Image) children.get(i + 1);    // Skip Label
                Texture grayscaled = grayscaleTexture(Assets.getUnitTexture(Unit.State.IDLE, i));
                img.setDrawable(new SpriteDrawable(new Sprite(grayscaled)));
            }

        }
    }


    /**
     * returns a grayscaled copy of the texture
     */
    public Texture grayscaleTexture(Texture origin) {

        TextureData tdata = origin.getTextureData();
        if (!tdata.isPrepared()) {
            tdata.prepare();
        }
        Pixmap pixmap = tdata.consumePixmap();

        for (int x = 0; x < pixmap.getWidth(); x++) {
            for (int y = 0; y < pixmap.getHeight(); y++) {
                int pixel = pixmap.getPixel(x, y);
                Color color = new Color(pixel);
                float grayscale = (color.r + color.g + color.b) / 3;
                pixmap.drawPixel(x, y, Color.rgba8888(grayscale, grayscale, grayscale, color.a));
            }

        }

        Texture grayscaled = new Texture(pixmap);
        pixmap.dispose();

        return grayscaled;
    }


    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act();
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void dispose() {
        stage.dispose();
        selectionTexture.dispose();
    }
}
