package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Unit;

public class SelectionSystem {

    private static final float UNIT_SIZE = 50f;

    // -------------------------
    // CLICK vs DRAG DETECTION
    // -------------------------
    public boolean isClick(float startX, float startY, float endX, float endY) {
        float dx = Math.abs(endX - startX);
        float dy = Math.abs(endY - startY);

        return dx < 5 && dy < 5;
    }

    // -------------------------
    // CLICK SELECTION
    // -------------------------
    public void selectClick(Array<Unit> units,
                            float x, float y,
                            int localTeam) {

        clearSelection(units);

        for (Unit u : units) {

            if (u.team != localTeam) continue;

            if (isInsideUnit(u, x, y)) {
                u.selected = true;
                break;
            }
        }
    }

    // -------------------------
    // BOX SELECTION
    // -------------------------
    public void selectBox(Array<Unit> units,
                          float startX, float startY,
                          float endX, float endY,
                          int localTeam) {

        clearSelection(units);

        float minX = Math.min(startX, endX);
        float maxX = Math.max(startX, endX);
        float minY = Math.min(startY, endY);
        float maxY = Math.max(startY, endY);

        for (Unit u : units) {

            if (u.team != localTeam) continue;

            if (isInsideBox(u, minX, minY, maxX, maxY)) {
                u.selected = true;
            }
        }
    }

    // -------------------------
    // HELPERS
    // -------------------------

    private void clearSelection(Array<Unit> units) {
        for (Unit u : units) {
            u.selected = false;
        }
    }

    private boolean isInsideUnit(Unit u, float x, float y) {
        return x >= u.x - UNIT_SIZE / 2 &&
            x <= u.x + UNIT_SIZE / 2 &&
            y >= u.y - UNIT_SIZE / 2 &&
            y <= u.y + UNIT_SIZE / 2;
    }

    private boolean isInsideBox(Unit u,
                                float minX, float minY,
                                float maxX, float maxY) {

        float cx = u.x + UNIT_SIZE / 2f;
        float cy = u.y + UNIT_SIZE / 2f;

        return cx >= minX && cx <= maxX &&
            cy >= minY && cy <= maxY;
    }
}
