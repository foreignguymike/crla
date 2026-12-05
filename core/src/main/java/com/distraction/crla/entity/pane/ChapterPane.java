package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.utils.SimpleCallback;

public class ChapterPane extends LogEntryContentPane {

    private final TextureRegion pixel;
    private final BitmapFont titleFont;

    public ChapterPane(Context context, SimpleCallback callback) {
        super(context, null, null);
        pixel = context.getPixel();
        titleFont = context.getUiValueFont();
    }

    public void render(SpriteBatch sb) {
        float top = y + h;
        titleFont.setColor(Constants.UI6);
        titleFont.draw(sb, "Chapter Select", x + 20, top -= 40);

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 20, top -= 50, w - 40, 3);
    }
}
