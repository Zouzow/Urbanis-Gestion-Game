package com.urbanis.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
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
 * {@link GameModel} in read-only mode to refresh the cached texture grid
 * ({@code [layer][x][y]}), and {@link #render(SpriteBatch)} only draws that cache.
 * Registration via {@code model.addObserver(mapView)} is performed by {@code UrbanisGame}.
 */
public final class IsometricMapView implements Observer {
    private final int totalLayers = 3;
    private final GameModel model;
    private final Map<String, TextureRegion> textures;
    private final IsometricProjection projection;
    private final OrthographicCamera camera;
    private final Vector2 tilePos;
    private final int mapWidth;
    private final int mapHeight;
    private final TextureRegion[][][] cachedLayers;
    private final float minZoom;
    private final float maxZoom;

    /**
     * Creates the map view and populates the initial texture cache from the model.
     *
     * @param model      the game model to read tile data from (never modified here)
     * @param textures   texture lookup keyed by ground id and element id
     * @param projection shared isometric grid-to-world converter
     * @throws NullPointerException  if any argument is {@code null}
     * @throws IllegalStateException if a ground, placed element, or prototype id has no matching texture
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
        this.tilePos = new Vector2();
        this.mapWidth = model.getMapWidth();
        this.mapHeight = model.getMapHeight();
        this.cachedLayers = new TextureRegion[totalLayers][mapWidth][mapHeight];

        checkPrototypeTextures();
        refreshCache();
        centerCamera();

        this.minZoom=0.5f;
        this.maxZoom=2f;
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
        if (mapWidth == 0 || mapHeight == 0) {
            return;
        }
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.setColor(Color.WHITE);
        batch.begin();
        try {
            for (int layer = 0; layer < totalLayers; layer++) {
                renderLayer(batch, layer);
            }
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
    private void centerCamera() {
        if (mapWidth == 0 || mapHeight == 0) {
            return;
        }
        float halfWidth = projection.getTileWidth() / 2f;
        float halfHeight = projection.getTileHeight() / 2f;
        camera.position.set(
            (mapWidth - mapHeight) * halfWidth / 2f,
            -(mapWidth + mapHeight - 2) * halfHeight / 2f,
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
        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeight; y++) {
                cachedLayers[0][x][y] = getRequiredRegion(model.getGround(x, y));
                for (int layer = 1; layer < totalLayers; layer++) {
                    PlaceableElement element = model.getElement(x, y, layer);
                    cachedLayers[layer][x][y] = (element == null) ? null : getRequiredRegion(element.getId());
                }
            }
        }
    }

    private void renderLayer(SpriteBatch batch, int layer) {
        // Draw back-to-front by diagonal (x + y ascending = worldY descending).
        for (int sum = 0; sum <= mapWidth + mapHeight - 2; sum++) {
            int startX = Math.max(0, sum - mapHeight + 1);
            int endX = Math.min(mapWidth - 1, sum);
            for (int x = startX; x <= endX; x++) {
                int y = sum - x;
                TextureRegion region = cachedLayers[layer][x][y];
                if (region != null) {
                    projection.gridToWorld(x, y, tilePos);
                    // Ground cubes are taller than the logical diamond (e.g. 64x48 vs 64x32):
                    // shift layer 0 down so its top face aligns with worldToGrid().
                    float drawY = (layer == 0)
                        ? tilePos.y - Math.max(0, region.getRegionHeight() - projection.getTileHeight())
                        : tilePos.y;
                    batch.draw(region, tilePos.x, drawY);
                }
            }
        }
    }

    private void checkPrototypeTextures() {
        for (PlaceableElement prototype : model.getPrototypes()) {
            getRequiredRegion(prototype.getId());
        }
    }

    private TextureRegion getRequiredRegion(String textureId) {
        TextureRegion region = textures.get(textureId);
        if (region == null) {
            throw new IllegalStateException("Missing texture for id: " + textureId);
        }
        return region;
    }

    /**
     * This method moves `camera.position` by `(dx, dy)` using:
     * {@code camera.translate(....)}
     * 
     * The tuple (dx,dy) is multiplied by `camera.zoom` to have the same speed
     * on the screen, independently from the current zoom.
     *
     * @return void
     */
    public void moveCamera(float dx, float dy) {
        camera.translate(dx * camera.zoom, dy * camera.zoom);
        camera.update();
    }

    /**
     * This method adds `amount` to `camera.zoom`.
     * 
     * The parameter @param amount is clamped between `minZoom` and `maxZoom`
     * using {@code MathUtils.clamp(....)}.
     *
     * @return void
     */
    public void zoomCamera(float amount) {
        camera.zoom = MathUtils.clamp(camera.zoom + amount, minZoom, maxZoom);
        camera.update();
    }
}
