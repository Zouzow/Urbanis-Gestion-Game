package com.urbanis.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.urbanis.model.entity.PlaceableElement;

import java.util.Objects;

/**
 * Represents a single build-menu button in {@link HudView}.
 * <p>
 * Groups the prototype, its icon, its screen bounds, and its affordability flag
 * into one object so hit-testing and rendering stay encapsulated. Shared LibGDX
 * resources ({@code whitePixel}, {@code font}, {@code layout}) remain owned and
 * disposed by {@link HudView}.
 */
final class BuildButton {
    private final PlaceableElement element;
    private final TextureRegion icon;
    private final Texture whitePixel;
    private final BitmapFont font;
    private final GlyphLayout layout;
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
     * @param whitePixel      shared 1x1 white texture owned by {@link HudView}
     * @param font            shared bitmap font owned by {@link HudView}
     * @param layout          shared text layout helper owned by {@link HudView}
     * @param panelColor      background color when affordable
     * @param disabledBgColor background color when unaffordable
     * @throws NullPointerException  if any reference argument except {@code icon} is {@code null}
     * @throws IllegalStateException if {@code icon} is {@code null}
     */
    BuildButton(PlaceableElement element,
                TextureRegion icon,
                Texture whitePixel,
                BitmapFont font,
                GlyphLayout layout,
                Color panelColor,
                Color disabledBgColor) {
        this.element = Objects.requireNonNull(element, "element must not be null");
        if (icon == null) {
            throw new IllegalStateException("Missing texture for id: " + element.getId());
        }
        this.icon = icon;
        this.whitePixel = Objects.requireNonNull(whitePixel, "whitePixel must not be null");
        this.font = Objects.requireNonNull(font, "font must not be null");
        this.layout = Objects.requireNonNull(layout, "layout must not be null");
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
        Objects.requireNonNull(batch, "batch must not be null");
        drawRect(batch, bounds.x, bounds.y, bounds.width, bounds.height,
            affordable ? panelColor : disabledBgColor);
        drawBorder(batch, bounds.x, bounds.y, bounds.width, bounds.height,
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

        font.setColor(affordable ? Color.WHITE : Color.LIGHT_GRAY);
        drawCenteredText(batch, fitText(element.getId(), maxTextWidth), nameTextY);

        String cost = element.getIncome() > 0
            ? element.getPrice() + "g (+" + element.getIncome() + ")"
            : element.getPrice() + "g";
        font.setColor(!affordable ? Color.RED : (element.getIncome() > 0 ? Color.GREEN : Color.WHITE));
        drawCenteredText(batch, fitText(cost, maxTextWidth), costTextY);
    }

    private void drawCenteredText(SpriteBatch batch, String text, float textY) {
        layout.setText(font, text);
        font.draw(batch, text, bounds.x + (bounds.width - layout.width) / 2f, textY);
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
