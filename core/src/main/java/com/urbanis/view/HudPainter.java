package com.urbanis.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

/**
 * Draws the basic shapes and texts of the HUD: filled rectangles, borders and texts.
 * <p>
 * Shared by {@link HudView} and every {@link BuildButton}, so this drawing code is written once.
 * It owns the font and the 1x1 white texture used to draw rectangles, and releases them in
 * {@link #dispose()}.
 */
final class HudPainter implements Disposable {
    private final BitmapFont font;
    private final GlyphLayout layout;
    private final Texture whitePixel;

    /**
     * Creates the font and the white texture. Must be called once the LibGDX window exists.
     */
    HudPainter() {
        this.font = new BitmapFont();
        this.layout = new GlyphLayout();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        this.whitePixel = new Texture(pixmap);
        pixmap.dispose();
    }

    void drawRect(SpriteBatch batch, float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(whitePixel, x, y, width, height);
    }

    void drawBorder(SpriteBatch batch, float x, float y, float width, float height,
                    float thickness, Color color) {
        drawRect(batch, x, y + height - thickness, width, thickness, color);
        drawRect(batch, x, y, width, thickness, color);
        drawRect(batch, x, y, thickness, height, color);
        drawRect(batch, x + width - thickness, y, thickness, height, color);
    }

    /**
     * Draws a text whose baseline is at {@code y}.
     */
    void drawText(SpriteBatch batch, String text, float x, float y, Color color) {
        font.setColor(color);
        font.draw(batch, text, x, y);
    }

    /**
     * Draws a text centered horizontally in the area that starts at {@code left}.
     */
    void drawCenteredText(SpriteBatch batch, String text, float left, float width, float y, Color color) {
        drawText(batch, text, left + (width - getTextWidth(text)) / 2f, y, color);
    }

    float getTextWidth(String text) {
        layout.setText(font, text);
        return layout.width;
    }

    float getTextHeight(String text) {
        layout.setText(font, text);
        return layout.height;
    }

    /**
     * Shortens a text with {@code "..."} so that it fits in the given width.
     *
     * @return the text itself if it already fits, otherwise its longest beginning followed by {@code "..."}
     */
    String fitText(String text, float maxWidth) {
        if (getTextWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        for (int end = text.length() - 1; end > 0; end--) {
            String candidate = text.substring(0, end) + ellipsis;
            if (getTextWidth(candidate) <= maxWidth) {
                return candidate;
            }
        }
        return ellipsis;
    }

    @Override
    public void dispose() {
        font.dispose();
        whitePixel.dispose();
    }
}
