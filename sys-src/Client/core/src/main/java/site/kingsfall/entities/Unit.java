package site.kingsfall.entities;

public class Unit {

    // POSITION
    public float x, y;
    public float targetX, targetY;
    public float speed = 2;

    // SIZE
    public static final float SIZE = 8f;
    public static final float HITBOX = 8f;

    // COMBAT
    public int hp = 10;
    public int team;

    // VISUAL
    public boolean selected = false;
    public static final int COST = 50;


    public float attackCooldown = 0;
    public Castle targetCastle = null;
    public Unit targetEnemy = null;
    public boolean inCombat = false;
    public boolean manualCommand = false;

    // keys for attack Castle in place of UNit
    public boolean preferCastle = true;

    public Unit(float x, float y, int team) {
        this.x = x;
        this.y = y;
        this.team = team;
        this.targetX = x;
        this.targetY = y;
    }

    public void update() {

        float dx = targetX - x;
        float dy = targetY - y;

        float dist = (float)Math.sqrt(dx * dx + dy * dy);

        if (dist > 1) {
            x += (dx / dist) * speed;
            y += (dy / dist) * speed;
        }
    }

    //for scripts
    public enum State {
        IDLE,
        MOVING,
        ATTACKING
    }

    public State state = State.IDLE;
}
