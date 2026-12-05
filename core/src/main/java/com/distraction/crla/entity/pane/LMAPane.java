package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.LMA;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.entry.TrialData;
import com.distraction.crla.utils.MouseCallback;

public class LMAPane extends Pane {

    private final BitmapFont headerFont;
    private final TextButton resetButton;
    private final TextButton pathButton;
    private final String lmaString;

    public LMAPane(Context context, TrialData trialData, LMA lma, MouseCallback callback, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        headerFont = context.getHeaderFont();
        patch.setFill(context.getImage("lmagradient"));
        resetButton = new TextButton(context, callback, Button.ColorData.DEFAULT, context.getLabelFont(), Constants.UI5, "Reset Camera", x + w - 100, y + 44, 152, 42);
        pathButton = new TextButton(context, (left) -> lma.togglePath(), Button.ColorData.DEFAULT, context.getLabelFont(), Constants.UI5, "Toggle Path", x + 100, y + 44, 152, 42);

        lmaString = "LMA-0" + (trialData.version.ordinal() + 1) + " | CONTAINMENT FIELD";
    }

    @Override
    protected NinePatch getPatch(Context context, int w, int h) {
        return new NinePatch(context, 4, 3, Constants.UI5, Constants.DIALOG_FILL, x + w / 2f, y + h / 2f, w, h);
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        resetButton.onMouseMoved(mx, my);
        pathButton.onMouseMoved(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        return resetButton.onMousePressed(pressed) || pathButton.onMousePressed(pressed);
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        headerFont.setColor(Constants.UI5);
        headerFont.draw(sb, lmaString, x + 24, y + h - 19);
        resetButton.render(sb);
        pathButton.render(sb);
    }
}
