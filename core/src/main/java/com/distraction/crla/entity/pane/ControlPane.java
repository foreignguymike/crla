package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.distraction.crla.Context;
import com.distraction.crla.utils.MouseCallback;

public class ControlPane extends Pane {

    private final PlayButton button;

    public ControlPane(Context context, MouseCallback callback, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        button = new PlayButton(context, callback, new Button.ColorData(), x + 150, y + 50, 300, 50);
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        button.onMouseMoved(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        return button.onMousePressed(pressed);
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        button.render(sb);
    }
}
