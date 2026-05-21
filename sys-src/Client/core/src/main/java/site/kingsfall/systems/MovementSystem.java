package site.kingsfall.systems;

import site.kingsfall.entities.Unit;

import com.badlogic.gdx.utils.Array;


public class MovementSystem {

    public void update(Array<Unit> units){

        for(Unit u : units) {

            float dx = u.targetX - u.x;
            float dy = u.targetY - u.y;

            float dist = (float)Math.sqrt(dx * dx + dy * dy);

            if(dist > 1) {
                u.x += (dx / dist) * u.speed;
                u.y += (dy / dist) * u.speed;
            }
        }
    }
}
