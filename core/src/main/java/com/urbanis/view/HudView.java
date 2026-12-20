package com.urbanis.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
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
    private final Map<String, TextureRegion> textures;
    private final OrthographicCamera camera;
    private final BitmapFont font;
    private final Texture whitePixel;
    private final GlyphLayout layout;

    private final List<PlaceableElement> cachedPrototypes;
    private final List<Boolean> affordableFlags;
    private final List<Rectangle> buttonBounds;

    private final float padding = 8f;
    private final float topBarHeight = 36f;
    private final float buttonWidth = 118f;
    private final float buttonHeight = 78f;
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

    /**
     * Creates the HUD view and loads the initial display state from the model.
     *
     * @param model    the game model to read in read-only mode
     * @param textures texture lookup keyed by element id for menu icons
     * @throws NullPointerException if {@code model} or {@code textures} is {@code null}
     */
    public HudView(GameModel model, Map<String, TextureRegion> textures) {
        this.model = Objects.requireNonNull(model, "model must not be null");
        this.textures = Objects.requireNonNull(textures, "textures must not be null");

        this.viewportWidth = Math.max(1, Gdx.graphics.getWidth());
        this.viewportHeight = Math.max(1, Gdx.graphics.getHeight());
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, viewportWidth, viewportHeight);

        this.font = new BitmapFont();
        this.layout = new GlyphLayout();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        this.whitePixel = new Texture(pixmap);
        pixmap.dispose();

        this.cachedPrototypes = new ArrayList<>();
        this.affordableFlags = new ArrayList<>();
        this.buttonBounds = new ArrayList<>();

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
            for (int i = 0; i < cachedPrototypes.size(); i++) {
                drawButton(batch, cachedPrototypes.get(i), buttonBounds.get(i), affordableFlags.get(i));
            }
        } finally {
            batch.setColor(Color.WHITE);
            font.setColor(Color.WHITE);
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
     * Returns the element id of the build button under the given LibGDX screen
     * coordinates (origin at top-left), or {@code null} if none was hit.
     *
     * @param screenX pointer X coordinate in window pixels
     * @param screenY pointer Y coordinate in window pixels (top-down)
     * @return clicked element id, or {@code null}
     */
    public String getPrototypeIdAt(int screenX, int screenY) {
        float hudY = viewportHeight - screenY;
        for (int i = 0; i < buttonBounds.size(); i++) {
            if (buttonBounds.get(i).contains(screenX, hudY)) {
                return cachedPrototypes.get(i).getId();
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
            showMessage("Cannot build outside the map.");
        } else if (!affordable) {
            showMessage("Not enough gold for " + elementId + ".");
        } else if (!model.canBuildAt(gridX, gridY, elementId)) {
            showMessage("Cannot place " + elementId + " on this tile.");
        } else {
            clearMessage();
        }
    }

    /**
     * Hides the current refusal alert immediately.
     */
    public void clearMessage() {
        this.statusMessage = null;
        this.messageTimeLeft = 0f;
    }

    /**
     * Releases the font and 1x1 pixel texture owned by this HUD.
     */
    @Override
    public void dispose() {
        font.dispose();
        whitePixel.dispose();
    }

    private void showMessage(String message) {
        this.statusMessage = message;
        this.messageTimeLeft = messageDuration;
    }

    private void refreshFromModel() {
        cachedBalance = model.getBalance();
        cachedGoalBalance = model.getGoalBalance();
        cachedGoalReached = model.isGoalReached();
        cachedMapName = model.getMapName();

        cachedPrototypes.clear();
        cachedPrototypes.addAll(model.getPrototypes());
        affordableFlags.clear();
        for (PlaceableElement element : cachedPrototypes) {
            affordableFlags.add(model.canAfford(element.getId()));
        }
        layoutButtons();
    }

    private void layoutButtons() {
        buttonBounds.clear();
        float x = padding;
        float y = padding;
        for (int i = 0; i < cachedPrototypes.size(); i++) {
            if (x + buttonWidth > viewportWidth - padding && x > padding) {
                x = padding;
                y += buttonHeight + padding;
            }
            buttonBounds.add(new Rectangle(x, y, buttonWidth, buttonHeight));
            x += buttonWidth + padding;
        }
    }

    private void renderTopBar(SpriteBatch batch) {
        float barY = viewportHeight - topBarHeight;
        drawRect(batch, 0f, barY, viewportWidth, topBarHeight, panelColor);
        drawRect(batch, 0f, barY, viewportWidth, 1f, Color.GRAY);

        font.setColor(Color.WHITE);
        String title = (cachedMapName == null || cachedMapName.isEmpty()) ? "Urbanis" : cachedMapName;
        String goldText = cachedGoalBalance > 0
            ? "Gold: " + cachedBalance + " / " + cachedGoalBalance
            : "Gold: " + cachedBalance;
        String leftText = title + "   |   " + goldText;
        layout.setText(font, leftText);
        float leftWidth = layout.width;
        float textY = barY + (topBarHeight + layout.height) / 2f;
        font.draw(batch, leftText, padding + 4f, textY);

        String rightText = cachedGoalReached
            ? "Goal reached!"
            : "Left click: build  |  Right click: destroy";
        Color rightColor = cachedGoalReached ? Color.GREEN : Color.LIGHT_GRAY;
        layout.setText(font, rightText);
        if (leftWidth + layout.width + 3f * padding + 8f < viewportWidth) {
            font.setColor(rightColor);
            font.draw(batch, rightText, viewportWidth - layout.width - padding - 4f, textY);
            font.setColor(Color.WHITE);
        }
    }

    private void renderStatusMessage(SpriteBatch batch) {
        if (statusMessage == null) {
            return;
        }
        layout.setText(font, statusMessage);
        float boxWidth = Math.max(0f, Math.min(viewportWidth - 2f * padding, layout.width + 24f));
        float boxHeight = 28f;
        float boxX = (viewportWidth - boxWidth) / 2f;
        float boxY = viewportHeight - topBarHeight - padding - boxHeight;

        drawRect(batch, boxX, boxY, boxWidth, boxHeight, alertBgColor);
        drawBorder(batch, boxX, boxY, boxWidth, boxHeight, 1f, Color.RED);

        font.setColor(Color.WHITE);
        String fitted = fitText(statusMessage, boxWidth - 16f);
        layout.setText(font, fitted);
        font.draw(batch, fitted, boxX + (boxWidth - layout.width) / 2f,
            boxY + (boxHeight + layout.height) / 2f);
    }

    private void drawButton(SpriteBatch batch, PlaceableElement element, Rectangle rect, boolean affordable) {
        boolean selected = element.getId().equals(selectedElementId);
        drawRect(batch, rect.x, rect.y, rect.width, rect.height, affordable ? panelColor : disabledBgColor);
        drawBorder(batch, rect.x, rect.y, rect.width, rect.height,
            selected ? 3f : 1f, selected ? Color.GOLD : Color.GRAY);

        TextureRegion region = textures.get(element.getId());
        if (region != null) {
            int regionW = Math.max(1, region.getRegionWidth());
            int regionH = Math.max(1, region.getRegionHeight());
            float scale = Math.min(44f / regionW, 30f / regionH);
            float drawW = regionW * scale;
            float drawH = regionH * scale;
            batch.setColor(affordable ? Color.WHITE : Color.GRAY);
            batch.draw(region, rect.x + (rect.width - drawW) / 2f,
                rect.y + 42f + (30f - drawH) / 2f, drawW, drawH);
            batch.setColor(Color.WHITE);
        }

        font.setColor(affordable ? Color.WHITE : Color.LIGHT_GRAY);
        drawCenteredText(batch, fitText(element.getId(), rect.width - 10f), rect, rect.y + 37f);

        String cost = element.getIncome() > 0
            ? element.getPrice() + "g (+" + element.getIncome() + ")"
            : element.getPrice() + "g";
        font.setColor(!affordable ? Color.RED : (element.getIncome() > 0 ? Color.GREEN : Color.WHITE));
        drawCenteredText(batch, fitText(cost, rect.width - 10f), rect, rect.y + 19f);
    }

    private void drawCenteredText(SpriteBatch batch, String text, Rectangle rect, float textY) {
        layout.setText(font, text);
        font.draw(batch, text, rect.x + (rect.width - layout.width) / 2f, textY);
    }

    private void drawRect(SpriteBatch batch, float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(whitePixel, x, y, width, height);
    }

    private void drawBorder(SpriteBatch batch, float x, float y, float width, float height,
                            float thickness, Color color) {
        drawRect(batch, x, y + height - thickness, width, thickness, color);
        drawRect(batch, x, y, width, thickness, color);
        drawRect(batch, x, y, thickness, height, color);
        drawRect(batch, x + width - thickness, y, thickness, height, color);
    }

    private String fitText(String text, float maxWidth) {
        layout.setText(font, text);
        if (layout.width <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int end = text.length() - 1;
        while (end > 0) {
            String candidate = text.substring(0, end) + ellipsis;
            layout.setText(font, candidate);
            if (layout.width <= maxWidth) {
                return candidate;
            }
            end--;
        }
        return ellipsis;
    }
}
