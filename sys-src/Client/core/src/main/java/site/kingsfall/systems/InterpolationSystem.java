package site.kingsfall.systems;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Unit;

public class InterpolationSystem {

    private static final float SPEED = 100;

    public void update(Array<Unit> units, float deltaTime) {

        for (Unit u : units) {
            if (u.state == Unit.State.MOVING) {
                Vector2 dir = new Vector2(u.targetX - u.renderX, u.targetY - u.renderY);

                if (dir.len2() > 1.5) {
                    dir.nor();
                    u.renderX += dir.x * SPEED * deltaTime;
                    u.renderY += dir.y * SPEED * deltaTime;
                } else {
                    u.renderX = u.targetX;
                    u.renderY = u.targetY;
                    u.state = Unit.State.IDLE;
                }
            }
        }
    }
}
