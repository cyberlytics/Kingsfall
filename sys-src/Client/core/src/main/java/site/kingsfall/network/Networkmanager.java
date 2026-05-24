package site.kingsfall.network;

import org.json.JSONObject;

public class Networkmanager {

    /**
     * Sends a TCP Message to the Server
     * Requires string  attribute 'type' which defines the source
     * @param json Message to be sent
     */
    public void sendMsg(JSONObject json) {
        if (!json.has("type")) {
            throw new RuntimeException("Json Object needs the attribute type");
        }
    }
}
