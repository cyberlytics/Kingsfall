package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Unit;

public class SelectionSystem {

    public boolean isClick(float startX, float startY, float endX, float endY) {

        float dx = Math.abs(endX - startX);
        float dy = Math.abs(endY - startY);

        return dx < 5 && dy < 5;
    }

    // CLICK SELECTION
    public void selectClick(Array<Unit> units,
                            float x, float y,
                            int localTeam) {

        for (Unit u : units) u.selected = false;

        for (Unit u : units) {

            if (u.team != localTeam) continue;

            if (x >= u.x && x <= u.x + 50 &&
                y >= u.y && y <= u.y + 50) {

                u.selected = true;
                break;
            }
        }
    }

    // BOX SELECTION
    public void selectBox(Array<Unit> units,
                          float startX, float startY,
                          float endX, float endY,
                          int localTeam) {

        for (Unit u : units) u.selected = false;

        float minX = Math.min(startX, endX);
        float maxX = Math.max(startX, endX);
        float minY = Math.min(startY, endY);
        float maxY = Math.max(startY, endY);

        for (Unit u : units) {

            if (u.team != localTeam) continue;

            if (u.x >= minX && u.x <= maxX &&
                u.y >= minY && u.y <= maxY) {

                u.selected = true;
            }
        }
    }
}
