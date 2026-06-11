package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Unit;

public class InterpolationSystem {

    private static final float SMOOTH = 0.15f;

    public void update(Array<Unit> units) {

        for (Unit u : units) {

            if (u.state == Unit.State.DEAD) continue;

            u.renderX += (u.x - u.renderX) * SMOOTH;
            u.renderY += (u.y - u.renderY) * SMOOTH;
        }
    }
}
