package site.kingsfall.entities;

// TODO Delete ?
public class GoldMine {

    public static final int cost = 350;
    public static final int incomeMultipliere = 2;

    private final int owner;

    public GoldMine(int owner) {
        this.owner = owner;
    }

    public int getOwner() {
        return owner;
    }
}
