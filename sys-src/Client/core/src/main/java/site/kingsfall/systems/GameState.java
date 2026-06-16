package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;
import site.kingsfall.entities.Unit;

public class GameState {

    //information abou all units and castles in game
    private Array<Unit> units = new Array<>();
    private Array<Castle> castles = new Array<>();


    public void updateUnits(Array<Unit> snapshotUnits) {

        for(Unit newUnit : snapshotUnits) {

            Unit old = findUnit(newUnit.id);

            if(old != null) {

                // atualiza estado do servidor
                old.x = newUnit.x;
                old.y = newUnit.y;
                old.hp = newUnit.hp;
                old.targetX = newUnit.targetX;
                old.targetY = newUnit.targetY;
                old.state = newUnit.state;

            } else {

                // unidade nova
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
