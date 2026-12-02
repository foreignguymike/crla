package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.entry.TrialData;
import com.distraction.crla.entry.TrialResult;

public class TrialPane extends LogEntryContentPane {

    private final TextureRegion pixel;
    private final BitmapFont smallLabelFont;
    private final BitmapFont titleFont;
    private final BitmapFont labelFont;

    private final GlyphLayout layout;
    private final ProductionTargetItem[] productionTargets;

    public TrialPane(Context context, ProgressionManager manager, LogEntry entry) {
        super(context, manager, entry);

        pixel = context.getPixel();
        smallLabelFont = context.getSmallLabelFont();
        titleFont = context.getUiValueFont();
        labelFont = context.getLabelFont();

        TrialData data = manager.getTrialData(entry.id);
        TrialResult result = manager.getTrialResult(entry.id);
        int cycles = result == null ? 0 : result.bestCycles;
        int instructions = result == null ? 0 : result.bestInstructions;
        int cost = result == null ? 0 : result.bestCost;
        String[] titles = {"CYCLES", "INSTRUCTIONS", "COST"};
        int[] best = {cycles, instructions, cost};
        int[] targets = {data.targetCycles, data.targetInstructions, data.targetCost};

        layout = new GlyphLayout(labelFont, data.briefing, Constants.UI55, w / 2f - 60, Align.left, true);
        int pw = (int) (w - 60 - 40) / 3;
        productionTargets = new ProductionTargetItem[3];
        for (int i = 0; i < productionTargets.length; i++) {
            productionTargets[i] = new ProductionTargetItem(context, titles[i], best[i], targets[i], x + 30 + 20 * i + pw * i + pw / 2f, y + h - 466, pw + 4, 74);
        }
    }

    @Override
    public void onMouseMoved(float mx, float my) {

    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        return false;
    }

    @Override
    public void render(SpriteBatch sb) {
        float top = y + h;

        smallLabelFont.setColor(Constants.UI5);
        smallLabelFont.draw(sb, entry.subtitle, x + 30, top - 20);
        titleFont.setColor(Constants.UI6);
        titleFont.draw(sb, entry.title, x + 30, top - 50);

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 30, top - 100, w - 60, 3);

        smallLabelFont.draw(sb, "EXPERIMENT BRIEFING", x + 30, top - 126);
        labelFont.draw(sb, layout, x + 30, top - 160);

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 30, top - 386, w - 60, 3);

        smallLabelFont.draw(sb, "PRODUCTION TARGETS", x + 30, top - 401);

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 30, top - 526, w - 60, 3);

        for (ProductionTargetItem item : productionTargets) item.render(sb);

        smallLabelFont.draw(sb, "OPERATIONAL PROGRAMS", x + 30, top - 552);

    }
}
