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
 * Renders the three isometric map layers (ground, infrastructure, construction).
 * <p>
 * Implements the pull-based {@link Observer} pattern: {@link #update()} reads
 * {@link GameModel} in read-only mode to fill a cached texture grid
 * ({@code [layer][x][y]}), and {@link #render(SpriteBatch)} only draws that cache.
 * Registration via {@code model.addObserver(mapView)} is done by {@code UrbanisGame}.
 */
public final class IsometricMapView implements Observer {
    private final GameModel model;
    private final Map<String, TextureRegion> textures;
    private final IsometricProjection projection;
    private final OrthographicCamera camera;
    private final TextureRegion[][][] cachedLayers;

    /**
     * Creates the map view and populates the initial texture cache from the model.
     *
     * @param model      the game model to read tile data from (never modified here)
     * @param textures   texture lookup keyed by ground id and element id
     * @param projection shared isometric grid-to-world converter
     * @throws NullPointerException  if any argument is {@code null}
     * @throws IllegalStateException if a ground or element id has no matching texture
     */
    public IsometricMapView(GameModel model,
                            Map<String, TextureRegion> textures,
                            IsometricProjection projection) {
        this.model = Objects.requireNonNull(model, "model must not be null");
        this.textures = Objects.requireNonNull(textures, "textures must not be null");
        this.projection = Objects.requireNonNull(projection, "projection must not be null");
        this.camera = new OrthographicCamera(
            Math.max(1, Gdx.graphics.getWidth()),
            Math.max(1, Gdx.graphics.getHeight()));
        this.cachedLayers = new TextureRegion[3][model.getMapWidth()][model.getMapHeight()];

        refreshCache();
        centerCamera();
    }

    /**
     * Rebuilds the cached texture grid from {@link GameModel} whenever the model
     * notifies a state change.
     *
     * @throws IllegalStateException if a ground or element id has no matching texture
     */
    @Override
    public void update() {
        refreshCache();
    }

    /**
     * Draws layer 0 (ground), layer 1 (infrastructure), and layer 2 (construction)
     * from the cached texture grid, back-to-front within each layer.
     *
     * @param batch the shared {@link SpriteBatch} owned by {@code UrbanisGame}
     * @throws NullPointerException if {@code batch} is {@code null}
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
     * Centers the camera on the middle of the logical isometric diamond grid.
     */
    public void centerCamera() {
        int width = cachedLayers[0].length;
        if (width == 0) {
            return;
        }
        int height = cachedLayers[0][0].length;
        if (height == 0) {
            return;
        }
        float halfWidth = projection.getTileWidth() / 2f;
        float halfHeight = projection.getTileHeight() / 2f;
        camera.position.set(
            (width - height) * halfWidth / 2f,
            -(width + height - 2) * halfHeight / 2f,
            0f);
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

    private void refreshCache() {
        int width = cachedLayers[0].length;
        if (width == 0) {
            return;
        }
        int height = cachedLayers[0][0].length;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                cachedLayers[0][x][y] = getRequiredRegion(model.getGround(x, y));

                PlaceableElement layer1 = model.getElement(x, y, 1);
                cachedLayers[1][x][y] = (layer1 == null) ? null : getRequiredRegion(layer1.getId());

                PlaceableElement layer2 = model.getElement(x, y, 2);
                cachedLayers[2][x][y] = (layer2 == null) ? null : getRequiredRegion(layer2.getId());
            }
        }
    }

    private void renderLayer(SpriteBatch batch, int layer) {
        int width = cachedLayers[layer].length;
        if (width == 0) {
            return;
        }
        int height = cachedLayers[layer][0].length;
        if (height == 0) {
            return;
        }
        // Draw back-to-front by diagonal (x + y ascending = worldY descending).
        for (int sum = 0; sum <= width + height - 2; sum++) {
            int startX = Math.max(0, sum - height + 1);
            int endX = Math.min(width - 1, sum);
            for (int x = startX; x <= endX; x++) {
                int y = sum - x;
                TextureRegion region = cachedLayers[layer][x][y];
                if (region != null) {
                    Vector2 worldPos = projection.gridToWorld(x, y);
                    // Ground cubes are taller than the logical diamond (e.g. 64x48 vs 64x32):
                    // shift layer 0 down so its top face aligns with worldToGrid().
                    float drawY = (layer == 0)
                        ? worldPos.y - Math.max(0, region.getRegionHeight() - projection.getTileHeight())
                        : worldPos.y;
                    batch.draw(region, worldPos.x, drawY);
                }
            }
        }
    }

    private TextureRegion getRequiredRegion(String textureId) {
        TextureRegion region = textures.get(textureId);
        if (region == null) {
            throw new IllegalStateException("Missing texture for id: " + textureId);
        }
        return region;
    }
}
