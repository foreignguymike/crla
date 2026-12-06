package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.TrialData;
import com.distraction.crla.utils.MouseCallback;

public class TrialHeaderPane extends Pane {

    private final LogEntry logEntry;
    private final TrialData trialData;
    private final BitmapFont smallFont;
    private final BitmapFont largeFont;
    private final TerminalBackButton backButton;

    public TrialHeaderPane(Context context, TrialData trialData, MouseCallback callback, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        this.logEntry = context.getEntry(trialData.id);
        this.trialData = trialData;
        smallFont = context.getHeaderFont();
        largeFont = context.getUiValueFont();
        backButton = new TerminalBackButton(context, callback, Button.ColorData.LIGHT, x + 140, y + 43, 212, 52);
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        backButton.onMouseMoved(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        return backButton.onMousePressed(pressed);
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        backButton.render(sb);
        largeFont.setColor(Constants.UI6);
        largeFont.draw(sb, logEntry.title, x + 300, y + 54);
        smallFont.setColor(Constants.UI4);
        smallFont.draw(sb, "LATTICE MANIPULATION APPARATUS", x + w - 600, y + 52);
    }
}
