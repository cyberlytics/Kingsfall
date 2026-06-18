
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import site.kingsfall.ui.LootboxScreen;

public class LootboxTest {
    
    @Test
    void testCreateLootBoxAmountRequest() {

        JSONObject msg = LootboxScreen.requestLootBoxAmount();

        assertEquals( "lootbox",msg.getString("action"));

        assertEquals( "amount",msg.getJSONObject("data").getString("type"));
    }
}
