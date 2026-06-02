package site.kingsfall.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;

import site.kingsfall.entities.Unit;
import site.kingsfall.game.MainGame;

public class InputHandler extends InputAdapter {

    private final MainGame game;

    private float dragStartX;
    private float dragStartY;

    public InputHandler(MainGame game) {
        this.game = game;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {

        float worldY = Gdx.graphics.getHeight() - screenY;

        if (button == Input.Buttons.LEFT) {
            dragStartX = screenX;
            dragStartY = worldY;
        }

        if (button == Input.Buttons.RIGHT) {

            for (Unit u : game.getUnits()) {
                if (u.selected) {
                    u.targetX = screenX;
                    u.targetY = worldY;
                }
            }
        }

        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {

        if (button != Input.Buttons.LEFT) return false;

        float endX = screenX;
        float endY = Gdx.graphics.getHeight() - screenY;

        // ======================
        // Selection
        // ======================
        if (game.getSelectionSystem().isClick(dragStartX, dragStartY, endX, endY)) {

            game.getSelectionSystem().selectClick(game.getUnits(), endX, endY);

        } else {

            game.getSelectionSystem().selectBox(game.getUnits(),
                dragStartX, dragStartY,
                endX, endY);
        }

        return true;
    }
}
