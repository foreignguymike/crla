package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.Entity;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.utils.MouseCallback;

public class Button extends Entity {

    public static class ColorData {
        public static final ColorData DEFAULT = new ColorData();
        public static final ColorData TRIAL_POSITIVE = new ColorData(Constants.TRIAL_BORDER_COLORS, Constants.TRIAL_FILL_COLORS);
        public static final ColorData TRIAL_NEGATIVE = new ColorData(Constants.TRIAL_DANGER_BORDER_COLORS, Constants.TRIAL_DANGER_FILL_COLORS);
        public static final ColorData LIGHT = new ColorData(Constants.LIGHT_BORDER_COLORS, Constants.LIGHT_FILL_COLORS);
        public static final ColorData LOG_ENTRY = new ColorData(Constants.ENTRY_BORDER_COLORS, Constants.ENTRY_FILL_COLORS);
        public static final ColorData PROGRAM = new ColorData(Constants.PROGRAM_BORDER_COLORS, Constants.PROGRAM_FILL_COLORS);
        public static final ColorData PROGRAM_NULL = new ColorData(Constants.PROGRAM_NULL_BORDER_COLORS, Constants.PROGRAM_NULL_FILL_COLORS);
        public static final ColorData CHAPTER_UNLOCK = new ColorData(Constants.CHAPTER_UNLOCK_BORDER_COLORS, Constants.CHAPTER_UNLOCK_FILL_COLORS);
        public static final ColorData CHAPTER = new ColorData(Constants.CHAPTER_BORDER_COLORS, Constants.CHAPTER_FILL_COLORS);
        public static final ColorData CHAPTER_CARD = new ColorData(Constants.CHAPTER_CARD_BORDER_COLORS, Constants.CHAPTER_CARD_FILL_COLORS);

        public Color[] borderColors;
        public Color[] fillColors;

        public ColorData() {
            this(Constants.DEFAULT_BORDER_COLORS, Constants.DEFAULT_FILL_COLORS);
        }

        public ColorData(Color[] borderColors, Color[] fillColors) {
            this.borderColors = borderColors;
            this.fillColors = fillColors;
        }
    }

    protected final MouseCallback callback;

    protected final NinePatch patch;
    protected ColorData colorData;

    public boolean enabled = true;

    public boolean hovered;
    public boolean previousPressed;
    public boolean pressed;
    public boolean active;

    protected boolean rightPressed;

    public Button(Context context, MouseCallback callback, ColorData colorData, float x, float y, int w, int h) {
        this.callback = callback;
        this.colorData = colorData;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        patch = new NinePatch(
            context,
            12, 2,
            x, y, w, h
        );
        updateColors();
    }

    public void setPatchSizes(int radius, int stroke) {
        patch.setSizes(radius, stroke);
    }

    public void sety(float y) {
        this.y = y;
        patch.y = y;
    }

    public void setActive(boolean active) {
        this.active = active;
        updateColors();
    }

    protected void updateColors() {
        int index;
        if (active) {
            index = 3;
        } else if (hovered) {
            if (pressed) {
                index = 2;
            } else {
                index = 1;
            }
        } else {
            index = 0;
        }
        patch.setStrokeColor(colorData.borderColors[index]);
        patch.setFillColor(colorData.fillColors[index]);
    }

    public void onMouseMoved(float mx, float my) {
        if (!enabled) return;
        hovered = contains(mx, my);
        updateColors();
    }

    public boolean onMousePressed(boolean pressed) {
        if (!enabled) return false;
        boolean handled = false;
        if (hovered) {
            if (!this.previousPressed && pressed) {
                handled = true;
                callback.callback(true);
            }
        }
        previousPressed = pressed;
        this.pressed = pressed && hovered;
        updateColors();
        return handled;
    }

    public boolean onMouseRightPressed(boolean pressed) {
        boolean isPressed = false;
        if (pressed) {
            if (hovered) {
                if (!this.rightPressed) {
                    isPressed = true;
                    callback.callback(false);
                }
                this.rightPressed = true;
            }
        } else {
            this.rightPressed = false;
        }
        return isPressed;
    }

    @Override
    public boolean contains(float px, float py) {
        return patch.contains(px, py);
    }

    public void render(SpriteBatch sb) {
        patch.render(sb);
    }

    public void render(SpriteBatch sb, float x, float y) {
        patch.render(sb, x, y);
    }

}
