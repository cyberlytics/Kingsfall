package site.kingsfall.ui;

import org.json.JSONObject;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import site.kingsfall.Main;

public class MainUI extends ScreenAdapter {
    private final Main main;

    private Viewport viewport;
    private Stage stage;


    public MainUI(Main main) {
        this.main = main;
    }

    public static JSONObject creatStartMsg(int castleSkin,int unitSkin) {

        JSONObject msg = new JSONObject();
        msg.put("action", "start_game");

        JSONObject data = new JSONObject();
        data.put("castleSkin", castleSkin);
        data.put("unitSkin", unitSkin);

        msg.put("data", data);

        return msg;
    }    

    @Override
    public void show() {
        viewport = new FitViewport(Main.WIDTH, Main.HEIGHT);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        float width = .4f * Main.WIDTH;
        float height = .6f * Main.HEIGHT;
        float pad = .02f * Main.HEIGHT;

        Table group = new Table();
        group.setSize(width, height);
        group.setPosition((float) Main.WIDTH / 2, (float) Main.HEIGHT / 2, Align.center);

        // Join Game
        TextButton joinBtn = new TextButton("Join Game", main.getSkin());
        joinBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                joinBtn.setTouchable(Touchable.disabled);
                joinBtn.setText("Joining...");
                JSONObject msg= creatStartMsg( main.skinSelection[0], main.skinSelection[1]);

                /*JSONObject msg = new JSONObject();
                msg.put("action", "start_game");

                JSONObject data = new JSONObject();
                data.put("castleSkin", main.skinSelection[0]);
                data.put("unitSkin", main.skinSelection[1]);
                msg.put("data", data);
                */

                main.getNetworkmanager().sendMsg(msg);
            }
        });
        group.add(joinBtn).pad(pad).grow().row();


        // Skins
        TextButton skinsBtn = new TextButton("Skins", main.getSkin());
        skinsBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                main.setScreen(new SkinsScreen(main));
            }
        });
        group.add(skinsBtn).pad(pad).grow().row();


        // Logout
        TextButton logoutBtn = new TextButton("Logout", main.getSkin());
        logoutBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                main.setScreen(new LoginScreen(main));
            }
        });
        group.add(logoutBtn).pad(pad).grow().row();

        stage.addActor(group);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act();
        stage.draw();
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
