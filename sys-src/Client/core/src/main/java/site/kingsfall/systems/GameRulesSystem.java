package site.kingsfall.systems;

import com.badlogic.gdx.utils.Array;
import site.kingsfall.entities.Castle;

// Wichtig zu wiessen wann das Spiel End und nicht
public class GameRulesSystem {

    public static final int RUNNING = 0;
    public static final int FINISHED = 1;

    private int state = RUNNING;
    private int winnerTeam = -1;

    public void update(Array<Castle> castles) {

        if (state != RUNNING) return;

        if (castles.size == 1) {
            state = FINISHED;
            winnerTeam = castles.first().team;
        }
    }

    public boolean isFinished() {
        return state == FINISHED;
    }

    public int getWinnerTeam() {
        return winnerTeam;
    }
}
