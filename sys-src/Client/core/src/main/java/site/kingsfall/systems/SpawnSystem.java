package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;
import site.kingsfall.entities.Unit;

public class SpawnSystem {

    public void update(Array<Castle> castles, Array<Unit> units, float delta) {

        for (Castle c : castles) {

            c.spawnTimer += delta;

            if (c.spawnTimer >= c.spawnInterval) {

                c.spawnTimer = 0;

                Unit u = new Unit(c.x, c.y);

                u.targetX = c.x;
                u.targetY = c.y;

                u.speed = 2;

                units.add(u);
            }
        }
    }
}
