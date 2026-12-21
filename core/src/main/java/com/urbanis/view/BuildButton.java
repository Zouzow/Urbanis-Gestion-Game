package com.urbanis.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.urbanis.model.entity.PlaceableElement;

import java.util.Objects;

/**
 * Represents a single build-menu button in {@link HudView}.
 * <p>
 * Groups the prototype, its icon, its screen bounds, and its affordability flag
 * into one object so hit-testing and rendering stay encapsulated. The shapes and
 * texts are drawn with the {@link HudPainter} shared with {@link HudView}.
 */
final class BuildButton {
    private final PlaceableElement element;
    private final TextureRegion icon;
    private final HudPainter painter;
    private final Color panelColor;
    private final Color disabledBgColor;
    private final Rectangle bounds;

    private final float borderThickness = 1f;
    private final float selectedBorderThickness = 3f;
    private final float innerPadding = 6f;
    private final float iconMaxWidth = 44f;
    private final float iconMaxHeight = 30f;
    private final float costBaselineOffset = 19f;
    private final float textLineHeight = 18f;

    private boolean affordable;

    /**
     * Creates a build button for the given prototype and texture.
     *
     * @param element         buildable prototype represented by this button
     * @param icon            icon texture for this prototype
     * @param painter         shapes and texts painter shared with {@link HudView}
     * @param panelColor      background color when affordable
     * @param disabledBgColor background color when unaffordable
     * @throws NullPointerException if any argument is {@code null}
     */
    BuildButton(PlaceableElement element,
                TextureRegion icon,
                HudPainter painter,
                Color panelColor,
                Color disabledBgColor) {
        this.element = Objects.requireNonNull(element, "element must not be null");
        this.icon = Objects.requireNonNull(icon, "icon must not be null");
        this.painter = Objects.requireNonNull(painter, "painter must not be null");
        this.panelColor = Objects.requireNonNull(panelColor, "panelColor must not be null");
        this.disabledBgColor = Objects.requireNonNull(disabledBgColor, "disabledBgColor must not be null");
        this.bounds = new Rectangle();
    }

    String getElementId() {
        return element.getId();
    }

    void setBounds(float x, float y, float width, float height) {
        bounds.set(x, y, width, height);
    }

    void setAffordable(boolean affordable) {
        this.affordable = affordable;
    }

    boolean contains(float x, float y) {
        return bounds.contains(x, y);
    }

    void draw(SpriteBatch batch, boolean selected) {
        painter.drawRect(batch, bounds.x, bounds.y, bounds.width, bounds.height,
            affordable ? panelColor : disabledBgColor);
        painter.drawBorder(batch, bounds.x, bounds.y, bounds.width, bounds.height,
            selected ? selectedBorderThickness : borderThickness,
            selected ? Color.GOLD : Color.GRAY);

        int regionW = Math.max(1, icon.getRegionWidth());
        int regionH = Math.max(1, icon.getRegionHeight());
        float scale = Math.min(iconMaxWidth / regionW, iconMaxHeight / regionH);
        float drawW = regionW * scale;
        float drawH = regionH * scale;
        float iconAreaY = bounds.y + bounds.height - innerPadding - iconMaxHeight;
        batch.setColor(affordable ? Color.WHITE : Color.GRAY);
        batch.draw(icon,
            bounds.x + (bounds.width - drawW) / 2f,
            iconAreaY + (iconMaxHeight - drawH) / 2f,
            drawW,
            drawH);
        batch.setColor(Color.WHITE);

        float maxTextWidth = bounds.width - 2f * innerPadding;
        float costTextY = bounds.y + costBaselineOffset;
        float nameTextY = costTextY + textLineHeight;

        Color nameColor = affordable ? Color.WHITE : Color.LIGHT_GRAY;
        painter.drawCenteredText(batch, painter.fitText(element.getId(), maxTextWidth),
            bounds.x, bounds.width, nameTextY, nameColor);

        String cost = element.getIncome() > 0
            ? element.getPrice() + "g (+" + element.getIncome() + ")"
            : element.getPrice() + "g";
        Color costColor = !affordable ? Color.RED : (element.getIncome() > 0 ? Color.GREEN : Color.WHITE);
        painter.drawCenteredText(batch, painter.fitText(cost, maxTextWidth),
            bounds.x, bounds.width, costTextY, costColor);
    }
}
