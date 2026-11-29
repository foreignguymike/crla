package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;

public class ControlPane extends Pane {

    private final BitmapFont headerFont;
    private final PlayButton startButton;
    private final TextButton restartButton;
    private final TextButton clearButton;

    private final TrialController controller;

    public ControlPane(Context context, TrialController controller, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        this.controller = controller;
        headerFont = context.getHeaderFont();
        restartButton = new TextButton(context, (left) -> controller.reset(), Button.ColorData.DEFAULT, context.getUIFont(), Constants.UI5, "Restart", x + 115, y + 120, 190, 50);
        clearButton = new TextButton(context, (left) -> controller.clear(), Button.ColorData.DEFAULT, context.getUIFont(), Constants.UI5, "Clear queue", x + 325, y + 120, 190, 50);
        startButton = new PlayButton(context, (left) -> controller.toggleExecution(), x + 220, y + 40, 400, 50);
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        startButton.onMouseMoved(mx, my);
        restartButton.onMouseMoved(mx, my);
        clearButton.onMouseMoved(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        boolean handled = startButton.onMousePressed(pressed);
        boolean clear = clearButton.onMousePressed(pressed);
        if (clear) startButton.stop();
        handled |= restartButton.onMousePressed(pressed);
        return handled || clear;
    }

    @Override
    public void update(float dt) {
        startButton.setPlaying(controller.isExecuting());
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        headerFont.setColor(Constants.UI5);
        headerFont.draw(sb, "CONTROLS", x + 20, y + h - 15);
        startButton.render(sb);
        restartButton.render(sb);
        clearButton.render(sb);
    }
}
