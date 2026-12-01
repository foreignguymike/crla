package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.Entity;
import com.distraction.crla.entity.NinePatch;

public class ArchiveMessage extends Entity {

    private static final int WIDTH = 600;
    private static final float TEXT_HORIZONTAL_PADDING = 90f;

    private final GameCharacter character;

    private final BitmapFont messageFont;
    private final GlyphLayout layout;
    private final NinePatch patch;

    public ArchiveMessage(Context context, GameCharacter character, String message, float x, float panew) {
        this.character = character;
        messageFont = context.getLabelFont();

        w = panew - 200;
        layout = new GlyphLayout(messageFont, message, Constants.UI55, w - 2 * TEXT_HORIZONTAL_PADDING - 20, Align.left, true);
        h = Math.max(60, 20 + layout.height);
        this.x = x + w / 2f + 30;

        patch = new NinePatch(
            context.getImage("buttoncorner"),
            context.getImage("buttonside"),
            context.getPixel(),
            Constants.UI3,
            Constants.UI3,
            x + 60,
            y + h - 30,
            50, 50
        );
    }

    public void render(SpriteBatch sb, float y) {
        patch.render(sb, patch.x + 2, y + h - patch.h / 2f - 6);
        messageFont.setColor(character.nameColor);
        messageFont.draw(sb, character.name, x - w / 2f + TEXT_HORIZONTAL_PADDING, y + h);
        messageFont.draw(sb, layout, x - w / 2f + TEXT_HORIZONTAL_PADDING, y + h - 24);
    }

}
