package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;
import site.kingsfall.entities.Unit;

public class CombatSystem {

    private static final float RANGE = 60f;
    private static final int DAMAGE = 1;

    public void update(Array<Unit> units, Array<Castle> castles) {

        float r2 = RANGE * RANGE;

        for (Unit u : units) {

            if (u.hp <= 0) continue;

            Castle castle = findEnemyCastleInRange(u, castles, r2);
            if (castle != null) {
                castle.hp -= DAMAGE;
                continue;
            }

            Unit enemy = findEnemyInRange(u, units, r2);
            if (enemy != null) {
                enemy.hp -= DAMAGE;
            }
        }

        removeDeadUnits(units);
    }

    private void removeDeadUnits(Array<Unit> units) {
        for (int i = units.size - 1; i >= 0; i--) {
            if (units.get(i).hp <= 0) {
                units.removeIndex(i);
            }
        }
    }

    private Unit findEnemyInRange(Unit u, Array<Unit> units, float r2) {

        for (Unit other : units) {

            if (other == u) continue;
            if (other.team == u.team) continue;
            if (other.hp <= 0) continue;

            float dx = other.x - u.x;
            float dy = other.y - u.y;

            if (dx * dx + dy * dy <= r2) {
                return other;
            }
        }

        return null;
    }

    private Castle findEnemyCastleInRange(Unit u, Array<Castle> castles, float r2) {

        for (Castle c : castles) {

            if (c.team == u.team) continue;

            float dx = c.x - u.x;
            float dy = c.y - u.y;

            if (dx * dx + dy * dy <= r2) {
                return c;
            }
        }

        return null;
    }
}
