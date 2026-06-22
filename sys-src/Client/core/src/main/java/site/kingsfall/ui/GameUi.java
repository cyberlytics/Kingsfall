package site.kingsfall.ui;

import org.json.JSONObject;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import site.kingsfall.entities.Unit;
import site.kingsfall.game.MainGame;
import site.kingsfall.network.Networkmanager;
import site.kingsfall.systems.GameState;


public class GameUi extends Table {


    private final MainGame game;
    private final GameState gameState;
    private final Networkmanager network;


    private Label timerLab;
    private Label goldLab;



    public GameUi(MainGame game) {

        this.game = game;
        this.gameState = game.getGameState();
        this.network = game.getNetworkmanager();

        //Display
        setFillParent(true);
        Table top = createTopBar();
        Table bottom = createBottomBar();

        top();

        add(top)
            .expandX()
            .fillX()
            .left()
            .padTop(15)
            .padLeft(15);

        row();

        add()
            .expandY();

        row();

        add(bottom)
            .expandX()
            .fillX()
            .padBottom(20);
    }

    public void update() {
        updateGold();
        updateTimer();
    }



    private void updateGold() {

        goldLab.setText(gameState.getGold(game.getPlayerID()) + " $");
    }



    private void updateTimer() {

        int seconds = (int)((System.currentTimeMillis() - game.getStartTime()) / 1000);
        int minutes = seconds / 60;
        seconds %= 60;
        timerLab.setText(String.format("%s : %02d", minutes, seconds));
    }



    private Table createTopBar() {

        Table top = new Table();
        top.left();
        top.add(new Label("Kingsfall", game.getSkin())).pad(10);
        timerLab = new Label("0:00", game.getSkin());
        top.add(timerLab);


        TextButton buyGoldMineButton = new TextButton("Buy Gold Mine - " + 50 + "$", game.getSkin());
        buyGoldMineButton.addListener(new ClickListener() {

                @Override
                public void clicked(InputEvent event, float x, float y) {
                    System.out.println("BUY GOLD MINE BUTTON CLICKED");
                    JSONObject msg = new JSONObject();

                    msg.put("action", "buy_mine");

                    JSONObject data = new JSONObject();

                    msg.put("data", data);

                    System.out.println("SEND JSON: " + msg.toString());
                    network.sendMsg(msg);
                }
            }
        );
        top.add().expandX();
        top.add(buyGoldMineButton).padRight(20).right();
        return top;
    }



    private Table createBottomBar() {

        Table bottom = new Table();

        TextButton buyUnit = new TextButton("Buy Unit - " + Unit.COST + "$", game.getSkin());
        buyUnit.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    JSONObject cmd = new JSONObject();

                    cmd.put("action", "buy_unit");

                    JSONObject data = new JSONObject();

                    cmd.put("data", data);


                    network.sendMsg(cmd);
                }
            }
        );

        bottom.add(buyUnit).padLeft(50);
        goldLab = new Label("0 $", game.getSkin());
        bottom.add().expandX();
        bottom.add(goldLab).padRight(20).right();

        return bottom;
    }

}
