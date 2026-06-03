package site.kingsfall.entities;

public class Unit {
    public boolean selected = false;
    public float x, y;
    public float targetX, targetY;
    public float speed = 2;
    public static final int COST = 50;

    // for attack commands
    public int hp = 10;
    public int team;

    public float attackCooldown = 0;
    public Unit targetEnemy = null;
    public boolean inCombat = false;
    public boolean manualCommand = false;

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
}
