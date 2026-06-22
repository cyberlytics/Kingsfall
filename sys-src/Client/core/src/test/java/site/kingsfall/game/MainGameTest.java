package site.kingsfall.game;

import com.badlogic.gdx.Gdx;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import site.kingsfall.GdxTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The most important test
 * Tests the game mechanics
 */
public class MainGameTest extends GdxTest {
    @Test
    public void test() {
        JSONObject startMsg = new JSONObject(String.format(
            "{'startTime': %s, 'players': 5, 'id': 0, 'unitSkins': '0,0,0,0,0', 'castleSkins': '0,0,0,0,0'}"
            , System.currentTimeMillis()));


        Gdx.app.postRunnable(() -> {
            MainGame game = new MainGame(mainApplication, startMsg);
            game.show();

            // Create Unit through snapshot
            game.messageReceived(new JSONObject(getSnapshot()));

            for (int i = 0; i < 40; i++) {
                game.render(.05f);
            }

            assertEquals(game.getGameState().getUnits().get(0).renderX, game.getGameState().getUnits().get(0).targetX);
            assertEquals(game.getGameState().getUnits().get(0).renderY, game.getGameState().getUnits().get(0).targetY);
        });
    }


    private String getSnapshot() {
        return """
{
  "data": {
    "castles": [
      {
        "gold": 31,
        "x": 512,
        "hp": 50,
        "y": 150,
        "team": 0
      },
      {
        "gold": 30,
        "x": 850,
        "hp": 50,
        "y": 400,
        "team": 1
      }
    ],
    "units": [{
      "targetY": 20,
      "x": 34,
      "targetX": 50,
      "hp": 10,
      "y": 7,
      "id": 0,
      "team": 1,
      "state": "MOVING"
    }]
  },
  "action": "snapshot"
}
                """;
    }
}

