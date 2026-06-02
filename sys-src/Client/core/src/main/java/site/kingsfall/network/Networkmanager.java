package site.kingsfall.network;

import org.json.JSONObject;

import java.util.HashMap;

public class Networkmanager {
    private final HashMap<String, MessageI> receivers;

    public Networkmanager() {
        receivers = new HashMap<>();
    }


    public void connect() {

    }

    /**
     * Sends a TCP Message to the Server
     * Requires string  attribute 'action' which defines the source
     * @param msg JSONObject to be sent
     */
    public void sendMsg(JSONObject msg) {
        if (!msg.has("action")) {
            throw new RuntimeException("Json Object needs the attribute action");
        }
    }


    public void registerReceiver(String action, MessageI receiver) {
        receivers.put(action, receiver);
    }


    /**
     * Redirect to registered Receiver<br>
     * Ignored if receiver isn't registered
     * @param msg The Message
     */
    private void onMessageReceived(JSONObject msg) {
        if (receivers.containsKey(msg.getString("action"))) {
            receivers.get(msg.getString("action")).messageReceived(msg);
        }
    }


    public interface MessageI {
        void messageReceived(JSONObject msg);
    }
}
