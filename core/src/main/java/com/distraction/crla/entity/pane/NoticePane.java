package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.utils.SimpleCallback;
import com.distraction.crla.utils.Utils;

public class NoticePane extends LogEntryContentPane {

    private static final float SENDERX = 130;

    private final TextureRegion pixel;
    private final TextureRegion logo;
    private final BitmapFont smallLabelFont;
    private final BitmapFont titleFont;
    private final BitmapFont labelFont;
    private final SimpleCallback callback;

    private final GlyphLayout layout = new GlyphLayout();

    private final NinePatch patch;
    private final Button button;

    public NoticePane(Context context, ProgressionManager manager, LogEntry entry, SimpleCallback callback) {
        super(context, manager, entry);
        this.callback = callback;
        pixel = context.getPixel();
        logo = context.getImage("logo");
        smallLabelFont = context.getSmallLabelFont();
        titleFont = context.getUiValueFont();
        labelFont = context.getLabelFont();

        layout.setText(labelFont, entry.message, Constants.UI55, w - 100, Align.left, true);

        patch = new NinePatch(context, 8, 1, Constants.UI5, Constants.UI3, x + 30 + 200, y + 110, 400, 120);
        button = new TextButton(context, (left) -> callback.callback(), Button.ColorData.CHAPTER_UNLOCK, context.getLabelFont(), Constants.UI6, "Access Phase " + entry.chapterUnlock + " Workspace", x + 30 + 200, y + 94, 360, 50);

        manager.completeEntry(entry.id);
    }

    protected NinePatch getPatch(Context context, int w, int h) {
        return new NinePatch(context, 16, 3, Constants.UI6, Constants.DIALOG_FILL, x + w / 2f, y + h / 2f, w, h);
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        button.onMouseMoved(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        return button.onMousePressed(pressed);
    }

    @Override
    public void render(SpriteBatch sb) {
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

        if (entry.chapterUnlock > 0) {
            renderUnlock(sb);
        }

        labelFont.draw(sb, layout, x + 40, top -= 30);
    }

    private void renderUnlock(SpriteBatch sb) {
        patch.render(sb);
        smallLabelFont.setColor(Constants.ACCEPT);
        smallLabelFont.draw(sb, "WORKSPACE AUTHORIZED", x + 50, y + 150);
        button.render(sb);
    }
}
