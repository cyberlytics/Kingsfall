package site.kingsfall.assets;

import java.util.HashMap;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

import site.kingsfall.entities.Unit;

public class Assets {

    private static HashMap<Integer, Texture> castles;
    private static HashMap<Integer, Texture[]> units;
    private static Texture map;

    public static void load() {
      /*
        System.out.println(
            "Assets path: " + Gdx.files.internal("").path()
        );

        System.out.println(
            "GameSkins exists: " +
                Gdx.files.internal("GameSkins").exists()
        );

        System.out.println(
            "Castle folder exists: " +
                Gdx.files.internal("GameSkins/castles").exists()
        );

        System.out.println(
            "Castle file exists: " +
                Gdx.files.internal("GameSkins/castles/0.png").exists()
        );

       */
        int castlesAmount = 10;
        int unitsAmount = Math.toIntExact(Gdx.files.internal("GameSkins/units/").list().length);

        // Load Castles
        castles = new HashMap<>();

        for (int i = 0; i < 10; i++) {
            String path = "GameSkins/castles/" + i + ".png";
            if (Gdx.files.internal(path).exists()) {
                castles.put(i, new Texture(path));
            }
        }

        // Load Units
        units = new HashMap<>();

        for (int i = 0; i < 10; i++) {
            String base = "GameSkins/units/" + i + "/";
            boolean exists = Gdx.files.internal(base + "idle.png").exists();
            if (!exists) {
                continue;
            }

            Texture[] texts = new Texture[3];
            texts[0] = new Texture(base + "idle.png");
            if (Gdx.files.internal(base + "run.png").exists()) {
                texts[1] = new Texture(base + "run.png");
            } else {
                texts[1] = texts[0];
            }

            if (Gdx.files.internal(base + "attack.png").exists()) {
                texts[2] = new Texture(base + "attack.png");
            } else {
                texts[2] = texts[0];
            }
            units.put(i, texts);
        }

        //load map map = new Texture("Map/big_map.png");
        map = new Texture("Map/MapNo2Castles.png");
        

    }

    public static Texture getUnitTexture(Unit.State state, int skinID) {

        switch (state) {
            case MOVING: return units.get(skinID)[1];
            case ATTACKING: return units.get(skinID)[2];
            default: return units.get(skinID)[0];
        }
    }

    public static Texture getCastleTexture(int skinID) {

        Texture t = castles.get(skinID);

        return t;
    }


    /**
     * Disposes all textures
     */
    public static void dispose() {
        for (Texture t : castles.values()) {
            t.dispose();
        }

        for (Texture[] texts : units.values()) {
            for (Texture t : texts) {
                t.dispose();
            }
        }
        if(map != null){
            map.dispose();
        }
    }

    public static Texture getMapTexture() {
        return map;
    }
}
