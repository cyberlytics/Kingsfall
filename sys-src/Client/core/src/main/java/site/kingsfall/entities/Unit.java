package site.kingsfall.entities;

public class Unit {

    // IDENTITY (server)
    public int id;
    public int team;

    // SERVER STATE (snapshot)
    public float x, y;
    public float targetX, targetY;
    public int hp;

    public State state = State.IDLE;

    // CLIENT VISUAL STATE (interpolated)
    public float renderX, renderY;

    // UI ONLY (client)
    public boolean selected = false;

    public static final int COST = 20;

    public enum State {
        IDLE,
        MOVING,
        ATTACKING,
        DEAD
    }

    public Unit(float x, float y, int team) {
        this.x = x;
        this.y = y;
        this.team = team;

        // not teleport by start
        this.renderX = x;
        this.renderY = y;
        targetX = x;
        targetY = y;
    }
}
