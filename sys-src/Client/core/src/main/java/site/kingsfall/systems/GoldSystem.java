package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;

public class GoldSystem {

    public void update(Array<Castle> castles, float delta) {

        for (Castle c : castles) {

            c.goldTimer += delta;

            if (c.goldTimer >= c.goldInterval) {

                c.goldTimer = 0;

                // get money
                c.gold += 10;
            }
        }
    }
}
