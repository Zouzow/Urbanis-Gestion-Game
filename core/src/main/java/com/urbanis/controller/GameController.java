package com.urbanis.controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Vector3;
import com.urbanis.model.GameModel;
import com.urbanis.view.HudView;
import com.urbanis.view.IsometricMapView;
import java.util.Objects;

/**
 * Controller of the MVC architecture: turns the player's clicks into actions on the {@link GameModel}
 * and moves the map camera.
 * <p>
 * A left click on a build button selects that element; a left click on the map builds the
 * selected element there. A right click destroys the top layer of the clicked tile.
 * A click on the HUD never reaches the map behind it.
 * The arrow keys move the map and the mouse wheel zooms in and out.
 * The controller applies no game rule itself: the model decides whether an action is allowed,
 * and the {@link HudView} asks the model why a construction was refused.
 */
public final class GameController extends InputAdapter {
    private final GameModel model;
    private final IsometricMapView mapView;
    private final HudView hud;
    // Reused for every click because Camera.unproject overwrites the vector it receives.
    private final Vector3 touchPoint;
    // In screen pixels per second at zoom 1.
    private final float cameraSpeed = 400f;
    private final float zoomStep = 0.1f;
    private String selectedElementId;

    /**
     * Creates a controller acting on the given model and reading clicks through the given views.
     * No element is selected at first.
     *
     * @param model   the game model to act on
     * @param mapView the map view, whose camera and projection convert a click into a tile
     * @param hud     the HUD, which holds the build buttons and displays refusals
     * @throws NullPointerException if any argument is {@code null}
     */
    public GameController(GameModel model, IsometricMapView mapView, HudView hud) {
        this.model = Objects.requireNonNull(model, "model must not be null");
        this.mapView = Objects.requireNonNull(mapView, "mapView must not be null");
        this.hud = Objects.requireNonNull(hud, "hud must not be null");
        this.touchPoint = new Vector3();
    }

    /**
     * Handles a mouse click: the left button selects or builds, the right button destroys.
     *
     * @param screenX the x coordinate of the click, in window pixels
     * @param screenY the y coordinate of the click, in window pixels (counted from the top)
     * @param pointer the pointer index, unused with a mouse
     * @param button  the mouse button that was pressed
     * @return {@code true} if the click was handled, {@code false} if it had no effect
     */
    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT) {
            return handleLeftClick(screenX, screenY);
        }
        if (button == Input.Buttons.RIGHT) {
            return handleRightClick(screenX, screenY);
        }
        return false;
    }

    private boolean handleLeftClick(int screenX, int screenY) {
        // The HUD is drawn over the map, so it gets the click first.
        String clickedId = hud.getPrototypeIdAt(screenX, screenY);
        if (clickedId != null) {
            selectElement(clickedId);
            return true;
        }
        if (selectedElementId == null || hud.covers(screenX, screenY)) {
            return false;
        }
        GridPoint2 cell = toGrid(screenX, screenY);
        if (model.construct(cell.x, cell.y, selectedElementId)) {
            hud.clearMessage();
        } else {
            hud.showRefusalFor(cell.x, cell.y, selectedElementId);
        }
        return true;
    }

    private boolean handleRightClick(int screenX, int screenY) {
        if (hud.covers(screenX, screenY)) {
            return false;
        }
        GridPoint2 cell = toGrid(screenX, screenY);
        model.destroyTopLayer(cell.x, cell.y);
        return true;
    }

    private void selectElement(String elementId) {
        // Clicking the selected button again clears the selection.
        if (elementId.equals(selectedElementId)) {
            selectedElementId = null;
        } else {
            selectedElementId = elementId;
        }
        hud.setSelectedElementId(selectedElementId);
    }

    private GridPoint2 toGrid(int screenX, int screenY) {
        touchPoint.set(screenX, screenY, 0f);
        mapView.getCamera().unproject(touchPoint);
        return mapView.getProjection().worldToGrid(touchPoint.x, touchPoint.y);
    }

    /**
     * Moves the map camera while arrow keys are held down. Called once per frame by
     * {@code UrbanisGame}; the distance depends on the elapsed time, so the camera moves at
     * the same speed whatever the frame rate.
     *
     * @param deltaSeconds the time elapsed since the previous frame, in seconds
     */
    public void update(float deltaSeconds) {
        float distance = cameraSpeed * deltaSeconds;
        float dx = 0f;
        float dy = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            dx -= distance;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            dx += distance;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            dy += distance;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            dy -= distance;
        }
        if (dx != 0f || dy != 0f) {
            mapView.moveCamera(dx, dy);
        }
    }

    /**
     * Zooms the map in or out with the mouse wheel: scrolling down zooms out, scrolling up zooms in.
     *
     * @param amountX the horizontal scroll amount, ignored
     * @param amountY the vertical scroll amount, positive when scrolling down
     * @return {@code true} if the wheel was scrolled vertically, {@code false} otherwise
     */
    @Override
    public boolean scrolled(float amountX, float amountY) {
        if (amountY == 0f) {
            return false;
        }
        mapView.zoomCamera(amountY * zoomStep);
        return true;
    }
}
