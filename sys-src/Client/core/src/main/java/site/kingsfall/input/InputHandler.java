package site.kingsfall.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;

import site.kingsfall.entities.Unit;
import site.kingsfall.game.MainGame;

public class InputHandler extends InputAdapter {

    private final MainGame game;

    private float dragStartX;
    private float dragStartY;

    public InputHandler(MainGame game) {
        this.game = game;
    }

    // Converts screen coordinates to world coordinates (no camera yet!!!!!)
    private Vector2 toWorld(int screenX, int screenY) {
        return new Vector2(
            screenX,
            Gdx.graphics.getHeight() - screenY
        );
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {

        Vector2 world = toWorld(screenX, screenY);
        //if game finish
        if (!game.canInput()) return false;

        if (button == Input.Buttons.LEFT) {
            dragStartX = world.x;
            dragStartY = world.y;
        }

        if (button == Input.Buttons.RIGHT) {

            Vector2 pos = toWorld(screenX, screenY);

            for (Unit u : game.getUnits()) {

                // only local player units
                if (!u.selected || u.team != game.getLocalTeam()) continue;

                u.targetX = pos.x;
                u.targetY = pos.y;

                // cancel combat when receiving manual command
                u.manualCommand = true;
                u.inCombat = false;
                u.targetEnemy = null;
            }
        }

        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {

        if (button != Input.Buttons.LEFT) return false;

        Vector2 end = toWorld(screenX, screenY);

        float endX = end.x;
        float endY = end.y;

        // simple click
        if (game.getSelectionSystem().isClick(dragStartX, dragStartY, endX, endY)) {

            game.getSelectionSystem().selectClick(
                game.getUnits(),
                endX,
                endY,
                game.getLocalTeam()
            );

        } else {

            // box selection
            game.getSelectionSystem().selectBox(
                game.getUnits(),
                dragStartX, dragStartY,
                endX, endY,
                game.getLocalTeam()
            );
        }

        return true;
    }

}
