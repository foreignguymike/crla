package com.distraction.crla.entity;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.pane.GameCharacter;
import com.distraction.crla.utils.Utils;

public class ChatMessageItem extends Entity {

    private static final float NAME_HEIGHT = 25;
    private static final float VPADDING = 15;
    private static final float HPADDING = 20;
    private static final float MARGIN = 30;
    private static final float MAX_BUBBLE_WIDTH = 400;
    private static final float MIN_BUBBLE_WIDTH = 64;
    public static final int TYPING_WIDTH = 80;
    public static final int TYPING_HEIGHT = 38;

    private final BitmapFont labelFont;
    private final BitmapFont font;
    private final NinePatch patch;
    private final GameCharacter character;
    private final GlyphLayout layout;
    private final boolean showName;
    private final float bubbleOffset;
    private final float bubbleWidth;
    private final float bubbleHeight;

    // x is the center of the pane; y is the TOP of this item.
    public ChatMessageItem(Context context, GameCharacter character, boolean showName,
                           String message, float x, float y, float w) {
        this.character = character;
        this.showName = showName;
        labelFont = context.getLabelFont();
        font = context.getUIFont();
        this.x = x;
        this.y = y;
        this.w = w;

        float maxWidth = Math.min(MAX_BUBBLE_WIDTH, w - MARGIN * 2);
        layout = new GlyphLayout(font, message, Constants.UI6,
            maxWidth - HPADDING * 2, Align.left, true);
        // Fit short messages instead of giving every bubble the maximum width.
        bubbleWidth = Math.min(maxWidth, Math.max(MIN_BUBBLE_WIDTH,
            (float) Math.ceil(layout.width + HPADDING * 2)));
        bubbleHeight = (float) Math.ceil(VPADDING * 2 + Math.max(layout.height, font.getCapHeight()));
        bubbleOffset = showName ? Math.max(NAME_HEIGHT, labelFont.getCapHeight() + 8) : 0;
        h = bubbleOffset + bubbleHeight;

        patch = new NinePatch(context, 8, 1, Constants.UI4, character.bubbleColor,
            bubbleLeft(bubbleWidth) + bubbleWidth / 2f,
            y - bubbleOffset - bubbleHeight / 2f,
            (int) bubbleWidth, (int) bubbleHeight);
        patch.renderStroke = false;
    }

    private float bubbleLeft(float width) {
        return character == GameCharacter.ALEX
            ? x + w / 2f - MARGIN - width
            : x - w / 2f + MARGIN;
    }

    private void renderName(SpriteBatch sb, float top) {
        if (!showName) return;
        labelFont.setColor(character.nameColor);
        labelFont.draw(sb, character.name, x - w / 2f + MARGIN, top,
            w - MARGIN * 2, character == GameCharacter.ALEX ? Align.right : Align.left, false);
    }

    public void render(SpriteBatch sb, float top) {
        renderName(sb, top);
        float bubbleTop = top - bubbleOffset;
        patch.render(sb, bubbleLeft(bubbleWidth) + bubbleWidth / 2f,
            bubbleTop - bubbleHeight / 2f);
        font.draw(sb, layout, bubbleLeft(bubbleWidth) + HPADDING, bubbleTop - VPADDING);
    }

    public float getTypingHeight() {
        return bubbleOffset + TYPING_HEIGHT;
    }

    // Use the pending message's speaker and alignment, but not its text or size.
    public void renderTyping(SpriteBatch sb, float top, NinePatch typingPatch,
                             TextureRegion dot, float elapsed) {
        renderName(sb, top);
        float cx = bubbleLeft(TYPING_WIDTH) + TYPING_WIDTH / 2f;
        float cy = top - bubbleOffset - TYPING_HEIGHT / 2f;
        typingPatch.setFillColor(character.bubbleColor);
        typingPatch.render(sb, cx, cy);
        for (int i = 0; i < 3; i++) {
            float pulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 7f - i * 1.1f);
            sb.setColor(Constants.UI55.r, Constants.UI55.g, Constants.UI55.b, 0.35f + 0.65f * pulse);
            Utils.drawCentered(sb, dot, cx + (i - 1) * 17, cy, 8, 8);
        }
        sb.setColor(1, 1, 1, 1);
    }
}
