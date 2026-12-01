package com.distraction.crla.entity;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.utils.Utils;

public class NinePatch extends Entity {

    private final TextureRegion corner;
    private final TextureRegion cornerFill;
    private final TextureRegion side;
    private final TextureRegion sideFill;
    private TextureRegion fill;
    private Color strokeColor;
    private Color fillColor;
    private boolean customFill = false;

    public boolean renderBorder = true;

    public float scale = 1f;

    public NinePatch(Context context, int radius, int stroke, float x, float y, int w, int h) {
        this(context, radius, stroke, Constants.UI1, Constants.UI2, x, y, w, h);
    }

    public NinePatch(Context context, int radius, int stroke, Color strokeColor, Color fillColor, float x, float y, int w, int h) {
        corner = context.getCorner(radius, stroke);
        cornerFill = context.getCornerFill(radius);
        side = context.getSide(stroke);
        sideFill = context.getSideFill(radius);
        fill = context.getPixel();
        this.strokeColor = strokeColor;
        this.fillColor = fillColor;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public void setFill(TextureRegion fill) {
        this.fill = fill;
        customFill = true;
    }

    public void setStrokeColor(Color c) {
        this.strokeColor = c;
    }

    public void setFillColor(Color c) {
        this.fillColor = c;
    }

    @Override
    public boolean contains(float px, float py) {
        float w2 = side.getRegionHeight() + w / 2f;
        float h2 = side.getRegionHeight() + h / 2f;
        return px >= x - w2 &&
            px <= x + w2 &&
            py >= y - h2 &&
            py <= y + h2;
    }

    public void render(SpriteBatch sb) {
        render(sb, x, y);
    }

    public void renderold(SpriteBatch sb, float x, float y) {
        float w = this.w * scale;
        float h = this.h * scale;
        float right = w / 2f + corner.getRegionWidth() / 2f;
        float up = h / 2f + corner.getRegionHeight() / 2f;

        sb.setColor(fillColor);
        Utils.drawCentered(sb, fill, x, y, w + corner.getRegionWidth() + 1, h + corner.getRegionHeight() + 1);
        Utils.drawCenteredRotated(sb, cornerFill, x - right, y + up, 0); // tl
        Utils.drawCenteredRotated(sb, cornerFill, x - right, y - up, 90); // bl
        Utils.drawCenteredRotated(sb, cornerFill, x + right, y - up, 180); // br
        Utils.drawCenteredRotated(sb, cornerFill, x + right, y + up, -90); // tr

        if (renderBorder) {
            sb.setColor(strokeColor);
            Utils.drawCenteredRotated(sb, corner, x - right, y + up, 0); // tl
            Utils.drawCenteredRotated(sb, corner, x - right, y - up, 90); // bl
            Utils.drawCenteredRotated(sb, corner, x + right, y - up, 180); // br
            Utils.drawCenteredRotated(sb, corner, x + right, y + up, -90); // tr

            Utils.drawCenteredRotated(sb, side, x, y + up + corner.getRegionHeight() / 2f, w, side.getRegionHeight(), 0); // up
            Utils.drawCenteredRotated(sb, side, x, y - up - corner.getRegionHeight() / 2f, w, side.getRegionHeight(), 180); // down
            Utils.drawCenteredRotated(sb, side, x - right - corner.getRegionWidth() / 2f, y, h, side.getRegionHeight(), 90);   // left
            Utils.drawCenteredRotated(sb, side, x + right + corner.getRegionWidth() / 2f, y, h, side.getRegionHeight(), -90);  // right
        }
    }

    public void render(SpriteBatch sb, float x, float y) {
        float w = this.w * scale;
        float h = this.h * scale;
        float cw = corner.getRegionWidth();
        float ch = corner.getRegionHeight();
        float cw2 = corner.getRegionWidth() / 2f;
        float ch2 = corner.getRegionHeight() / 2f;
        float right = w / 2f + cw2;
        float up = h / 2f + ch2;
        float sh = side.getRegionHeight();
        float sh2 = side.getRegionHeight() / 2f;

        sb.setColor(fillColor);
        Utils.drawCentered(sb, fill, x, y, w, h);
        if (!customFill) {
            Utils.drawCenteredRotated(sb, cornerFill, x - right + cw2, y + up - ch2, 0); // tl
            Utils.drawCenteredRotated(sb, cornerFill, x - right + cw2, y - up + ch2, 90); // bl
            Utils.drawCenteredRotated(sb, cornerFill, x + right - cw2, y - up + ch2, 180); // br
            Utils.drawCenteredRotated(sb, cornerFill, x + right - cw2, y + up - ch2, -90); // tr

            Utils.drawCenteredRotated(sb, sideFill, x, y + up - ch2, w - cw + 0.5f, ch, 0); // up
            Utils.drawCenteredRotated(sb, sideFill, x, y - up + ch2, w - cw + 0.5f, ch, 180); // down
            Utils.drawCenteredRotated(sb, sideFill, x - right + cw2, y, h - cw + 0.5f, cw, 90);   // left
            Utils.drawCenteredRotated(sb, sideFill, x + right - cw2, y, h - cw + 0.5f, cw, -90);  // right
        }

        if (renderBorder) {
            sb.setColor(strokeColor);
            Utils.drawCenteredRotated(sb, corner, x - right + cw2, y + up - ch2, 0); // tl
            Utils.drawCenteredRotated(sb, corner, x - right + cw2, y - up + ch2, 90); // bl
            Utils.drawCenteredRotated(sb, corner, x + right - cw2, y - up + ch2, 180); // br
            Utils.drawCenteredRotated(sb, corner, x + right - cw2, y + up - ch2, -90); // tr

            Utils.drawCenteredRotated(sb, side, x, y + up - sh2, w - cw + 0.5f, sh, 0); // up
            Utils.drawCenteredRotated(sb, side, x, y - up + sh2, w - cw + 0.5f, sh, 180); // down
            Utils.drawCenteredRotated(sb, side, x - right + sh2, y, h - cw + 0.5f, sh, 90);   // left
            Utils.drawCenteredRotated(sb, side, x + right - sh2, y, h - cw + 0.5f, sh, -90);  // right
        }
    }
}
