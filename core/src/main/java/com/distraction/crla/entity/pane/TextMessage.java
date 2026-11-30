package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.Entity;
import com.distraction.crla.entity.NinePatch;

public class TextMessage extends Entity {

    private static final int WIDTH = 400;
    private static final float TEXT_HORIZONTAL_PADDING = 10f;

    private final String name;
    private final String message;

    private final BitmapFont titleFont;
    private final BitmapFont messageFont;
    private final GlyphLayout layout;
    private final NinePatch patch;

    public TextMessage(Context context, String name, String message, int align, float x, float y, float panew) {
        this.name = name;
        this.message = message;
        titleFont = context.getSmallLabelFont();
        messageFont = context.getLabelFont();
        this.y = y;

        w = WIDTH;
        layout = new GlyphLayout(messageFont, message, Constants.UI55, w - 2 * TEXT_HORIZONTAL_PADDING, Align.left, true);
        h = layout.height + 30;
        if (align == Align.left) this.x = x + w / 2f + 30;
        else this.x = x + panew - w / 2f - 30;

        patch = new NinePatch(context.getImage("buttoncorner"), context.getImage("buttonside"), context.getPixel(), Constants.UI4, Constants.UI2, this.x, y, (int) w, (int) h);
    }

    public void render(SpriteBatch sb) {
        patch.render(sb);
        titleFont.draw(sb, name, x, y + 20);
        messageFont.draw(sb, layout, x - w / 2f + TEXT_HORIZONTAL_PADDING, y);
    }

}
