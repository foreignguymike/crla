package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.utils.Utils;

public class NoticePane extends LogEntryContentPane {

    private static final float SENDERX = 130;

    private final TextureRegion pixel;
    private final TextureRegion logo;
    private final BitmapFont labelFont;
    private final BitmapFont smallLabelFont;
    private final BitmapFont titleFont;

    private final GlyphLayout layout = new GlyphLayout();

    public NoticePane(Context context, ProgressionManager manager, LogEntry entry, float x, float y, int w, int h) {
        super(context, manager, entry, x, y, w, h);
        pixel = context.getPixel();
        logo = context.getImage("logo");
        smallLabelFont = context.getSmallLabelFont();
        titleFont = context.getUiValueFont();
        labelFont = context.getLabelFont();

        layout.setText(labelFont, entry.message, Constants.UI55, w - 30, Align.left, true);

        manager.completeEntry(entry.id);
    }

    @Override
    public void render(SpriteBatch sb) {
//        super.render(sb);
        float top = y + h;
        sb.setColor(Constants.UI6);
        Utils.drawCentered(sb, logo, x + 70, top -= 70, 60, 60);
        labelFont.setColor(Constants.UI6);
        labelFont.draw(sb, "LATTICE RESEARCH DIVISION", x + 130, top + 6);
        if (entry.footer != null) {
            smallLabelFont.setColor(Constants.UI5);
            smallLabelFont.draw(sb, entry.footer, x, top + 40, w - 30, Align.right, false);
        }

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 20, top -= 50, w - 40, 3);

        smallLabelFont.setColor(Constants.UI5);
        smallLabelFont.draw(sb, entry.subtitle, x + 40, top -= 30);

        titleFont.setColor(Constants.UI6);
        titleFont.draw(sb, entry.title, x + 40, top -= 30);

        labelFont.setColor(Constants.UI55);
        if (entry.from != null) {
            smallLabelFont.draw(sb, "FROM", x + 40, top -= 50);
            labelFont.draw(sb, entry.from, x + SENDERX, top + 2);
        }
        if (entry.to != null) {
            smallLabelFont.draw(sb, "TO", x + 40, top -= 30);
            labelFont.draw(sb, entry.to, x + SENDERX, top + 2);
        }
        if (entry.date != null) {
            smallLabelFont.draw(sb, "DATE", x + 40, top -= 30);
            labelFont.draw(sb, entry.date, x + SENDERX, top + 2);
        }

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 20, top -= 50, w - 40, 3);

        labelFont.draw(sb, layout, x + 40, top -= 30);
//        labelFont.setColor(Constants.UI55);
//        labelFont.draw(sb, entry.message, x + 40, top -= 30, w - 30, Align.left, true);
//        labelFont.setColor(Constants.UI55);
        labelFont.draw(sb, entry.signature, x + 40, top -= layout.height + 40);
    }
}
