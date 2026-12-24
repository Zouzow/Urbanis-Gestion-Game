package com.urbanis.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.scenes.scene2d.utils.UIUtils;
import org.lwjgl.glfw.GLFW;
import com.urbanis.UrbanisGame;

/**
 * Launches the game in a desktop window (LWJGL3 backend of LibGDX).
 * <p>
 * The map to play can be given as the first argument, as a path relative to the {@code assets}
 * folder (for example {@code maps/my_map.tmx}), so a new map made in Tiled is played without
 * recompiling.
 */
public class Lwjgl3Launcher {

    /**
     * Prevents instantiation of this launcher class.
     */
    private Lwjgl3Launcher() {
    }

    /**
     * Opens the game window on the map given as first argument, or on the default map.
     *
     * @param args optional path of the {@code .tmx} map to play, relative to the {@code assets} folder
     */
    public static void main(String[] args) {
        // Restarts the JVM when needed: required on macOS, helpful on Windows.
        if (StartupHelper.startNewJvmIfRequired()) {
            return;
        }

        if (UIUtils.isLinux) {
            // On Linux, X11 is preferred when a display is available (through XWayland on Wayland).
            String display = System.getenv("DISPLAY");
            if (display != null && !display.isEmpty()) {
                GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, GLFW.GLFW_PLATFORM_X11);
            }
        }

        String mapPath = args.length > 0 ? args[0] : "maps/first_map.tmx";
        new Lwjgl3Application(new UrbanisGame(mapPath), createConfiguration());
    }

    private static Lwjgl3ApplicationConfiguration createConfiguration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("Urbanis");
        configuration.setWindowedMode(1280, 720);
        // Vsync limits the frame rate to the screen refresh rate. It does not always work on Linux,
        // so the frame rate is also capped explicitly.
        configuration.useVsync(true);
        configuration.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);
        configuration.setWindowIcon("libgdx128.png", "libgdx64.png", "libgdx32.png", "libgdx16.png");
        return configuration;
    }
}
