package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.Entity;
import com.distraction.crla.entity.NinePatch;

public class ProductionTargetItem extends Entity {

    private final String title;
    private final int best;
    private final int target;

    private final NinePatch patch;
    private final BitmapFont smallLabelFont;
    private final BitmapFont valueFont;

    private final GlyphLayout layout;

    public ProductionTargetItem(Context context, String title, int best, int target, float x, float y, int w, int h) {
        this.title = title;
        this.best = best;
        this.target = target;
        patch = new NinePatch(context, 4, 1, Constants.UI3, Constants.UI3, x, y, w, h);
        patch.renderBorder = false;
        smallLabelFont = context.getSmallLabelFont();
        valueFont = context.getUiValueFont();
        layout = new GlyphLayout(valueFont, "" + best, (best > 0 && best <= target) ? Constants.ACCEPT : Constants.UI5, 100, Align.left, false);
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public void render(SpriteBatch sb) {
        patch.render(sb);
        smallLabelFont.setColor(Constants.UI5);
        smallLabelFont.draw(sb, title, x - w / 2f + 10, y + h / 2f - 10);
        valueFont.draw(sb, layout, x - w / 2f + 10, y - 4);
        smallLabelFont.setColor(Constants.UI55);
        smallLabelFont.draw(sb, "/ " + target, x - w / 2f + layout.width + 20, y - 10);
    }

}
