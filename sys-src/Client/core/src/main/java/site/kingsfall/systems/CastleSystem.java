package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;

/** Responsibility to manage the creation of castle ech player **/

public class CastleSystem {

    public static Castle getCastleByTeam(Array<Castle> castles, int team) {
        for (Castle c : castles) {
            if (c.team == team) return c;
        }
        return null;
    }
}
