package site.kingsfall.Assetes;

import com.badlogic.gdx.graphics.Texture;
import site.kingsfall.entities.Unit;

public class Assets {

    public static Texture unitIdle;
    public static Texture unitMove;
    public static Texture unitAttack;

    public static Texture castle;

    public static void load() {
        unitIdle = new Texture("skin/unit2_1.png");
        unitMove = new Texture("skin/unit1_run.png");
        unitAttack = new Texture("skin/unit2_1.png");

        castle = new Texture("skin/base.png");
    }

    public static Texture getUnitTexture(Unit u) {

        switch (u.state) {
            case MOVING: return unitMove;
            case ATTACKING: return unitAttack;
            default: return unitIdle;
        }
    }
}
