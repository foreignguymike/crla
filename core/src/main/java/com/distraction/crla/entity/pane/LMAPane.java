package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.utils.MouseCallback;

public class LMAPane extends Pane {

    private final BitmapFont headerFont;
    private final BitmapFont labelFont;
    private final TrialController controller;
    private final TextButton resetButton;

    public LMAPane(Context context, TrialController controller, MouseCallback callback, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        this.controller = controller;
        headerFont = context.getHeaderFont();
        labelFont = context.getLabelFont();
        patch.setFill(context.getImage("lmagradient"));
        patch.setFillColor(Color.WHITE);
        resetButton = new TextButton(context, callback, Button.ColorData.DEFAULT, context.getLabelFont(), Constants.UI5, "Reset Camera", x + w - 100, y + 44, 152, 42);
    }

    @Override
    protected NinePatch getPatch(Context context, int w, int h) {
        return new NinePatch(context, 4, 3, Constants.UI5, Constants.DIALOG_FILL, x + w / 2f, y + h / 2f, w, h);
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        resetButton.onMouseMoved(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        return resetButton.onMousePressed(pressed);
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        headerFont.setColor(Constants.UI5);
        headerFont.draw(sb, "LMA-01 | CONTAINMENT FIELD", x + 24, y + h - 19);
        resetButton.render(sb);
    }
}
