package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;
import site.kingsfall.entities.Unit;

public class CombatSystem {

    public void update(Array<Unit> units, Array<Castle> castles) {

        // Choose the target
        for (Unit u : units) {

            if (u.hp <= 0) continue;

            if (u.manualCommand) {
                u.inCombat = false;
                u.targetEnemy = null;
                u.manualCommand = false;
                continue;
            }

            // PRIORity - Castle
            Castle castleTarget = findEnemyCastleInRange(u, castles, 60);

            if (u.preferCastle && castleTarget != null) {
                u.targetEnemy = null;
                u.targetCastle = castleTarget;
                u.inCombat = true;
                continue;
            }

            // PRIORIty UNit
            Unit unitTarget = findEnemyInRange(u, units, 60);

            if (unitTarget != null) {
                u.targetEnemy = unitTarget;
                u.targetCastle = null;
                u.inCombat = true;
            }
        }

        // 2. attack
        for (Unit u : units) {

            if (!u.inCombat) continue;

            // attack castle
            if (u.targetCastle != null) {
                u.targetCastle.hp -= 1;
                continue;
            }

            // attack unit
            if (u.targetEnemy != null) {
                if (u.targetEnemy.hp > 0) {
                    u.targetEnemy.hp -= 1;
                } else {
                    u.targetEnemy = null;
                    u.inCombat = false;
                }
            }
        }

        // 3. remove deaths
        for (int i = units.size - 1; i >= 0; i--) {
            if (units.get(i).hp <= 0) {
                units.removeIndex(i);
            }
        }
    }

    //Aux function for Combat UNIT X UNIT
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
    //Aux function for Combat UNIT X Castle
    private Castle findEnemyCastleInRange(Unit u, Array<Castle> castles, float range) {

        float r2 = range * range;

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
