package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.utils.IntCallback;

public class ChapterPane extends LogEntryContentPane {

    private final TextureRegion pixel;
    private final BitmapFont titleFont;

    private final ChapterCard[] cards;

    public ChapterPane(Context context, IntCallback callback) {
        super(context, null, null);
        pixel = context.getPixel();
        titleFont = context.getUiValueFont();

        cards = new ChapterCard[Context.NUM_CHAPTERS];
        for (int i = 0; i < cards.length; i++) {
            cards[i] = new ChapterCard(context, callback, context.getChapter(i + 1), 0, 0, (int) (w - 40), 114);
        }
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        for (ChapterCard card : cards) card.onMouseMoved(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        boolean handled = false;
        for (ChapterCard card : cards) handled |= card.onMousePressed(pressed);
        return handled;
    }

    public void render(SpriteBatch sb) {
        float top = y + h;
        titleFont.setColor(Constants.UI6);
        titleFont.draw(sb, "Chapter Select", x + 20, top -= 40);

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 20, top -= 50, w - 40, 3);

        top += cards[0].h / 2f;
        for (ChapterCard card : cards) card.render(sb, x + w / 2f, top -= card.h + 20);
    }
}
