package site.kingsfall.network;

import org.json.JSONObject;

import com.badlogic.gdx.utils.Array;

import site.kingsfall.entities.Castle;
import site.kingsfall.entities.Unit;
import site.kingsfall.systems.GameState;


public class SnapshotMessage {

    public final JSONObject data;


    public SnapshotMessage(JSONObject data) {
        this.data = data;
    }


    public void applyTo(GameState gameState) {

        System.out.println("Snapshot recebido:");
        System.out.println(data.toString(4));


        JSONObject snapshot = data.getJSONObject("data");


        Array<Unit> units = new Array<>();
        Array<Castle> castles = new Array<>();


        var unitsJson = snapshot.getJSONArray("units");


        for (int i = 0; i < unitsJson.length(); i++) {

            JSONObject u = unitsJson.getJSONObject(i);


            Unit unit = new Unit(
                u.getFloat("x"),
                u.getFloat("y"),
                u.getInt("team")
            );

            unit.renderX = unit.x;
            unit.renderY = unit.y;


            unit.id = u.getInt("id");

            // caso o backend envie
            if (u.has("targetX")) {
                unit.targetX = u.getFloat("targetX");
            }

            if (u.has("targetY")) {
                unit.targetY = u.getFloat("targetY");
            }


            unit.hp = u.getInt("hp");


            unit.state = Unit.State.valueOf(
                u.getString("state")
            );


            units.add(unit);
        }



        var castlesJson = snapshot.getJSONArray("castles");


        for (int i = 0; i < castlesJson.length(); i++) {

            JSONObject c = castlesJson.getJSONObject(i);


            Castle castle = new Castle(
                c.getFloat("x"),
                c.getFloat("y"),
                c.getInt("team")
            );


            castle.hp = c.getInt("hp");
            castle.gold = c.getInt("gold");


            castles.add(castle);
        }


        gameState.updateUnits(units);
        gameState.updateCastles(castles);
    }
}
