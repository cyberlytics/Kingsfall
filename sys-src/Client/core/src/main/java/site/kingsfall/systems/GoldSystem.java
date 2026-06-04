package site.kingsfall.systems;

import org.json.JSONObject;
import site.kingsfall.Main;
import site.kingsfall.network.Networkmanager;

import java.util.ArrayList;

/**
 * Manages players' gold.
 * Automatically handles gold accumulation and updates.
 */
public class GoldSystem implements Networkmanager.MessageI {
    private static final String ACTION = "gold";
    private final Main main;

    private final int player;
    private final int[] gold;
    private final int playerCount;

    private final ArrayList<GoldI> listeners = new ArrayList<>();

    public GoldSystem(Main main, int player, int playerCount) {
        this.main = main;
        this.player = player;
        this.playerCount = playerCount;

        gold = new int[playerCount];

        main.getNetworkmanager().registerReceiver(ACTION, this);

        // TODO: Remove — DEBUG ONLY
        changeGold(1000, false);
    }

    public void addGoldListener(GoldI listener) {
        listeners.add(listener);
    }

    /**
     * Changes the amount of gold.
     *
     * @param difference positive to add gold, negative to subtract gold
     * @param notifyServer whether an update should be sent to the server
     */
    public void changeGold(int difference, boolean notifyServer) {
        gold[player] += difference;

        for (GoldI listener : listeners) {
            listener.onGoldUpdate(gold[player]);
        }

        if (notifyServer) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("action", ACTION);
            jsonObject.put("amount", difference);
            main.getNetworkmanager().sendMsg(jsonObject);
        }
    }

    /**
     * Checks if the user has enough gold.
     * <b>Important:</b> Deducts gold and sends an update to the server if the purchase is successful.
     *
     * @param amount amount of gold required
     * @return true if the purchase was successful
     */
    public boolean requestPurchase(int amount) {
        if (amount <= gold[player]) {
            changeGold(-amount, true);
            return true;
        } else {
            return false;
        }
    }

    public int getGold() {
        return gold[player];
    }

    public int getGold(int id) {
        return gold[id];
    }

    @Override
    public void messageReceived(JSONObject msg) {
        switch (msg.getString("type")) {
            case "all":
                String[] amounts = msg.getString("changes").split(",");
                for (int i = 0; i < amounts.length; i++) {
                    gold[i] += Integer.parseInt(amounts[i]);
                }
                break;

            case "one":
                int player = msg.getInt("player");
                if (player != this.player) {
                    gold[player] -= msg.getInt("amount");
                }
                break;
        }
    }

    public interface GoldI {
        void onGoldUpdate(int gold);
    }

    // TODO: Remove — used only for bot testing -- DEBUG ONLY
    public void addGold(int playerId, int amount) {
        gold[playerId] += amount;

        if (playerId == this.player) {
            for (GoldI listener : listeners) {
                listener.onGoldUpdate(gold[playerId]);
            }
        }
    }
}
