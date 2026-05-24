package site.kingsfall.systems;

import org.json.JSONObject;
import site.kingsfall.Main;

import java.util.ArrayList;

/**
 * Manages Players Gold
 * Get automatically gold
 */
public class GoldSystem {
    private final Main main;
    private static final float interval = 1;    // in seconds
    private int goldPerTick = 10;

    private int gold = 0;
    private float timer = 0;

    private ArrayList<GoldI> listeners = new ArrayList<>();


    public GoldSystem(Main main) {
        this.main = main;
    }

    public void addGoldListener(GoldI listener) {
        listeners.add(listener);
    }

    /**
     * Changes the amount of gold<br>
     * Sending Update to Server
     * @param difference positive for adding gold - negative for subtracting gold
     */
    public void changeGold(int difference) {
        gold += difference;

        for(GoldI listener : listeners) {
            listener.onGoldUpdate(gold);
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", "gold");
        jsonObject.put("amount", gold);
        main.getNetworkmanager().sendMsg(jsonObject);
    }


    /**
     * Checks if the user has enough gold<br>
     * <b>Important</b>: Changes users gold and sends update to server if user has enough money
     * @param amount Amount of gold
     * @return whether the purchase was successful
     */
    public boolean requestPurchase(int amount) {
        if (amount <= gold) {
            changeGold(-amount);
            return true;
        } else {
            return false;
        }
    }


    /**
     * Called by Render Loop
     * @param delta Delta time of render loop
     */
    public void update(float delta) {
        timer += delta;

        if (timer >= interval) {
            timer -= interval;
            changeGold(goldPerTick);
        }
    }


    public interface GoldI {
        void onGoldUpdate(int gold);
    }
}
