package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.Entity;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.utils.Utils;

public class StatusIndicator extends Entity {

    private final TrialController controller;
    private final NinePatch patch;
    private final TextureRegion dot;
    private final BitmapFont smallLabelFont;

    public StatusIndicator(Context context, TrialController controller, float x, float y, int w, int h) {
        this.controller = controller;
        patch = new NinePatch(context.getImage("buttoncorner"), context.getImage("buttonside"), context.getPixel(), Constants.UI4, Constants.UI2, x, y, w, h);
        dot = context.getImage("idle");
        smallLabelFont = context.getLabelFont();
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    private String getText() {
        if (controller.isExecuting()) return "TRIAL IN PROGRESS";
        else if (controller.isExtracting()) return "EXTRACTING";
        else if (controller.isFailure()) return "FAILED";
        return "AWAITING INSTRUCTIONS";
    }

    private Color getColor() {
        if (controller.isExecuting()) return Constants.POSITIVE;
        else if (controller.isExtracting()) return Constants.ACCEPT;
        else if (controller.isFailure()) return Constants.DANGER;
        return Constants.UI5;
    }

    public void render(SpriteBatch sb) {
        Color c = getColor();
        patch.setBorderColor(c);
        patch.render(sb);
        sb.setColor(c);
        Utils.drawCentered(sb, dot, x - w / 2f + 20, y, 10, 10);
        smallLabelFont.setColor(c);
        smallLabelFont.draw(sb, getText(), x - w / 2f + 50, y + 6);
    }

}
