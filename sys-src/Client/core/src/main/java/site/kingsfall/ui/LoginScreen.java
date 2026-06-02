package site.kingsfall.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import org.json.JSONObject;
import site.kingsfall.Main;

public class LoginScreen extends ScreenAdapter {
    private final Main main;
    private Viewport viewport;
    private Stage stage;

    public LoginScreen(Main main) {
        this.main = main;
    }

    @Override
    public void show() {
        viewport = new FitViewport(Main.WIDTH, Main.HEIGHT);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        int width = 300;
        int height = 75;
        int pad = 30;

        Table group = new Table();

        TextButton guestBtn = new TextButton("Direct Start (Debug)", main.getSkin());
        guestBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                main.messageReceived(new JSONObject(String.format("{'startTime': %s, 'players': 6, 'id': 0}", System.currentTimeMillis())));
            }
        });
        group.add(guestBtn).size(width, height).pad(pad).row();

        // --------------
        // Login
        // --------------

        TextField nameInp = new TextField("", main.getSkin());
        group.add(nameInp).size(width, 50).padTop(pad).row();

        TextField pwInp = new TextField("", main.getSkin());
        pwInp.setPasswordMode(true);
        pwInp.setPasswordCharacter('*');
        group.add(pwInp).size(width, 50).padTop(pad).row();

        TextButton loginBtn = new TextButton("Login", main.getSkin());
        loginBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // TODO Login
            }
        });
        group.add(loginBtn).size(width, height).pad(pad).row();


        group.setFillParent(true);
        group.center();
        stage.addActor(group);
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
    }
}
