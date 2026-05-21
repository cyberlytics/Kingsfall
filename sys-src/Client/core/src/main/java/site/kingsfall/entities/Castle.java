package site.kingsfall.entities;

public class Castle {

    // World position
    public float x;
    public float y;
    // Team (for future implementation )
    public int team;
    //live of castle
    public int hp = 1000;
    //money of castle
    public int gold = 0;

    //money generation
    public float goldTimer = 0f;
    public float goldInterval = 1f;

    // spawn control
    public float spawnTimer = 0f;
    public float spawnInterval = 3f; // spawn every 3 seconds

    public Castle(float x, float y, int team) {
        this.x = x;
        this.y = y;
        this.team = team;
    }

    public boolean canSpawnUnit() {
        return gold >= Unit.COST;
    }

    public void spendGold(int amount) {
        gold -= amount;
    }
}
