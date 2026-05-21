package site.kingsfall.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.utils.Array;

import site.kingsfall.entities.Unit;
import site.kingsfall.entities.Castle;
import site.kingsfall.systems.SelectionSystem;

public class InputHandler extends InputAdapter {

    private Array<Unit> units;
    private Array<Castle> castles;
    private SelectionSystem selectionSystem;

    private float dragStartX;
    private float dragStartY;

    // Button HUD
    private float buttonX = 20;
    private float buttonY = 80;
    private float buttonW = 140;
    private float buttonH = 40;

    public InputHandler(Array<Unit> units,
                        Array<Castle> castles,
                        SelectionSystem selectionSystem) {

        this.units = units;
        this.castles = castles;
        this.selectionSystem = selectionSystem;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {

        float worldY = Gdx.graphics.getHeight() - screenY;

        if (button == Input.Buttons.LEFT) {

            dragStartX = screenX;
            dragStartY = worldY;
        }

        if (button == Input.Buttons.RIGHT) {

            for (Unit u : units) {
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

        // =========================
        // Button Click
        // =========================
        if (screenX >= buttonX && screenX <= buttonX + buttonW &&
            endY >= buttonY && endY <= buttonY + buttonH) {

            Castle c = castles.first();

            if (c.gold >= Unit.COST) {

                c.gold -= Unit.COST;

                Unit u = new Unit(c.x, c.y);

                u.targetX = c.x;
                u.targetY = c.y;

                units.add(u);
            }

            return true;
        }

        // =========================
        // Selection
        // =========================
        if (selectionSystem.isClick(dragStartX, dragStartY, endX, endY)) {

            selectionSystem.selectClick(units, endX, endY);

        } else {

            selectionSystem.selectBox(units,
                dragStartX, dragStartY,
                endX, endY);
        }

        return true;
    }
}
