package site.kingsfall.entities;

public class Castle {

    public float x, y;

    public int team;

    public int hp = 500;

    public int gold = 100;

    public Castle(float x, float y, int team) {
        this.x = x;
        this.y = y;
        this.team = team;
    }
}
