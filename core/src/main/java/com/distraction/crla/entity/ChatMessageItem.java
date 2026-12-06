package com.distraction.crla.entity;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.pane.GameCharacter;

public class ChatMessageItem extends Entity {

    private static final float NAME_HEIGHT = 25;
    private static final float VPADDING = 15;
    private static final float BUBBLE_WIDTH = 400;

    private final BitmapFont labelFont;
    private final BitmapFont font;
    private final NinePatch patch;
    private final GameCharacter character;
    private final GlyphLayout layout;

    private final float xo;
    private final float bubbleOffset;

    public ChatMessageItem(Context context, GameCharacter character, boolean showName, String message, float x, float y, float w) {
        this.character = character;
        labelFont = context.getLabelFont();
        font = context.getUIFont();
        this.x = x;
        this.y = y; // y is top
        this.w = w;

        layout = new GlyphLayout(font, message, Constants.UI55, BUBBLE_WIDTH - 40, Align.left, true);
        bubbleOffset = showName ? NAME_HEIGHT : 0;
        float bubbleHeight = VPADDING * 2f + layout.height;
        h = bubbleOffset + bubbleHeight;
        xo = character == GameCharacter.ALEX ? w - 30 - BUBBLE_WIDTH : 30;
        patch = new NinePatch(context, 8, 1, Constants.UI4, character.bubbleColor, x + xo - w / 2f + BUBBLE_WIDTH / 2f, y - bubbleOffset - bubbleHeight / 2f, (int) BUBBLE_WIDTH, (int) (h - bubbleOffset));
        patch.renderStroke = false;
    }

    public void render(SpriteBatch sb, float y) {
        labelFont.setColor(character.nameColor);
        labelFont.draw(sb, character.name, x - w / 2f + 30, y, w - 60, character == GameCharacter.ALEX ? Align.right : Align.left, false);
        patch.render(sb, patch.x, y);
        font.draw(sb, layout, x - w / 2f + xo + 20, y - bubbleOffset - VPADDING);
    }

}
