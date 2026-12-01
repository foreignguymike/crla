package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.Entity;
import com.distraction.crla.entity.NinePatch;

/**
 * For ease, Panes will be bottom left oriented.
 */
public class Pane extends Entity {

    protected final TextureRegion pixel;
    protected final NinePatch patch;
    protected final Vector2 m = new Vector2();

    public Pane(Context context, float x, float y, int w, int h) {
        pixel = context.getPixel();

        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        patch = getPatch(context, w, h);
//        patch = new NinePatch(context, 16, 3, Constants.DIALOG_BORDER, Constants.DIALOG_FILL, x + w / 2f, y + h / 2f, w, h);
    }

    protected NinePatch getPatch(Context context, int w, int h) {
        return new NinePatch(context, 16, 3, Constants.DIALOG_BORDER, Constants.DIALOG_FILL, x + w / 2f, y + h / 2f, w, h);
    }

    public void onMouseMoved(float mx, float my) {
    }

    public boolean onMousePressed(boolean pressed) {
        return false;
    }

    public boolean onMouseRightPressed(boolean pressed) {
        return false;
    }

    public void onScrolled(float amount) {
    }

    public void update(float dt) {}

    public void render(SpriteBatch sb) {
        patch.render(sb);
    }

}
