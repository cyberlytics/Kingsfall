package site.kingsfall.systems;

import org.json.JSONObject;
import site.kingsfall.Main;
import site.kingsfall.network.Networkmanager;

import java.util.ArrayList;

/**
 * Manages Players Gold
 * Get automatically gold
 */
public class GoldSystem implements Networkmanager.MessageI {
    private static final String ACTION = "gold";
    private final Main main;

    private final int player;
    private final int[] gold;

    private final ArrayList<GoldI> listeners = new ArrayList<>();


    public GoldSystem(Main main) {
        this.main = main;
        player = main.getGame().getPlayerID();
        gold = new int[main.getGame().getPlayers()];

        main.getNetworkmanager().registerReceiver(ACTION, this);


        // TODO Delete
        changeGold(1000, false);
    }

    public void addGoldListener(GoldI listener) {
        listeners.add(listener);
    }

    /**
     * Changes the amount of gold<br>
     * @param difference positive for adding gold - negative for subtracting gold
     * @param notifyServer whether an update is sent to the server
     */
    public void changeGold(int difference, boolean notifyServer) {
        gold[player] += difference;

        for(GoldI listener : listeners) {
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
     * Checks if the user has enough gold<br>
     * <b>Important</b>: Changes users gold and sends update to server if user has enough money
     * @param amount Amount of gold
     * @return whether the purchase was successful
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
            case "one":
                int player = msg.getInt("player");
                if (player != this.player) {
                    gold[player] -= msg.getInt("amount");
                }
        }
    }


    public interface GoldI {
        void onGoldUpdate(int gold);
    }
}
