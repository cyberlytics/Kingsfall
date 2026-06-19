package site.kingsfall.ui;

import org.json.JSONObject;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import site.kingsfall.Main;
import site.kingsfall.network.Networkmanager;

public class LoginScreen extends ScreenAdapter implements Networkmanager.MessageI {
    private static final String ACTION = "login";

    private final Main main;
    private Viewport viewport;
    private Stage stage;
    private Label feedbackLab;


    public LoginScreen(Main main) {
        this.main = main;

        main.getNetworkmanager().registerReceiver(ACTION, this);
        main.getNetworkmanager().registerReceiver("register", this);
    }

    public static boolean passwordsMatch (String pw1,String pw2) {
        if (pw1.equals(pw2)){
            return true;
        }
        else{
            return false;
        }
    }
    

    @Override
    public void show() {
        viewport = new FitViewport(Main.WIDTH, Main.HEIGHT);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        Table group = new Table();

        // TODO Delete
        // Direct Start
        TextButton guestBtn = new TextButton("Direct Start (Debug)", main.getSkin());
        guestBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                main.messageReceived(new JSONObject(String.format(
                    "{'data': {'startTime': %s, 'players': 5, 'id': 0, 'unitSkins': '0,0,0,0,0', 'castleSkins': '0,0,0,0,0'}}"
                    , System.currentTimeMillis())));
            }
        });
        group.add(guestBtn).size(.3f * Main.WIDTH, .08f * Main.HEIGHT).padBottom(.1f * Main.HEIGHT).colspan(2).row();

        // Login & Register
        group.add(createLogin()).colspan(1).padRight(.1f * Main.WIDTH);
        group.add(createRegister()).colspan(1).row();

        feedbackLab = new Label("", main.getSkin());
        feedbackLab.setColor(.9f, .35f, .05f, 1);
        group.add(feedbackLab).padTop(10).colspan(2).row();


        // TODO Delete
        // Quick Login
        Button quickLogin = new TextButton("Quick Login (Debug)", main.getSkin());
        quickLogin.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                messageReceived(new JSONObject("{'data': {'successful': true}}"));
            }
        });
        group.add(quickLogin).colspan(2).row();

        group.setFillParent(true);
        group.center();

        stage.addActor(group);
    }


    @Override
    public void messageReceived(JSONObject msg) {
        msg = msg.getJSONObject("data");
        if (msg.getBoolean("successful")) {
            Gdx.app.postRunnable(() -> {
                main.setScreen(new MainUI(main));
            });
        } else {
            feedbackLab.setText(msg.getString("error"));
        }
    }

    public static String getMsg(JSONObject msg){
         msg = msg.getJSONObject("data");
         if(!msg.getBoolean("successful")) {
            return msg.getString("error");
         }

         else{
            return String.valueOf(msg.getBoolean("successful"));
         }
    }

        public static JSONObject creatLoginMsg(String name, String password) {

        JSONObject msg = new JSONObject();
        msg.put("action", ACTION);
        JSONObject data = new JSONObject();
        data.put("username", name);
        data.put("password", password);
        msg.put("data", data);

        return msg;
    }

        public static JSONObject creatRegisterMsg(String regName, String regPassword) {

            JSONObject msg = new JSONObject();
            msg.put("action", "register");
            JSONObject data = new JSONObject();
            data.put("username", regName);
            data.put("password", regPassword);
            data.put("register", true);
            msg.put("data", data);

        return msg;
    }    


    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act();
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }



    // -----------------
    // UI
    // -----------------

    private Table createLogin() {

        float width = .3f * Main.HEIGHT;
        float height = .08f * Main.HEIGHT;
        float pad = .05f * Main.HEIGHT;

        Table group = new Table();


        // Login Label
        Label lab = new Label("Login", main.getSkin());
        group.add(lab).colspan(2).row();

        // Name
        Label nameLab = new Label("Name", main.getSkin());
        group.add(nameLab).fill().padTop(pad);
        TextField nameInp = new TextField("", main.getSkin());
        group.add(nameInp).size(width, 50).padTop(pad).row();

        // Password
        Label pwLab = new Label("Password", main.getSkin());
        group.add(pwLab).fill().padTop(pad).padRight(20);
        TextField pwInp = new TextField("", main.getSkin());
        pwInp.setPasswordMode(true);
        pwInp.setPasswordCharacter('*');
        group.add(pwInp).size(width, 50).padTop(pad).row();

        // Login
        TextButton loginBtn = new TextButton("Login", main.getSkin());
        loginBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                /*JSONObject msg = new JSONObject();
                msg.put("action", ACTION);
                JSONObject data = new JSONObject();
                data.put("username", nameInp.getText());
                data.put("password", pwInp.getText());
                msg.put("data", data);
                */
               JSONObject msg =creatLoginMsg(nameInp.getText(),pwInp.getText());

                main.getNetworkmanager().sendMsg(msg);
            }
        });
        group.add(loginBtn).size(width, height).pad(pad).colspan(2).row();

        return group;
    }


    private Table createRegister() {
        float width = .3f * Main.HEIGHT;
        float height = .08f * Main.HEIGHT;
        float pad = .05f * Main.HEIGHT;

        Table group = new Table();

        // Register Label
        Label lab = new Label("Register", main.getSkin());
        group.add(lab).colspan(2).row();

        // Name
        Label nameLab = new Label("Name", main.getSkin());
        group.add(nameLab).fill().padTop(pad);
        TextField nameInp = new TextField("", main.getSkin());
        group.add(nameInp).size(width, 50).padTop(pad).row();

        // Password
        Label pwLab = new Label("Password", main.getSkin());
        group.add(pwLab).fill().padTop(pad);
        TextField pwInp = new TextField("", main.getSkin());
        pwInp.setPasswordMode(true);
        pwInp.setPasswordCharacter('*');
        group.add(pwInp).size(width, 50).padTop(pad).row();

        // Password Repition
        Label pw2Lab = new Label("Repeat Password", main.getSkin());
        group.add(pw2Lab).fill().padTop(pad).padRight(20);
        TextField pw2Inp = new TextField("", main.getSkin());
        pw2Inp.setPasswordMode(true);
        pw2Inp.setPasswordCharacter('*');
        group.add(pw2Inp).size(width, 50).padTop(pad).row();

        // Register Button
        TextButton registerBtn = new TextButton("Register", main.getSkin());
        registerBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                //pw2Inp.getText().equals(pwInp.getText())
                if (passwordsMatch(pw2Inp.getText(),pwInp.getText() )) {
                    /* 
                    JSONObject msg = new JSONObject();
                    msg.put("action", "register");
                    JSONObject data = new JSONObject();
                    data.put("username", nameInp.getText());
                    data.put("password", nameInp.getText());
                    data.put("register", true);
                    msg.put("data", data);
                    */
                   JSONObject msg= creatRegisterMsg(nameInp.getText(), pwInp.getText());

                    main.getNetworkmanager().sendMsg(msg);
                } else {
                    feedbackLab.setText("Passwords don't match");
                }
            }
        });
        group.add(registerBtn).size(width, height).pad(pad).colspan(2).row();

        return group;
    }
}
