package com.distraction.crla.entity;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.utils.Utils;

public class NinePatch extends Entity {

    private final Context context;
    private TextureRegion corner;
    private TextureRegion cornerFill;
    private TextureRegion side;
    private TextureRegion sideFill;
    private TextureRegion fill;
    private Color strokeColor;
    private Color fillColor;
    private boolean customFill = false;

    public boolean renderBorder = true;

    public float scale = 1f;

    private float dashLength = 0f;
    private float dashGap = 0f;

    public NinePatch(Context context, int radius, int stroke, float x, float y, int w, int h) {
        this(context, radius, stroke, Constants.UI1, Constants.UI2, x, y, w, h);
    }

    public NinePatch(Context context, int radius, int stroke, Color strokeColor, Color fillColor, float x, float y, int w, int h) {
        this.context = context;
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

    public void setDash(float dashLength, float dashGap) {
        this.dashLength = dashLength;
        this.dashGap = dashGap;
    }

    public void setFill(TextureRegion fill) {
        this.fill = fill;
        this.fillColor = Color.WHITE;
        customFill = true;
    }

    public void setSizes(int radius, int stroke) {
        corner = context.getCorner(radius, stroke);
        cornerFill = context.getCornerFill(radius);
        side = context.getSide(stroke);
        sideFill = context.getSideFill(radius);
    }

    public void setStrokeColor(Color c) {
        this.strokeColor = c;
    }

    public void setFillColor(Color c) {
        this.fillColor = c;
    }

    public void render(SpriteBatch sb) {
        render(sb, x, y);
    }

    public void render(SpriteBatch sb, float x, float y) {
        float w = this.w * scale;
        float h = this.h * scale;
        float cw = corner.getRegionWidth();
        float ch = corner.getRegionHeight();
        float cw2 = corner.getRegionWidth() / 2f;
        float ch2 = corner.getRegionHeight() / 2f;
        float sh = side.getRegionHeight();
        float right = w / 2f;
        float up = h / 2f;
        float iw = w - cw * 2;
        float ih = h - ch * 2;

        sb.setColor(fillColor);
        if (!customFill) {
            Utils.drawCentered(sb, fill, x, y, iw + 1, ih + 1);
            Utils.drawCenteredRotated(sb, cornerFill, x - right + cw2, y + up - ch2, 0);
            Utils.drawCenteredRotated(sb, cornerFill, x - right + cw2, y - up + ch2, 90);
            Utils.drawCenteredRotated(sb, cornerFill, x + right - cw2, y - up + ch2, 180);
            Utils.drawCenteredRotated(sb, cornerFill, x + right - cw2, y + up - ch2, -90);
            Utils.drawCenteredRotated(sb, sideFill, x, y + up - ch2, iw + 0.5f, ch, 0);
            Utils.drawCenteredRotated(sb, sideFill, x, y - up + ch2, iw + 0.5f, ch, 180);
            Utils.drawCenteredRotated(sb, sideFill, x - right + cw2, y, ih + 0.5f, cw, 90);
            Utils.drawCenteredRotated(sb, sideFill, x + right - cw2, y, ih + 0.5f, cw, -90);
        } else {
            Utils.drawCentered(sb, fill, x, y, w - cw, h - ch);
        }

        if (renderBorder) {
            sb.setColor(strokeColor);
            Utils.drawCenteredRotated(sb, corner, x - right + cw2, y + up - ch2, 0);
            Utils.drawCenteredRotated(sb, corner, x - right + cw2, y - up + ch2, 90);
            Utils.drawCenteredRotated(sb, corner, x + right - cw2, y - up + ch2, 180);
            Utils.drawCenteredRotated(sb, corner, x + right - cw2, y + up - ch2, -90);
            drawStrokeSide(sb, x - iw / 2f, y + up - sh, iw, sh, false); // top
            drawStrokeSide(sb, x - iw / 2f, y - up, iw, sh, false); // bottom
            drawStrokeSide(sb, x - right, y - ih / 2f, ih, sh, true); // left
            drawStrokeSide(sb, x + right - sh, y - ih / 2f, ih, sh, true); // right
        }
    }

    private void drawStrokeSide(
        SpriteBatch sb,
        float x, float y,
        float length, float thickness,
        boolean vertical
    ) {
        if (length <= 0f) return;
        if (dashLength <= 0f) {
            sb.draw(side, x, y, vertical ? thickness : length, vertical ? length : thickness);
            return;
        }

        int count = Math.max(1, Math.round((length + dashGap) / (dashLength + dashGap)));
        float actualDash = (length - (count + 1) * dashGap) / count;
        if (actualDash <= 0f) return;
        for (int i = 0; i < count; i++) {
            float offset = dashGap + i * (actualDash + dashGap);
            sb.draw(
                side,
                x + (vertical ? 0f : offset),
                y + (vertical ? offset : 0f),
                vertical ? thickness : actualDash,
                vertical ? actualDash : thickness
            );
        }
    }
}
