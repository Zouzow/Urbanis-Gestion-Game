package com.urbanis.controller;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Vector3;
import com.urbanis.model.GameModel;
import com.urbanis.view.HudView;
import com.urbanis.view.IsometricMapView;
import java.util.Objects;

/**
 * Controller of the MVC architecture: turns the player's clicks into actions on the {@link GameModel}.
 * <p>
 * A left click on a build button selects that element; a left click on the map builds the
 * selected element there. A right click destroys the top layer of the clicked tile.
 * The controller applies no game rule itself: the model decides whether an action is allowed,
 * and the {@link HudView} asks the model why a construction was refused.
 */
public final class GameController extends InputAdapter {
    private final GameModel model;
    private final IsometricMapView mapView;
    private final HudView hud;
    // Reused for every click because Camera.unproject overwrites the vector it receives.
    private final Vector3 touchPoint;
    private String selectedElementId;

    private final float cameraStep;
    private final float zoomStep;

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

        this.cameraStep=32f;
        this.zoomStep=0.1f;
    }

    /**
     * Handles a mouse click: the left button selects or builds, the right button destroys.
     *
     * @param screenX the x coordinate of the click, in window pixels
     * @param screenY the y coordinate of the click, in window pixels (counted from the top)
     * @param pointer the pointer index, unused with a mouse
     * @param button  the mouse button that was pressed
     * @return {@code true} if the click was handled, {@code false} for any other button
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
        if (selectedElementId == null) {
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
     * This method overrides keyDown(....).
     * 
     * It checks the parameter @param keycode to know which key has been pressed.
     * 
     * Only arrows keys LEFT, RIGHT, UP and DOWN have an effect and return true,
     * all others key have no effects and return false.
     * 
     * LEFT, RIGHT, UP and DOWN, increase/decrease by 'cameraStep' the (dx,dy) tuple
     * that is passed to {@code moveCamera(....)}.
     * 
     * @return boolean
     */
    @Override
    public boolean keyDown(int keycode) {
        switch (keycode) {
            case Input.Keys.LEFT:
                mapView.moveCamera(-1.0f*cameraStep,0f);
                return true;
            case Input.Keys.RIGHT:
                mapView.moveCamera(1.0f*cameraStep,0f);
                return true;
            case Input.Keys.UP:
                mapView.moveCamera(0f,1.0f*cameraStep);
                return true;
            case Input.Keys.DOWN:
                mapView.moveCamera(0f,-1.0f*cameraStep);
                return true;
            default:
                return false;
        }
    }

    /**
     * This method overrides scrolled(....).
     * 
     * It checks the parameters @param amountX, @param amountY to detect zooming
     * and dezooming with the mouse roller.
     * 
     * Down-rolling will dezoom and Up-rolling will zoom.
     * @param amountY is passed to {@code zoomCamera(....)}.
     * 
     * @return boolean
     */
    @Override
    public boolean scrolled(float amountX, float amountY) {
        mapView.zoomCamera(amountY * zoomStep);
        return true;
    }
}
