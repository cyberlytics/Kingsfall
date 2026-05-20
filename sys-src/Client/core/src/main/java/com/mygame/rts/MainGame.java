package com.mygame.rts;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.mygame.rts.entities.Unit;

import java.util.ArrayList;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class MainGame extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture image;
    private ShapeRenderer shape;
    Unit unit;
    float dragStartX;
    float dragStartY;
    boolean dragging = false;
    ArrayList<Unit> units = new ArrayList<>();

    @Override
    public void create() {
        batch = new SpriteBatch();
        image = new Texture("libgdx.png");
        shape = new ShapeRenderer();
        units.add(new Unit(100, 100));
        units.add(new Unit(200, 100));
        units.add(new Unit(300, 100));
        Gdx.input.setInputProcessor(new InputAdapter() {

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {

                float worldY = Gdx.graphics.getHeight() - screenY;

                if(button == Input.Buttons.LEFT) {
                    // seleção (já está funcionando no drag ou clique)
                    dragging = true;
                    dragStartX = screenX;
                    dragStartY = worldY;
                }

                if(button == Input.Buttons.RIGHT) {

                    // mover SOMENTE selecionadas
                    for(Unit u : units) {
                        if(u.selected) {
                            u.targetX = screenX;
                            u.targetY = worldY;
                        }
                    }
                }

                return true;
            }
            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {

                if(button == Input.Buttons.LEFT) {

                    dragging = false;

                    float endX = screenX;
                    float endY = Gdx.graphics.getHeight() - screenY;

                    float minX = Math.min(dragStartX, endX);
                    float maxX = Math.max(dragStartX, endX);
                    float minY = Math.min(dragStartY, endY);
                    float maxY = Math.max(dragStartY, endY);

                    for(Unit u : units) {
                        u.selected = false;
                    }

                    for(Unit u : units) {
                        if(u.x >= minX && u.x <= maxX &&
                            u.y >= minY && u.y <= maxY) {

                            u.selected = true;
                        }
                    }
                }

                return true;
            }
        });
    }

    @Override
    public void render() {

        for(Unit u : units) {
            u.update();
        }
        // clean display
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // draw on display
        shape.begin(ShapeRenderer.ShapeType.Filled);

        for(Unit u : units) {

            if(u.selected) {
                // desenha maior ou cor diferente (simples por enquanto)
                shape.rect(u.x - 2, u.y - 2, 54, 54);
            }

            shape.rect(u.x, u.y, 50, 50);
        }

        shape.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();
    }
}
