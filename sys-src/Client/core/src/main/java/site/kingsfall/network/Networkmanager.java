package site.kingsfall.network;

import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.HashMap;
import java.util.concurrent.CompletionStage;

public class Networkmanager {
    private static final String URL = "wss://game.kingsfall.site";
    private static final int PORT = 443;

    private final HashMap<String, MessageI> receivers;

    private HttpClient client;
    private WebSocket webSocket;


    public Networkmanager() {
        receivers = new HashMap<>();
    }

    /**
     * Connects to the Server over a Secure WebSocket
     */
    public void connect() {
        client = HttpClient.newHttpClient();

        webSocket = client.newWebSocketBuilder().buildAsync(URI.create(URL), new WebSocket.Listener() {
            @Override
            public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                try {
                    onMessageReceived(new JSONObject(data.toString()));
                } catch (Exception e) {
                    e.printStackTrace();
                }

                return WebSocket.Listener.super.onText(webSocket, data, last);
            }
        }).join();
    }

    public void close() {
        client.shutdownNow();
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

        webSocket.sendText(msg.toString(), true);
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
        // TODO Delete
        System.out.println(msg.toString(2));

        if (receivers.containsKey(msg.getString("action"))) {
            receivers.get(msg.getString("action")).messageReceived(msg);
        }
    }


    public interface MessageI {
        void messageReceived(JSONObject msg);
    }
    public void sendGameCommand(JSONObject msg) {
        if (!msg.has("type")) {
            throw new RuntimeException("GameCommand needs 'type'");
        }

        msg.put("action", "game");
        sendMsg(msg);
    }
}
