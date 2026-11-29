package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Context;
import com.distraction.crla.utils.MouseCallback;

public class TerminalBackButton extends Button {

    private final BitmapFont font;

    public TerminalBackButton(Context context, MouseCallback callback, ColorData colorData, float x, float y, int w, int h) {
        super(context, callback, colorData, x, y, w, h);
        font = context.getUIFont();
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        font.draw(sb, "<  TERMINAL", x - w / 2f, y + font.getCapHeight() / 2f, w, Align.center, false);
    }
}
