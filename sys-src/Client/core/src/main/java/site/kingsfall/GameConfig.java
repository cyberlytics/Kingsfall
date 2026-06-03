package site.kingsfall;

/** Config to implement bots or players and maps after game start**/

public class GameConfig {

    private final int totalPlayers;
    private final int humanPlayers;

    public GameConfig(int totalPlayers, int humanPlayers) {
        this.totalPlayers = totalPlayers;
        this.humanPlayers = humanPlayers;
    }

    public int getTotalPlayers() {
        return totalPlayers;
    }

    public int getHumanPlayers() {
        return humanPlayers;
    }

    public int getBotPlayers() {
        return totalPlayers - humanPlayers;
    }
}
