package site.kingsfall.assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import site.kingsfall.entities.Unit;

import java.util.HashMap;

public class Assets {

    private static HashMap<Integer, Texture> castles;
    private static HashMap<Integer, Texture[]> units;


    public static void load() {
        int castlesAmount = Math.toIntExact(Gdx.files.internal("GameSkins/castles/").list().length);
        int unitsAmount = Math.toIntExact(Gdx.files.internal("GameSkins/units/").list().length);

        // Load Castles
        castles = new HashMap<>();
        for (int i = 0; i < castlesAmount; i++) {
            castles.put(i, new Texture("GameSkins/castles/%s.png".formatted(i)));
        }

        // Load Units
        units = new HashMap<>();
        for (int i = 0; i < unitsAmount; i++) {
            Texture[] texts = new Texture[3];
            texts[0] = new Texture("GameSkins/units/%s/idle.png".formatted(i));
            texts[1] = new Texture("GameSkins/units/%s/run.png".formatted(i));
            texts[2] = new Texture("GameSkins/units/%s/idle.png".formatted(i));

            units.put(i, texts);
        }

    }

    public static Texture getUnitTexture(Unit.State state, int skinID) {

        switch (state) {
            case MOVING: return units.get(skinID)[1];
            case ATTACKING: return units.get(skinID)[2];
            default: return units.get(skinID)[0];
        }
    }

    public static Texture getCastleTexture(int skinID) {
        return castles.get(skinID);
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
    }
}
