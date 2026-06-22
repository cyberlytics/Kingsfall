package site.kingsfall.ui;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.utils.ScreenUtils;

import site.kingsfall.game.MainGame;


public class LoserScreen extends ScreenAdapter {

    private final MainGame game;

    public LoserScreen(MainGame game) {
        this.game = game;
    }

    @Override
    public void render(float delta) {

        ScreenUtils.clear(0.5f, 0, 0, 1);

        game.batch.begin();
        game.font.draw(game.batch,"YOU LOST!",500, 400);
        game.batch.end();
    }
}
