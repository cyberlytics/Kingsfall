package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;

public class MapSystem {

    public static Array<Castle> createDebug5PlayerMap(int mapWidth, int mapHeight) {

        Array<Castle> castles = new Array<>();


        // TODO CLEAN -- JUST DEBUG FOR MAP 5 PLAYERS
        castles.add(new Castle(100, 100, 0));
        castles.add(new Castle(mapWidth - 100, 100, 1));
        castles.add(new Castle(mapWidth / 2, 100, 2));
        castles.add(new Castle(100, mapHeight - 100, 3));
        castles.add(new Castle(mapWidth - 100, mapHeight - 100, 4));

        return castles;
    }
}
