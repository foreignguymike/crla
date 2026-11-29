package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Context;
import com.distraction.crla.utils.MouseCallback;

public class TextButton extends Button {

    private final BitmapFont font;
    private final Color textColor;
    private final String text;

    public TextButton(Context context, MouseCallback callback, ColorData colorData, BitmapFont font, Color textColor, String text, float x, float y, int w, int h) {
        super(context, callback, colorData, x, y, w, h);
        this.font = font;
        this.textColor = textColor;
        this.text = text;
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        font.setColor(textColor);
        font.draw(sb, text, x - w / 2f, y + font.getCapHeight() / 2f, w, Align.center, false);
    }
}
