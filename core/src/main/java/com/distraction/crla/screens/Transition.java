package com.distraction.crla.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.utils.SimpleCallback;

public class Transition {

    public enum Type {
        CHECKERED_IN,
        CHECKERED_OUT,
        FLASH_IN,
        FLASH_OUT,
        PAN
    }

    private final Type type;
    private final float duration;
    private SimpleCallback callback;

    private final OrthographicCamera cam;
    private final Vector2 camStart;
    private final Vector2 camEnd;
    private Interpolation panInterpolation = Interpolation.linear;

    private final TextureRegion pixel;

    private boolean start;
    private float time;
    private boolean done;

    public Color color = Color.BLACK;

    public Transition(Context context, Type type, float duration) {
        this(context, type, null, null, null, duration, () -> {});
    }

    public Transition(Context context, Type type, float duration, SimpleCallback callback) {
        this(context, type, null, null, null, duration, callback);
    }

    public Transition(Context context, Type type, OrthographicCamera cam, Vector2 camStart, Vector2 camEnd, float duration, SimpleCallback callback) {
        this.type = type;
        this.cam = cam;
        this.camStart = camStart;
        this.camEnd = camEnd;
        this.duration = duration;
        this.callback = callback;

        pixel = context.getPixel();
    }

    public void setPanInterpolation(Interpolation panInterpolation) {
        this.panInterpolation = panInterpolation;
    }

    public void setCallback(SimpleCallback callback) {
        this.callback = callback;
    }

    public void start() {
        reset();
        start = true;
    }

    public boolean started() {
        return start;
    }

    public boolean isFinished() {
        return done;
    }

    public void reset() {
        start = false;
        time = 0;
        done = false;
    }

    public void update(float dt) {
        if (!start) return;
        if (done) return;
        time += dt;
        if (type == Type.PAN) {
            cam.position.x = camStart.x + (camEnd.x - camStart.x) * panInterpolation.apply(time / duration);
            cam.position.y = camStart.y + (camEnd.y - camStart.y) * panInterpolation.apply(time / duration);
//            cam.position.x = MathUtils.map(0, duration, camStart.x, camEnd.x, time);
//            cam.position.y = MathUtils.map(0, duration, camStart.y, camEnd.y, time);
            cam.update();
        }
        if (time > duration) {
            if (!done) {
                done = true;
                callback.callback();
                if (type == Type.PAN) {
                    cam.position.x = camEnd.x;
                    cam.position.y = camEnd.y;
                    cam.update();
                }
            }
        }
    }

    public void render(SpriteBatch sb) {
        if (!start) return;
        sb.setColor(color);
        float squareSize = Constants.WIDTH / 16f;
        int numRows = MathUtils.ceil(Constants.HEIGHT / squareSize);
        int numCols = MathUtils.ceil(Constants.WIDTH / squareSize);
        if (type == Type.CHECKERED_IN) {
            for (int row = 0; row < numRows; row++) {
                for (int col = 0; col < numCols; col++) {
                    float size;
                    float ttime = time - ((numRows - row + col) / 40f) * (duration);
                    size = squareSize - squareSize * (ttime / (duration / 3));
                    size = MathUtils.clamp(size, 0, squareSize);
                    sb.draw(pixel, squareSize * 0.5f + squareSize * col - size / 2, squareSize * 0.5f + squareSize * row - size / 2, size, size);
                }
            }
        } else if (type == Type.CHECKERED_OUT) {
            for (int row = 0; row < numRows; row++) {
                for (int col = 0; col < numCols; col++) {
                    float size;
                    float ttime = time - ((numRows - row + col) / 40f) * (duration);
                    size = squareSize * (ttime / (duration / 3));
                    size = MathUtils.clamp(size, 0, squareSize);
                    sb.draw(pixel, squareSize * 0.5f + squareSize * col - size / 2, squareSize * 0.5f + squareSize * row - size / 2, size, size);
                }
            }
        } else if (type == Type.FLASH_IN) {
            sb.setColor(color.r, color.g, color.b, 1f - (time / duration));
            sb.draw(pixel, 0, 0, Constants.WIDTH, Constants.HEIGHT);
        } else if (type == Type.FLASH_OUT) {
            sb.setColor(color.r, color.g, color.b, time / duration);
            sb.draw(pixel, 0, 0, Constants.WIDTH, Constants.HEIGHT);
        }
    }

}
