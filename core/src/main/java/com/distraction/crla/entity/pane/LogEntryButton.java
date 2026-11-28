package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.utils.MouseCallback;

public class LogEntryButton extends Button {

    private final String text;
    private final BitmapFont font;

    public LogEntryButton(Context context, MouseCallback callback, ColorData colorData, String text, float x, float y, int w, int h) {
        super(context, callback, colorData, x, y, w, h);
        this.text = text;
        font = context.getUIFont();
        patch.renderBorder = false;
    }

    public void render(SpriteBatch sb, boolean unlocked) {
        super.render(sb);
        if (unlocked) {
            font.setColor(Constants.UI5);
            font.draw(sb, text, x - 180, y);
        } else {
            font.setColor(Constants.UI4);
            font.draw(sb, "???", x - 180, y);
        }
    }
}
