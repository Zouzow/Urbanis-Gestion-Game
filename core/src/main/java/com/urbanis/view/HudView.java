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
 * Renders the game HUD (map name, gold balance, goal/victory state, dynamic
 * build menu, and refusal alerts) using only built-in LibGDX resources.
 * <p>
 * Implements {@link Observer} to refresh its cached display state whenever
 * {@link GameModel} notifies a change, and never calls any mutating method
 * on the model.
 */
public class HudView implements Observer, Disposable {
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
    private final float gap = 8f;
    private final float topBarHeight = 36f;
    private final float buttonWidth = 118f;
    private final float buttonHeight = 78f;
    private final float messageDuration = 3f;

    private final Color barColor = new Color(0.09f, 0.11f, 0.15f, 0.88f);
    private final Color buttonColor = new Color(0.16f, 0.19f, 0.25f, 0.92f);
    private final Color buttonDisabledColor = new Color(0.18f, 0.13f, 0.14f, 0.84f);
    private final Color normalBorderColor = new Color(0.40f, 0.46f, 0.56f, 0.90f);
    private final Color selectedBorderColor = new Color(0.98f, 0.80f, 0.25f, 1f);
    private final Color alertBackgroundColor = new Color(0.55f, 0.14f, 0.14f, 0.92f);
    private final Color victoryTextColor = new Color(0.45f, 0.95f, 0.55f, 1f);
    private final Color unaffordableTextColor = new Color(1f, 0.48f, 0.48f, 1f);
    private final Color incomeTextColor = new Color(0.58f, 0.92f, 0.62f, 1f);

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
     * Creates the HUD view and registers it as an observer of the model.
     *
     * @param model    the game model to observe in read-only mode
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
        this.model.addObserver(this);
    }

    /**
     * Called by {@link GameModel} after every state change (construction,
     * destruction, or income payment). Re-reads the values displayed by the HUD.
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
        updateMessageTimer(Gdx.graphics.getDeltaTime());

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        try {
            renderTopBar(batch);
            renderStatusMessage(batch);
            renderBuildMenu(batch);
        } finally {
            batch.setColor(Color.WHITE);
            font.setColor(Color.WHITE);
            font.getData().setScale(1f);
            batch.end();
        }
    }

    /**
     * Updates the screen-space camera and button positions when the window resizes.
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
     * Returns the identifier of the build-menu button containing the given
     * LibGDX screen coordinates (origin at the top-left corner).
     *
     * @param screenX pointer X coordinate in window pixels
     * @param screenY pointer Y coordinate in window pixels (top-down)
     * @return the element id of the clicked button, or {@code null} if none was hit
     */
    public String getPrototypeIdAt(int screenX, int screenY) {
        float hudY = viewportHeight - screenY;
        int count = Math.min(buttonBounds.size(), cachedPrototypes.size());
        for (int i = 0; i < count; i++) {
            if (buttonBounds.get(i).contains(screenX, hudY)) {
                return cachedPrototypes.get(i).getId();
            }
        }
        return null;
    }

    /**
     * Highlights the button corresponding to the currently selected element.
     *
     * @param elementId element identifier to highlight, or {@code null} for no selection
     */
    public void setSelectedElementId(String elementId) {
        this.selectedElementId = elementId;
    }

    /**
     * Returns the identifier currently highlighted in the build menu.
     *
     * @return selected element id, or {@code null} if none
     */
    public String getSelectedElementId() {
        return selectedElementId;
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
        if (!model.isInside(gridX, gridY)) {
            showMessage("Cannot build outside the map.");
        } else if (!model.canAfford(elementId)) {
            showMessage("Not enough gold for " + elementId + ".");
        } else if (!model.canBuildAt(gridX, gridY, elementId)) {
            showMessage("Cannot place " + elementId + " on this tile.");
        } else {
            clearMessage();
        }
    }

    /**
     * Displays a temporary alert message below the top bar.
     *
     * @param message text to show, or {@code null}/empty to clear it
     */
    public void showMessage(String message) {
        if (message == null || message.isEmpty()) {
            clearMessage();
            return;
        }
        this.statusMessage = message;
        this.messageTimeLeft = messageDuration;
    }

    /**
     * Hides the current alert message immediately.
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
                y += buttonHeight + gap;
            }
            buttonBounds.add(new Rectangle(x, y, buttonWidth, buttonHeight));
            x += buttonWidth + gap;
        }
    }

    private void updateMessageTimer(float deltaSeconds) {
        if (messageTimeLeft > 0f) {
            messageTimeLeft -= deltaSeconds;
            if (messageTimeLeft <= 0f) {
                clearMessage();
            }
        }
    }

    private void renderTopBar(SpriteBatch batch) {
        float barY = viewportHeight - topBarHeight;
        drawRect(batch, 0f, barY, viewportWidth, topBarHeight, barColor);
        drawRect(batch, 0f, barY, viewportWidth, 1f, normalBorderColor);

        font.getData().setScale(1f);
        font.setColor(Color.WHITE);

        String title = (cachedMapName == null || cachedMapName.isEmpty()) ? "Urbanis" : cachedMapName;
        String goldText = cachedGoalBalance > 0
            ? "Gold: " + cachedBalance + " / " + cachedGoalBalance
            : "Gold: " + cachedBalance;
        String leftText = title + "   |   " + goldText;

        layout.setText(font, leftText);
        float textY = barY + (topBarHeight + layout.height) / 2f;
        font.draw(batch, leftText, padding + 4f, textY);

        if (cachedGoalReached) {
            String winText = "Goal reached!";
            font.setColor(victoryTextColor);
            layout.setText(font, winText);
            font.draw(batch, winText, viewportWidth - layout.width - padding - 4f, textY);
            font.setColor(Color.WHITE);
        } else if (viewportWidth >= 560) {
            String hintText = "Left click: build  |  Right click: destroy";
            layout.setText(font, hintText);
            font.setColor(0.75f, 0.80f, 0.88f, 1f);
            font.draw(batch, hintText, viewportWidth - layout.width - padding - 4f, textY);
            font.setColor(Color.WHITE);
        }
    }

    private void renderStatusMessage(SpriteBatch batch) {
        if (statusMessage == null) {
            return;
        }
        font.getData().setScale(0.95f);
        layout.setText(font, statusMessage);
        float boxWidth = Math.min(viewportWidth - 2f * padding, layout.width + 24f);
        float boxHeight = 28f;
        float boxX = (viewportWidth - boxWidth) / 2f;
        float boxY = viewportHeight - topBarHeight - padding - boxHeight;

        drawRect(batch, boxX, boxY, boxWidth, boxHeight, alertBackgroundColor);
        drawBorder(batch, boxX, boxY, boxWidth, boxHeight, 1f, unaffordableTextColor);

        font.setColor(Color.WHITE);
        String fitted = fitText(statusMessage, boxWidth - 16f);
        layout.setText(font, fitted);
        font.draw(batch, fitted, boxX + (boxWidth - layout.width) / 2f,
            boxY + (boxHeight + layout.height) / 2f);
    }

    private void renderBuildMenu(SpriteBatch batch) {
        int count = Math.min(cachedPrototypes.size(), buttonBounds.size());
        for (int i = 0; i < count; i++) {
            PlaceableElement element = cachedPrototypes.get(i);
            Rectangle rect = buttonBounds.get(i);
            boolean affordable = affordableFlags.get(i);
            boolean selected = element.getId().equals(selectedElementId);
            drawButton(batch, element, rect, affordable, selected);
        }
    }

    private void drawButton(SpriteBatch batch, PlaceableElement element,
                            Rectangle rect, boolean affordable, boolean selected) {
        Color bg = affordable ? buttonColor : buttonDisabledColor;
        drawRect(batch, rect.x, rect.y, rect.width, rect.height, bg);

        Color border = selected ? selectedBorderColor : normalBorderColor;
        float borderThickness = selected ? 3f : 1f;
        drawBorder(batch, rect.x, rect.y, rect.width, rect.height, borderThickness, border);

        // Draw texture preview while preserving its aspect ratio.
        TextureRegion region = textures.get(element.getId());
        if (region != null) {
            float maxIconWidth = 44f;
            float maxIconHeight = 30f;
            float texWidth = Math.max(1, region.getRegionWidth());
            float texHeight = Math.max(1, region.getRegionHeight());
            float scale = Math.min(maxIconWidth / texWidth, maxIconHeight / texHeight);
            float drawWidth = texWidth * scale;
            float drawHeight = texHeight * scale;
            float iconX = rect.x + (rect.width - drawWidth) / 2f;
            float iconY = rect.y + 40f + (32f - drawHeight) / 2f;
            batch.setColor(affordable ? Color.WHITE : new Color(0.65f, 0.65f, 0.65f, 0.85f));
            batch.draw(region, iconX, iconY, drawWidth, drawHeight);
            batch.setColor(Color.WHITE);
        }

        // Draw element id.
        font.getData().setScale(0.85f);
        font.setColor(affordable ? Color.WHITE : new Color(0.82f, 0.82f, 0.82f, 1f));
        String label = fitText(element.getId(), rect.width - 10f);
        layout.setText(font, label);
        font.draw(batch, label, rect.x + (rect.width - layout.width) / 2f, rect.y + 35f);

        // Draw price (and passive income when strictly positive).
        font.getData().setScale(0.80f);
        String costText = element.getIncome() > 0
            ? element.getPrice() + "g (+" + element.getIncome() + ")"
            : element.getPrice() + "g";
        costText = fitText(costText, rect.width - 10f);
        if (!affordable) {
            font.setColor(unaffordableTextColor);
        } else if (element.getIncome() > 0) {
            font.setColor(incomeTextColor);
        } else {
            font.setColor(Color.WHITE);
        }
        layout.setText(font, costText);
        font.draw(batch, costText, rect.x + (rect.width - layout.width) / 2f, rect.y + 18f);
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
        int end = text.length();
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
