package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.Entity;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.utils.Utils;

public class ProductionTargetItem extends Entity {

    private static final float BAR_GAP = 1f;

    private final String title;
    private final int best;
    private final int target;
    private final int min;
    private final int[] histogram;
    private final String[] values;
    private final String[] barValues;

    private final NinePatch patch;
    private final BitmapFont smallLabelFont;
    private final BitmapFont valueFont;

    private final GlyphLayout layout;
    private final TextureRegion pixel;

    private final float barsStart;
    private final float barsEnd;
    private final float barWidth;

    private int hoveredIndex = -1;
    private float mx;
    private float my;
    private final NinePatch tipPatch;

    private final int sum;

    public ProductionTargetItem(Context context, String title, int best, int target, int min, int[] histogram, float x, float y, int w, int h) {
        this.title = title;
        this.best = best;
        this.target = target;
        this.min = min;
        this.histogram = histogram;

        patch = new NinePatch(context, 8, 1, Constants.UI3, Constants.UI3, x, y, w, h);
        patch.renderStroke = false;
        smallLabelFont = context.getSmallLabelFont();
        valueFont = context.getUiValueFont();
        layout = new GlyphLayout(valueFont, "" + best, (best > 0 && best <= target) ? Constants.ACCEPT : Constants.DANGER70, 100, Align.left, false);
        pixel = context.getPixel();
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;

        barsStart = x - 50;
        barsEnd = x + w / 2f - 10;
        barWidth = (barsEnd - barsStart) / this.histogram.length;
        tipPatch = new NinePatch(context, 4, 1, Constants.UI4, Constants.UI2, 0, 0, 30, 30);

        int total = 0;
        for (int count : histogram) total += count * count;
        sum = total;

        values = new String[histogram.length];
        for (int i = 0; i < values.length; i++) values[i] = (min + i) + "";
        barValues = new String[histogram.length];
        for (int i = 0; i < barValues.length; i++) barValues[i] = formatPercent(getShare(i));
    }

    private float getShare(int index) {
        float value = histogram[index];
        return sum > 0 ? 100f * value * value / sum : 0;
    }

    private String formatPercent(float pct) {
        if (pct > 0 && pct < 0.001) return "<0.001% of programs";
        return Utils.format(pct, 3) + "% of programs";
    }

    public void onMouseMoved(float mx, float my) {
        if (min == -1) return;
        this.mx = mx;
        this.my = my;
        if (my > y - h / 2f && my < y + h / 2f - 30 && mx > barsStart && mx < barsEnd) {
            hoveredIndex = (int) ((mx - barsStart) / barWidth);
        } else {
            hoveredIndex = -1;
        }
    }

    public void render(SpriteBatch sb) {
        patch.render(sb);
        smallLabelFont.setColor(Constants.UI5);
        smallLabelFont.draw(sb, title, x - w / 2f + 10, y + h / 2f - 10);
        valueFont.draw(sb, layout, x - w / 2f + 10, y - 4);
        smallLabelFont.setColor(Constants.UI55);
        smallLabelFont.draw(sb, "/ " + target, x - w / 2f + layout.width + 20, y - 10);

        if (best > 0) {
            renderHistogram(sb);
        }
    }

    private Color getColorMarker(int index) {
        if (best == min + index) {
            if (best <= target) return Constants.ACCEPT;
            else return Constants.DANGER70;
        } else {
            return index == hoveredIndex ? Constants.UI6 : Constants.UI5;
        }
    }

    private void renderHistogram(SpriteBatch sb) {
        for (int i = 0; i < histogram.length; i++) {
            if (histogram[i] == 0) continue;
            sb.setColor(getColorMarker(i));
            float barHeight = Math.max(1f, h * 0.5f * histogram[i] / 1000f);
            sb.draw(pixel, barsStart + i * barWidth + BAR_GAP, y - 30, barWidth - BAR_GAP, barHeight);

            float x1 = barsStart + i * barWidth + barWidth / 2f - 2;
            if (target == min + i) {
                sb.setColor(Constants.UI6);
                sb.draw(pixel, x1, y - 36, 4, 4);
            }
            if (best == min + i) {
                sb.setColor(getColorMarker(i));
                sb.draw(pixel, x1, y - 36, 4, 4);
            }
        }

        if (hoveredIndex != -1) {
            smallLabelFont.draw(sb, barValues[hoveredIndex], x - w / 2f - 10, y + h / 2f - 10f, w, Align.right, false);
            tipPatch.render(sb, mx, my + 15);
            smallLabelFont.draw(sb, values[hoveredIndex], mx - 50, my + 20, 100, Align.center, false);
        }
    }

}
