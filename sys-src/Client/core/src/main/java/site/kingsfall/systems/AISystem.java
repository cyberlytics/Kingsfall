package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;
import site.kingsfall.entities.Unit;

import java.util.Random;

public class AISystem {

    private final Random random = new Random();
    private float timer = 0;

    public void update(float delta,
                       Array<Castle> castles,
                       Array<Unit> units,
                       GoldSystem goldSystem,
                       boolean[] isBot,
                       int playerCount) {

        timer += delta;

        if (timer < 1.5f) return;
        timer = 0;

        for (Castle c : castles) {

            System.out.println("team " + c.team + " gold: " + goldSystem.getGold(c.team));

            if (!isBot[c.team]) continue;

            // simple logic: unit spawning
            if (goldSystem.getGold(c.team) >= 50) {

                goldSystem.changeGold(-50, false);

                Unit u = new Unit(c.x, c.y, c.team);

                u.targetX = c.x + random.nextInt(200) - 100;
                u.targetY = c.y + random.nextInt(200) - 100;

                units.add(u);
            }
        }
    }
}
