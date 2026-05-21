package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Unit;

public class SelectionSystem {

    private float dragThreshold = 5f;

    public void selectClick(Array<Unit> units, float clickX, float clickY) {

        // Clean the last selection
        for (Unit u : units) {
            u.selected = false;
        }

        // Just 1 unit select
        for (Unit u : units) {

            float size = 50f;

            if (clickX >= u.x && clickX <= u.x + size &&
                clickY >= u.y && clickY <= u.y + size) {

                u.selected = true;
                break;
            }
        }
    }

    public void selectBox(Array<Unit> units,
                          float startX, float startY,
                          float endX, float endY) {

        // clean the last selection
        for (Unit u : units) {
            u.selected = false;
        }

        float minX = Math.min(startX, endX);
        float maxX = Math.max(startX, endX);

        float minY = Math.min(startY, endY);
        float maxY = Math.max(startY, endY);

        for (Unit u : units) {

            if (u.x >= minX && u.x <= maxX &&
                u.y >= minY && u.y <= maxY) {

                u.selected = true;
            }
        }
    }

    public boolean isClick(float startX, float startY, float endX, float endY) {

        float dx = Math.abs(endX - startX);
        float dy = Math.abs(endY - startY);

        return dx < dragThreshold && dy < dragThreshold;
    }
}
