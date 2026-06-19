package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;
import site.kingsfall.entities.Unit;

/**
 * Provides information about Units and Castles ingame
 */
public class GameState {

    private final Array<Unit> units = new Array<>();
    private Array<Castle> castles = new Array<>();


    public void updateUnits(Array<Unit> snapshotUnits) {


        // remove dead units

        for(int i = units.size - 1; i >= 0; i--) {

            Unit current = units.get(i);

            boolean exists = false;

            for(Unit serverUnit : snapshotUnits) {

                if(current.id == serverUnit.id){
                    exists = true;
                    break;
                }
            }


            if(!exists){
                units.removeIndex(i);
            }
        }



        // update and add

        for(Unit newUnit : snapshotUnits){

            Unit old = findUnit(newUnit.id);


            if(old != null){

                old.x = newUnit.x;
                old.y = newUnit.y;
                old.targetX = newUnit.targetX;
                old.targetY = newUnit.targetY;
                old.hp = newUnit.hp;
                old.state = newUnit.state;

            }
            else{

                newUnit.renderX = newUnit.x;
                newUnit.renderY = newUnit.y;

                units.add(newUnit);
            }
        }
    }


    public void updateCastles(Array<Castle> newCastles) {
        castles = newCastles;
    }


    public Array<Unit> getUnits() {
        return units;
    }


    public Array<Castle> getCastles() {
        return castles;
    }


    public Castle getCastleByTeam(int team) {

        for (Castle c : castles) {
            if (c.team == team) {
                return c;
            }
        }
        return null;
    }


    public int getGold(int team) {

        Castle castle = getCastleByTeam(team);
        if (castle == null) {
            return 0;
        }
        return castle.gold;
    }

    private Unit findUnit(int id){

        for(Unit u : units){
            if(u.id == id)
                return u;
        }

        return null;
    }
}
