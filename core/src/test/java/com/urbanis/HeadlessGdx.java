package com.urbanis;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessFiles;
import com.badlogic.gdx.backends.headless.HeadlessNativesLoader;
import com.badlogic.gdx.backends.headless.mock.graphics.MockGraphics;
import com.badlogic.gdx.graphics.GL20;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Prepares LibGDX for tests that need files, textures or a screen size, without opening a window.
 * The graphics card is replaced by a fake one that accepts every call and draws nothing.
 */
public final class HeadlessGdx {
    private final int screenWidth;
    private final int screenHeight;

    /**
     * Describes a fake screen. Nothing is installed until {@link #install()} is called.
     *
     * @param screenWidth  the width of the fake screen in pixels
     * @param screenHeight the height of the fake screen in pixels
     */
    public HeadlessGdx(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
    }

    /**
     * Gives LibGDX the fake screen, the fake graphics card and access to the files.
     */
    public void install() {
        HeadlessNativesLoader.load();
        Gdx.files = new HeadlessFiles();
        Gdx.graphics = new FixedSizeGraphics();
        Gdx.gl20 = (GL20) Proxy.newProxyInstance(
            GL20.class.getClassLoader(), new Class<?>[] {GL20.class}, this::answerGlCall);
        Gdx.gl = Gdx.gl20;
    }

    private Object answerGlCall(Object proxy, Method method, Object[] arguments) {
        Class<?> type = method.getReturnType();
        if (type == int.class) {
            return 0;
        }
        if (type == boolean.class) {
            return false;
        }
        return null;
    }

    /** A screen of fixed size, since the size of the LibGDX mock is always 0. */
    private final class FixedSizeGraphics extends MockGraphics {
        @Override
        public int getWidth() {
            return screenWidth;
        }

        @Override
        public int getHeight() {
            return screenHeight;
        }
    }
}
