package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.Chapter;
import com.distraction.crla.utils.ChapterResult;
import com.distraction.crla.utils.IntCallback;
import com.distraction.crla.utils.Utils;

public class ChapterCard extends Button {

    private static final float PADDING = 30;

    private final Context context;
    private final Chapter chapter;
    private final TextureRegion pixel;
    private final TextureRegion caret;
    private final TextureRegion dot;
    private final TextureRegion check;
    private final TextureRegion medal;
    private final String completedString;
    private final String certifiedString;
    private final boolean completed;
    private final boolean certified;

    private final BitmapFont titleFont;
    private final BitmapFont font;
    private final BitmapFont smallLabelFont;

    private final String headerText;
    private final String titleText;
    private final String dateText;

    public ChapterCard(Context context, IntCallback callback, Chapter chapter, float x, float y, int w, int h) {
        super(context, (left) -> callback.callback(chapter.number), ColorData.CHAPTER_CARD, x, y, w, h);
        this.context = context;
        this.chapter = chapter;
        pixel = context.getPixel();
        caret = context.getImage("caret");
        dot = context.getImage("dot");
        check = context.getImage("iconcheck");
        medal = context.getImage("iconmedal");
        smallLabelFont = context.getSmallLabelFont();
        titleFont = context.getUiValueFont();
        font = context.getLabelFont();

        headerText = "CHAPTER 0" + chapter.number;
        titleText = chapter.title;
        dateText = chapter.date;

        ChapterResult result = context.getChapterResult(chapter.number);
        completedString = result.numTrialsCompleted + " / " + result.numTrials;
        certifiedString = result.numTrialsCertified + " / " + result.numTrials;
        completed = result.numTrials == result.numTrialsCompleted;
        certified = result.numTrials == result.numTrialsCertified;
    }

    @Override
    public void render(SpriteBatch sb, float x, float y) {
        super.render(sb, x, y);
        this.x = x;
        this.y = y;
        patch.x = x;
        patch.y = y;
        float top = y + h / 2f;
        font.setColor(Constants.UI5);
        font.draw(sb, headerText, x - w / 2f + PADDING, top -= 20);
        titleFont.setColor(Constants.UI6);
        titleFont.draw(sb, titleText, x - w / 2f + PADDING, top -= 26);
        font.setColor(Constants.UI5);
        font.draw(sb, dateText, x - w / 2f + PADDING, top -= 34);
        sb.setColor(Constants.UI6);
        Utils.drawCentered(sb, caret, x + w / 2f - 40, top + 10, 20, 20);

        sb.setColor(Constants.UI5);
        sb.draw(pixel, x - w / 2f + PADDING, top -= 30, w - PADDING * 2, 1);

        top -= 20;
        smallLabelFont.setColor(Constants.UI5);
        smallLabelFont.draw(sb, "TRIALS VALIDATED", x - w / 2f + PADDING, top);
        smallLabelFont.setColor(Constants.UI6);
        smallLabelFont.draw(sb, completedString, x - w / 2f + 180, top);
        if (completed) {
            sb.setColor(Constants.ACCEPT);
            Utils.drawCentered(sb, check, x - w / 2f + 230, top - 5, 30, 30);
        }

        smallLabelFont.setColor(Constants.UI5);
        smallLabelFont.draw(sb, "CERTIFIED", x - w / 2f + 320, top);
        smallLabelFont.setColor(Constants.UI6);
        smallLabelFont.draw(sb, certifiedString, x - w / 2f + 420, top);
        if (certified) {
            sb.setColor(Constants.RESONANCE);
            Utils.drawCentered(sb, medal, x - w / 2f + 470, top - 5, 30, 30);
        }

        if (context.activeChapter == chapter.number) {
            sb.setColor(Constants.UI55);
            sb.draw(pixel, x - w / 2f + 2, y - h / 2f + 20, 5, h - 40);
            Utils.drawCentered(sb, dot,  x + w / 2f - 185, y + h / 2f - 26, 10, 10);
            smallLabelFont.setColor(Constants.UI55);
            smallLabelFont.draw(sb, "ACTIVE WORKSPACE", x - w / 2f - 30, y + h / 2f - 20, w, Align.right, false);
        }
    }
}
