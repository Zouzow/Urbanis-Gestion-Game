package com.urbanis.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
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
    // Reused for every click because Camera.unproject overwrites the vector it receives.
    private final Vector3 touchPoint;
    private final int mapWidth;
    private final int mapHeight;
    private final TextureRegion[][][] cachedLayers;
    // A zoom above 1 shows more of the map, below 1 shows it closer.
    private final float minZoom = 0.5f;
    private final float maxZoom = 2f;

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
        this.touchPoint = new Vector3();
        this.mapWidth = model.getMapWidth();
        this.mapHeight = model.getMapHeight();
        this.cachedLayers = new TextureRegion[totalLayers][mapWidth][mapHeight];

        checkPrototypeTextures();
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
        float halfWidth = projection.getTileWidth() / 2f;
        float halfHeight = projection.getTileHeight() / 2f;
        camera.position.set(
            (mapWidth - mapHeight) * halfWidth / 2f,
            -(mapWidth + mapHeight - 2) * halfHeight / 2f,
            0f);
        camera.update();
    }

    /**
     * Returns the camera used to render the map.
     *
     * @return the map camera
     */
    public OrthographicCamera getCamera() {
        return camera;
    }

    /**
     * Finds the tile displayed at the given LibGDX screen coordinates (origin at top-left).
     * It uses the camera and the projection that draw the map, so the result is always the tile
     * that the player sees at this point.
     *
     * @param screenX pointer X coordinate in window pixels
     * @param screenY pointer Y coordinate in window pixels (top-down)
     * @return the column and row of the tile; may be outside the map
     */
    public GridPoint2 screenToGrid(int screenX, int screenY) {
        touchPoint.set(screenX, screenY, 0f);
        camera.unproject(touchPoint);
        return projection.worldToGrid(touchPoint.x, touchPoint.y);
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
     * Moves the camera by the given offset. The offset is scaled by the current zoom, so the map
     * moves at the same speed on screen whatever the zoom. The center of the camera stays within
     * the rectangle around the map, so the player cannot lose sight of it.
     *
     * @param dx the horizontal offset, in screen pixels at zoom 1 (positive to the right)
     * @param dy the vertical offset, in screen pixels at zoom 1 (positive upwards)
     */
    public void moveCamera(float dx, float dy) {
        float halfWidth = projection.getTileWidth() / 2f;
        float halfHeight = projection.getTileHeight() / 2f;
        // Rectangle around the whole diamond: tile (0, 0) is at the top, centered on the origin.
        camera.position.x = MathUtils.clamp(camera.position.x + dx * camera.zoom,
            -mapHeight * halfWidth, mapWidth * halfWidth);
        camera.position.y = MathUtils.clamp(camera.position.y + dy * camera.zoom,
            -(mapWidth + mapHeight - 1) * halfHeight, halfHeight);
        camera.update();
    }

    /**
     * Changes the camera zoom by the given amount, kept between {@code minZoom} and {@code maxZoom}.
     * A larger zoom shows more of the map.
     *
     * @param amount the value added to the current zoom (positive to zoom out)
     */
    public void zoomCamera(float amount) {
        camera.zoom = MathUtils.clamp(camera.zoom + amount, minZoom, maxZoom);
        camera.update();
    }
}
