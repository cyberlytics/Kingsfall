package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Unit;

public class CombatSystem {

    public void update(Array<Unit> units) {

        // 1. find enemies
        for (int i = 0; i < units.size; i++) {

            Unit u = units.get(i);

            if (u.hp <= 0) continue;

            Unit enemy = findEnemyInRange(u, units, 60);

            if (enemy != null && !u.inCombat) {
                u.targetEnemy = enemy;
                u.inCombat = true;
            }

            if (u.manualCommand) {
                u.inCombat = false;
                u.targetEnemy = null;
                u.manualCommand = false;
            }
        }

        // 2. attack
        for (int i = 0; i < units.size; i++) {

            Unit u = units.get(i);

            if (!u.inCombat || u.targetEnemy == null) continue;

            if (u.targetEnemy.hp > 0) {
                u.targetEnemy.hp -= 1;
            } else {
                u.inCombat = false;
                u.targetEnemy = null;
            }
        }

        // 3. remove dead units
        for (int i = units.size - 1; i >= 0; i--) {
            if (units.get(i).hp <= 0) {
                units.removeIndex(i);
            }
        }
    }

    private Unit findEnemyInRange(Unit u, Array<Unit> units, float range) {

        for (int i = 0; i < units.size; i++) {

            Unit other = units.get(i);

            if (other == u) continue;
            if (other.team == u.team) continue;
            if (other.hp <= 0) continue;

            float dx = other.x - u.x;
            float dy = other.y - u.y;

            if (dx * dx + dy * dy <= range * range) {
                return other;
            }
        }

        return null;
    }
}
