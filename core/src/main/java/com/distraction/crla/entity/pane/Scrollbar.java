package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.distraction.crla.Constants;

public class Scrollbar {

    private static final float MIN_THUMB_HEIGHT = 24f;
    private static final float SCROLL_SPEED = 60f;

    private final TextureRegion pixel;
    private final float x, y, w, h;

    private float contentHeight;
    private float scroll;

    private boolean hovered;
    private boolean dragging;
    private boolean previousPressed;
    private float dragOffset;

    public Scrollbar(TextureRegion pixel, float x, float y, float w, float h, float contentHeight) {
        this.pixel = pixel;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.contentHeight = contentHeight;
    }

    public float getMaxScroll() {
        return Math.max(0f, contentHeight - h);
    }

    public float getScroll() {
        return scroll;
    }

    public boolean isVisible() {
        return getMaxScroll() > 0f;
    }

    private float getThumbHeight() {
        if (!isVisible()) return h;
        return MathUtils.clamp(
            h * h / contentHeight,
            Math.min(MIN_THUMB_HEIGHT, h),
            h
        );
    }

    private float getThumbY() {
        float th = getThumbHeight();
        if (!isVisible()) return y;
        return y + h - th - scroll / getMaxScroll() * (h - th);
    }

    public void setScroll(float scroll) {
        this.scroll = MathUtils.clamp(scroll, 0f, getMaxScroll());
    }

    public void scroll(float amount) {
        setScroll(scroll + amount * SCROLL_SPEED);
    }

    public boolean input(float mx, float my, boolean pressed) {
        boolean handled = false;
        boolean justPressed = pressed && !previousPressed;
        previousPressed = pressed;

        if (!isVisible()) return false;

        float ty = getThumbY();
        float th = getThumbHeight();

        boolean overTrack = mx >= x && mx <= x + w && my >= y && my <= y + h;

        hovered = overTrack && my >= ty && my <= ty + th;

        if (justPressed && overTrack) {
            handled = true;
            dragging = true;

            // Preserve grab position when clicking thumb.
            // Otherwise center the thumb on the mouse.
            dragOffset = hovered ? my - ty : th / 2f;
        }

        if (!pressed) dragging = false;

        if (dragging) {
            float travel = h - th;
            if (travel > 0f) {
                float newY = my - dragOffset;
                float percent = (y + h - th - newY) / travel;
                setScroll(percent * getMaxScroll());
            }
        }
        return handled;
    }

    public void render(SpriteBatch sb) {
        if (!isVisible()) return;

        sb.setColor(Constants.UI3);
        sb.draw(pixel, x, y, w, h);
        sb.setColor(dragging ? Constants.UI6 : hovered ? Constants.UI55 : Constants.UI5);
        sb.draw(pixel, x, getThumbY(), w, getThumbHeight());
    }
}
