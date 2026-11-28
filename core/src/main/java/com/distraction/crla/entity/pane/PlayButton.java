package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.utils.MouseCallback;

public class PlayButton extends Button {

    private final BitmapFont font;
    private boolean playing;

    public PlayButton(Context context, MouseCallback callback, ColorData colorData, float x, float y, int w, int h) {
        super(context, callback, colorData, x, y, w, h);
        font = context.getHeaderFont();
        playing = false;
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        boolean handled = false;
        if (hovered) {
            if (!this.previousPressed && pressed) {
                handled = true;
                playing = !playing;
                callback.callback(true);
            }
        }
        previousPressed = pressed;
        this.pressed = pressed && hovered;
        updateColors();
        return handled;
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        if (playing) {
            font.setColor(Constants.DANGER);
            font.draw(sb, "STOP TRIAL", x - w / 2f, y + 10, 300, Align.center, false);
        } else {
            font.setColor(Constants.POSITIVE);
            font.draw(sb, "EXECUTE TRIAL", x - w / 2f, y + 10, 300, Align.center, false);
        }
    }
}
