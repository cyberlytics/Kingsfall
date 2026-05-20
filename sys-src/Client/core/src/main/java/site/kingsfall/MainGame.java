package site.kingsfall;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.viewport.*;
import site.kingsfall.entities.Unit;

import java.util.ArrayList;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class MainGame extends ApplicationAdapter {
    private ShapeRenderer shape;
    private int dragStartX, dragStartY;
    private boolean dragging = false;
    private ArrayList<Unit> units = new ArrayList<>();
    private Viewport viewport;

    @Override
    public void create() {
        viewport = new FitViewport(640, 480);
        shape = new ShapeRenderer();
        units.add(new Unit(100, 100));
        units.add(new Unit(200, 100));
        units.add(new Unit(300, 100));
        Gdx.input.setInputProcessor(new InputAdapter() {

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {

                int worldY = Gdx.graphics.getHeight() - screenY;

                if(button == Input.Buttons.LEFT) {
                    // Selection (already working on drag or click)
                    dragging = true;
                    dragStartX = screenX;
                    dragStartY = worldY;
                }

                if(button == Input.Buttons.RIGHT) {

                    // Move ONLY selected items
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

                    int endY = Gdx.graphics.getHeight() - screenY;

                    int minX = Math.min(dragStartX, screenX);
                    int maxX = Math.max(dragStartX, screenX);
                    int minY = Math.min(dragStartY, endY);
                    int maxY = Math.max(dragStartY, endY);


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
                // Draw larger or with a different color (simple for now)
                shape.rect(u.x - 2, u.y - 2, 54, 54);
            }

            shape.rect(u.x, u.y, 50, 50);
        }

        shape.end();
    }

    @Override
    public void resize(int width, int height) {
        System.out.println("Update");
        viewport.update(width, height, true);
    }
}
