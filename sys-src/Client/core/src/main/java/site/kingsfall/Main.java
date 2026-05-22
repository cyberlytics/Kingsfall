package site.kingsfall;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import site.kingsfall.ui.LoginScreen;

/**
 * Login Page
 */
public class Main extends Game {
    public static final int WIDTH = 1200, HEIGHT = 675;

    private Skin skin;

    @Override
    public void create() {
        skin = new Skin(Gdx.files.internal("skin\\uiskin.json"));

        setScreen(new LoginScreen(this));
    }

    public Skin getSkin() {
        return skin;
    }
}
