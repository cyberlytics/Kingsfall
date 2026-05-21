package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;

public class GoldSystem {

    private float timer = 0f;
    private float interval = 1f; // gera ouro a cada 1 segundo

    public int goldPerTick = 10;

    public void update(Array<Castle> castles, float delta) {

        timer += delta;

        if (timer >= interval) {

            timer = 0f;

            for (Castle c : castles) {
                c.gold += goldPerTick;
            }
        }
    }
}
