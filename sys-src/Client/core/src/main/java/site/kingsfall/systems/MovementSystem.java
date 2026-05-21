package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Unit;

public class MovementSystem {

    public void update(Array<Unit> units) {

        for (Unit u : units) {
            u.update();
        }
    }
}
