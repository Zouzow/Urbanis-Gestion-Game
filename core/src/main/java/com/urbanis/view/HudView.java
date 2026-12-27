package com.urbanis.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.urbanis.model.GameModel;
import com.urbanis.model.entity.PlaceableElement;
import com.urbanis.model.observer.Observer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Renders the game HUD (map name, gold balance, goal status, dynamic build menu,
 * and refusal alerts) using only built-in LibGDX resources.
 * <p>
 * Implements the pull-based {@link Observer} pattern: {@link #update()} refreshes
 * the cached display state from {@link GameModel} in read-only mode.
 * Registration via {@code model.addObserver(hudView)} is performed by {@code UrbanisGame}.
 */
public final class HudView implements Observer, Disposable {
    private final GameModel model;
    private final OrthographicCamera camera;
    private final HudPainter painter;
    private final List<BuildButton> buttons;

    private final float padding = 8f;
    private final float topBarHeight = 36f;
    private final float topBarPadding = 12f;
    private final float buttonWidth = 118f;
    private final float buttonHeight = 78f;
    private final float alertHeight = 28f;
    private final float alertHorizontalPadding = 12f;
    private final float borderThickness = 1f;
    private final float messageDuration = 3f;

    private final Color panelColor = new Color(0.10f, 0.12f, 0.16f, 0.90f);
    private final Color disabledBgColor = new Color(0.18f, 0.13f, 0.14f, 0.85f);
    private final Color alertBgColor = new Color(0.55f, 0.14f, 0.14f, 0.92f);

    private int viewportWidth;
    private int viewportHeight;
    private int cachedBalance;
    private int cachedGoalBalance;
    private boolean cachedGoalReached;
    private String cachedMapName;

    private String selectedElementId;
    private String statusMessage;
    private float messageTimeLeft;

    private final Color infoBgColor = new Color(0.12f, 0.42f, 0.20f, 0.92f);
    private final Color infoBorderColor = Color.GREEN;
    private final Color errorBorderColor = Color.RED;
    private boolean statusIsError;

    /**
     * Creates the HUD view and loads the initial display state from the model.
     *
     * @param model    the game model to read in read-only mode
     * @param textures texture lookup keyed by element id for menu icons
     * @throws NullPointerException  if {@code model} or {@code textures} is {@code null}
     * @throws IllegalStateException if a prototype id has no matching texture
     */
    public HudView(GameModel model, Map<String, TextureRegion> textures) {
        this.model = Objects.requireNonNull(model, "model must not be null");
        Objects.requireNonNull(textures, "textures must not be null");

        this.viewportWidth = Math.max(1, Gdx.graphics.getWidth());
        this.viewportHeight = Math.max(1, Gdx.graphics.getHeight());
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, viewportWidth, viewportHeight);

        this.painter = new HudPainter();
        this.buttons = new ArrayList<>();
        createButtons(textures);
        layoutButtons();
        refreshFromModel();
    }

    /**
     * Refreshes cached balance, goal state, and button affordability whenever
     * {@link GameModel} notifies a state change.
     */
    @Override
    public void update() {
        refreshFromModel();
    }

    /**
     * Draws the top bar, any active refusal alert, and the dynamic build menu.
     *
     * @param batch the shared {@link SpriteBatch} owned by {@code UrbanisGame}
     * @throws NullPointerException if {@code batch} is {@code null}
     */
    public void render(SpriteBatch batch) {
        Objects.requireNonNull(batch, "batch must not be null");
        if (messageTimeLeft > 0f) {
            messageTimeLeft -= Gdx.graphics.getDeltaTime();
            if (messageTimeLeft <= 0f) {
                clearMessage();
            }
        }

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        try {
            renderTopBar(batch);
            renderStatusMessage(batch);
            for (BuildButton button : buttons) {
                button.draw(batch, button.getElementId().equals(selectedElementId));
            }
        } finally {
            batch.setColor(Color.WHITE);
            batch.end();
        }
    }

    /**
     * Updates the screen-space camera and button layout on window resize.
     *
     * @param width  new window width in pixels
     * @param height new window height in pixels
     */
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        this.viewportWidth = width;
        this.viewportHeight = height;
        camera.setToOrtho(false, viewportWidth, viewportHeight);
        layoutButtons();
    }

    /**
     * Tells whether the given LibGDX screen coordinates (origin at top-left) are on the top bar
     * or on a build button, so that the controller does not send the click to the map behind.
     *
     * @param screenX pointer X coordinate in window pixels
     * @param screenY pointer Y coordinate in window pixels (top-down)
     * @return {@code true} if the HUD covers the map at this point
     */
    public boolean covers(int screenX, int screenY) {
        return screenY < topBarHeight || getPrototypeIdAt(screenX, screenY) != null;
    }

    /**
     * Returns the element id of the build button under the given LibGDX screen
     * coordinates (origin at top-left), or {@code null} if none was hit.
     *
     * @param screenX pointer X coordinate in window pixels
     * @param screenY pointer Y coordinate in window pixels (top-down)
     * @return clicked element id, or {@code null}
     */
    public String getPrototypeIdAt(int screenX, int screenY) {
        float hudY = viewportHeight - screenY;
        for (BuildButton button : buttons) {
            if (button.contains(screenX, hudY)) {
                return button.getElementId();
            }
        }
        return null;
    }

    /**
     * Highlights the button matching the element currently selected by the controller.
     *
     * @param elementId element id to highlight, or {@code null} for no selection
     */
    public void setSelectedElementId(String elementId) {
        this.selectedElementId = elementId;
    }

    /**
     * Queries the model to display why building {@code elementId} at
     * {@code (gridX, gridY)} was refused, without duplicating game rules in the view.
     *
     * @param gridX     target column on the map
     * @param gridY     target row on the map
     * @param elementId identifier of the element the player tried to build
     * @throws NullPointerException     if {@code elementId} is {@code null}
     * @throws IllegalArgumentException if no prototype matches {@code elementId}
     */
    public void showRefusalFor(int gridX, int gridY, String elementId) {
        Objects.requireNonNull(elementId, "elementId must not be null");
        // Check affordability first so an unknown element id always throws, even outside the map.
        boolean affordable = model.canAfford(elementId);
        if (!model.isInside(gridX, gridY)) {
            showError("Cannot build outside the map.");
        } else if (!affordable) {
            showError("Not enough gold for " + elementId + ".");
        } else if (!model.canBuildAt(gridX, gridY, elementId)) {
            showError("Cannot place " + elementId + " on this tile.");
        } else {
            clearMessage();
        }
    }

    /**
     * Returns the refusal alert being displayed. Only visible in the package, for the tests.
     *
     * @return the message, or {@code null} if there is none
     */
    public String getStatusMessage() {
        return statusMessage;
    }

    /**
     * Hides the current refusal alert immediately.
     */
    public void clearMessage() {
        this.statusMessage = null;
        this.statusIsError = false;
        this.messageTimeLeft = 0f;
    }

    /**
     * Releases the font and the texture used to draw the HUD.
     */
    @Override
    public void dispose() {
        painter.dispose();
    }

    private void createButtons(Map<String, TextureRegion> textures) {
        for (PlaceableElement element : model.getPrototypes()) {
            TextureRegion icon = textures.get(element.getId());
            if (icon == null) {
                throw new IllegalStateException("Missing texture for id: " + element.getId());
            }
            buttons.add(new BuildButton(element, icon, painter, panelColor, disabledBgColor));
        }
    }

    private void showMessage(String message,boolean isError) {
        this.statusMessage = message;
        this.statusIsError = isError;
        this.messageTimeLeft = messageDuration;
    }

    private void refreshFromModel() {
        cachedBalance = model.getBalance();
        cachedGoalBalance = model.getGoalBalance();
        cachedGoalReached = model.isGoalReached();
        cachedMapName = model.getMapName();

        for (BuildButton button : buttons) {
            button.setAffordable(model.canAfford(button.getElementId()));
        }
    }

    private void layoutButtons() {
        float x = padding;
        float y = padding;
        for (BuildButton button : buttons) {
            if (x + buttonWidth > viewportWidth - padding && x > padding) {
                x = padding;
                y += buttonHeight + padding;
            }
            button.setBounds(x, y, buttonWidth, buttonHeight);
            x += buttonWidth + padding;
        }
    }

    private void renderTopBar(SpriteBatch batch) {
        float barY = viewportHeight - topBarHeight;
        painter.drawRect(batch, 0f, barY, viewportWidth, topBarHeight, panelColor);
        painter.drawRect(batch, 0f, barY, viewportWidth, borderThickness, Color.GRAY);

        String title = (cachedMapName == null || cachedMapName.isEmpty()) ? "Urbanis" : cachedMapName;
        String goldText = cachedGoalBalance > 0
            ? "Gold: " + cachedBalance + " / " + cachedGoalBalance
            : "Gold: " + cachedBalance;
        String leftText = title + "   |   " + goldText;
        float leftWidth = painter.getTextWidth(leftText);
        float textY = barY + (topBarHeight + painter.getTextHeight(leftText)) / 2f;
        painter.drawText(batch, leftText, topBarPadding, textY, Color.WHITE);

        String rightText = cachedGoalReached
            ? "Goal reached!"
            : "Left click: build  |  Right click: destroy  |  Arrows: move  |  Wheel: zoom |  F5: save  |  F9: load";
        Color rightColor = cachedGoalReached ? Color.GREEN : Color.LIGHT_GRAY;
        float rightWidth = painter.getTextWidth(rightText);
        if (leftWidth + rightWidth + 2f * topBarPadding + padding < viewportWidth) {
            painter.drawText(batch, rightText, viewportWidth - rightWidth - topBarPadding, textY, rightColor);
        }
    }

    private void renderStatusMessage(SpriteBatch batch) {
        if (statusMessage == null) {
            return;
        }
        float boxWidth = Math.max(0f, Math.min(viewportWidth - 2f * padding,
            painter.getTextWidth(statusMessage) + 2f * alertHorizontalPadding));
        float boxX = (viewportWidth - boxWidth) / 2f;
        float boxY = viewportHeight - topBarHeight - padding - alertHeight;


        Color bgColor = statusIsError ? alertBgColor : infoBgColor;
        Color borderColor = statusIsError ? errorBorderColor : infoBorderColor;
        painter.drawRect(batch, boxX, boxY, boxWidth, alertHeight, bgColor);
        painter.drawBorder(batch, boxX, boxY, boxWidth, alertHeight, borderThickness, borderColor);

        String fitted = painter.fitText(statusMessage, boxWidth - 2f * padding);
        painter.drawCenteredText(batch, fitted, boxX, boxWidth,
            boxY + (alertHeight + painter.getTextHeight(fitted)) / 2f, Color.WHITE);
    }

    /**
     * Displays an informational message in a green-bordered box.
     *
     * @param message the text to show to the player
     * @throws NullPointerException if {@code message} is {@code null}
     */
    public void showInfo(String message) {
        showMessage(Objects.requireNonNull(message, "message must not be null"), false);
    }

    /**
     * Displays an error message in a red-bordered box.
     *
     * @param message the text to show to the player
     * @throws NullPointerException if {@code message} is {@code null}
     */
    public void showError(String message) {
        showMessage(Objects.requireNonNull(message, "message must not be null"), true);
    }
}
