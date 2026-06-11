package site.kingsfall.network;
import org.json.JSONObject;

/**
 * Represents a snapshot received from the server.
 *
 * A snapshot contains the authoritative game state
 * (units, castles, players, gold mines, tick, etc.).
 */
public class SnapshotMessage {

    public final JSONObject data;

    public SnapshotMessage(JSONObject data) {
        this.data = data;
    }
}
