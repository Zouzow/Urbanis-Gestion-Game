package com.urbanis.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.urbanis.model.GameModel;
import com.urbanis.model.entity.PlaceableElement;
import com.urbanis.model.observer.Observer;

import java.util.Map;
import java.util.Objects;

/**
 * Renders the three isometric map layers (ground, infrastructure, construction)
 * by reading {@link GameModel} in read-only mode.
 * <p>
 * Implements {@link Observer} as part of the MVC + Observer architecture and
 * relies on a shared {@link IsometricProjection} so rendering and mouse picking
 * in the controller stay aligned.
 */
public class IsometricMapView implements Observer {
    private final GameModel model;
    private final Map<String, TextureRegion> textures;
    private final IsometricProjection projection;
    private final OrthographicCamera camera;

    /**
     * Creates the isometric map view and registers it as an observer of the model.
     *
     * @param model      the game model to read tile data from (never modified here)
     * @param textures   texture lookup keyed by ground id and element id
     * @param projection shared isometric grid-to-world converter
     * @throws NullPointerException if any argument is {@code null}
     */
    public IsometricMapView(GameModel model,
                            Map<String, TextureRegion> textures,
                            IsometricProjection projection) {
        this.model = Objects.requireNonNull(model, "model must not be null");
        this.textures = Objects.requireNonNull(textures, "textures must not be null");
        this.projection = Objects.requireNonNull(projection, "projection must not be null");
        this.camera = new OrthographicCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        this.model.addObserver(this);
        centerCamera();
    }

    /**
     * Called by {@link GameModel} whenever the game state changes.
     * <p>
     * Because LibGDX clears and redraws the screen on every frame, {@link #render(SpriteBatch)}
     * always reads the latest state directly from the model.
     */
    @Override
    public void update() {
        // Nothing to cache: render() reads the up-to-date map from GameModel every frame.
    }

    /**
     * Draws layer 0 (ground), layer 1 (infrastructure), and layer 2 (construction),
     * sorting tiles back-to-front within each pass.
     *
     * @param batch the shared {@link SpriteBatch} owned by {@code UrbanisGame}
     * @throws NullPointerException  if {@code batch} is {@code null}
     * @throws IllegalStateException if a ground or element id has no matching texture
     */
    public void render(SpriteBatch batch) {
        Objects.requireNonNull(batch, "batch must not be null");
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        try {
            renderLayer(batch, 0);
            renderLayer(batch, 1);
            renderLayer(batch, 2);
        } finally {
            batch.end();
        }
    }

    /**
     * Updates the camera viewport when the application window is resized.
     *
     * @param viewportWidth  new window width in pixels
     * @param viewportHeight new window height in pixels
     */
    public void resize(int viewportWidth, int viewportHeight) {
        if (viewportWidth <= 0 || viewportHeight <= 0) {
            return;
        }
        camera.viewportWidth = viewportWidth;
        camera.viewportHeight = viewportHeight;
        camera.update();
    }

    /**
     * Centers the camera on the middle of the isometric diamond grid.
     */
    public void centerCamera() {
        int width = model.getMapWidth();
        int height = model.getMapHeight();
        if (width == 0 || height == 0) {
            return;
        }
        float halfWidth = projection.getTileWidth() / 2f;
        float halfHeight = projection.getTileHeight() / 2f;
        float centerX = (width - height) * halfWidth / 2f;
        float centerY = -(width + height - 2) * halfHeight / 2f;
        camera.position.set(centerX, centerY, 0f);
        camera.update();
    }

    /**
     * Returns the camera used to render the map, so the controller can call
     * {@code camera.unproject(...)} with the exact same projection.
     *
     * @return the map camera
     */
    public OrthographicCamera getCamera() {
        return camera;
    }

    /**
     * Returns the shared projection helper used for rendering.
     *
     * @return the isometric projection
     */
    public IsometricProjection getProjection() {
        return projection;
    }

    private void renderLayer(SpriteBatch batch, int layer) {
        int width = model.getMapWidth();
        int height = model.getMapHeight();
        // Draw back-to-front by diagonal (x + y ascending = worldY descending).
        for (int sum = 0; sum <= width + height - 2; sum++) {
            int startX = Math.max(0, sum - height + 1);
            int endX = Math.min(width - 1, sum);
            for (int x = startX; x <= endX; x++) {
                int y = sum - x;
                if (layer == 0) {
                    drawTexture(batch, model.getGround(x, y), x, y);
                } else {
                    PlaceableElement element = model.getElement(x, y, layer);
                    if (element != null) {
                        drawTexture(batch, element.getId(), x, y);
                    }
                }
            }
        }
    }

    private void drawTexture(SpriteBatch batch, String textureId, int gridX, int gridY) {
        TextureRegion region = textures.get(textureId);
        if (region == null) {
            throw new IllegalStateException("Missing texture for id: " + textureId);
        }
        Vector2 worldPos = projection.gridToWorld(gridX, gridY);
        batch.draw(region, worldPos.x, worldPos.y);
    }
}
