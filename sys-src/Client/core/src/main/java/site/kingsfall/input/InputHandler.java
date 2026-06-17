package site.kingsfall.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import org.json.JSONObject;

import site.kingsfall.entities.Unit;
import site.kingsfall.game.MainGame;
import site.kingsfall.network.Networkmanager;
import org.json.JSONArray;

public class InputHandler extends InputAdapter {

    private final MainGame game;
    private final Networkmanager network;

    private float dragStartX;
    private float dragStartY;

    public InputHandler(MainGame game) {
        this.game = game;
        this.network = game.getNetworkmanager();
    }

    private Vector2 toWorld(int screenX, int screenY) {
        return new Vector2(
            screenX,
            Gdx.graphics.getHeight() - screenY
        );
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {

        if (!game.canInput()) return false;

        Vector2 world = toWorld(screenX, screenY);

        if (button == Input.Buttons.LEFT) {
            dragStartX = world.x;
            dragStartY = world.y;
        }

        if (button == Input.Buttons.RIGHT) {
            Vector2 pos = world;

            Array<Integer> selectedUnits = new Array<>();

            for (Unit u : game.getUnits()) {
                if (u.selected && u.team == game.getLocalTeam()) {
                    selectedUnits.add(u.id);
                }
            }

            if (selectedUnits.size == 0) return true;

            JSONArray unitIds = new JSONArray();

            for (Integer id : selectedUnits) {
                unitIds.put(id);
            }

            JSONObject cmd = new JSONObject();
            cmd.put("action", "move");

            JSONObject data = new JSONObject();
            data.put("unitIds", unitIds);
            data.put("targetX", pos.x);
            data.put("targetY", pos.y);

            cmd.put("data", data);

            network.sendMsg(cmd);
        }

        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {

        if (button != Input.Buttons.LEFT) return false;

        Vector2 end = toWorld(screenX, screenY);

        float endX = end.x;
        float endY = end.y;

        if (game.getSelectionSystem().isClick(
            dragStartX, dragStartY, endX, endY)) {

            game.getSelectionSystem().selectClick(
                game.getUnits(),
                endX,
                endY,
                game.getLocalTeam()
            );

        } else {

            game.getSelectionSystem().selectBox(
                game.getUnits(),
                dragStartX, dragStartY,
                endX, endY,
                game.getLocalTeam()
            );
        }

        return true;
    }
}
