package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;
import site.kingsfall.entities.Unit;

/** Responsibility to manage the castle setting **/

public class CastleSystem {

    public static Castle getCastleByTeam(Array<Castle> castles, int team) {
        for (Castle c : castles) {
            if (c.team == team) return c;
        }
        return null;
    }

    //remove Castle
    private void removeCastleDeath(Array<Castle> castles){
        // Castle if death
        for (int i = castles.size - 1; i >= 0; i--) {

            Castle c = castles.get(i);

            if (c.hp <= 0) {
                castles.removeIndex(i);
            }
        }
    }

    // check if castle is alive, if not, remove (we go to change)
    public void update(Array<Castle> castles) {
        removeDeadCastles(castles);
    }

    private void removeDeadCastles(Array<Castle> castles) {
        for (int i = castles.size - 1; i >= 0; i--) {
            if (castles.get(i).hp <= 0) {
                castles.removeIndex(i);
            }
        }
    }
}
