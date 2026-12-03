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

    public interface TrialCallback {
        void callback(int programSlot);
    }

    private final TextureRegion pixel;
    private final BitmapFont smallLabelFont;
    private final BitmapFont titleFont;
    private final BitmapFont labelFont;

    private final GlyphLayout layout;
    private final ProductionTargetItem[] productionTargets;

    private final TrialProgramItem[] programs;
    private final TrialCallback callback;

    public TrialPane(Context context, ProgressionManager manager, LogEntry entry, TrialCallback callback) {
        super(context, manager, entry);

        pixel = context.getPixel();
        smallLabelFont = context.getSmallLabelFont();
        titleFont = context.getUiValueFont();
        labelFont = context.getLabelFont();
        this.callback = callback;

        TrialData data = manager.getTrialData(entry.id);
        TrialResult result = manager.getTrialResult(entry.id);
        int cycles = result == null ? 0 : result.getBestCycles();
        int instructions = result == null ? 0 : result.getBestInstructions();
        int cost = result == null ? 0 : result.getBestCost();
        String[] titles = {"CYCLES", "INSTRUCTIONS", "COST"};
        int[] best = {cycles, instructions, cost};
        int[] targets = {data.targetCycles, data.targetInstructions, data.targetCost};
        int pw = (int) (w - 60 - 40) / 3;
        productionTargets = new ProductionTargetItem[3];
        for (int i = 0; i < productionTargets.length; i++) {
            productionTargets[i] = new ProductionTargetItem(context, titles[i], best[i], targets[i], x + 30 + 20 * i + pw * i + pw / 2f, y + h - 466, pw + 4, 74);
        }

        layout = new GlyphLayout(labelFont, data.briefing, Constants.UI55, w / 2f - 60, Align.left, true);

        pw = (int) (w - 60 - 20) / 2;
        programs = new TrialProgramItem[4];
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 2; col++) {
                int slot = row * 2 + col;
                programs[slot] = new TrialProgramItem(
                    context,
                    (left) -> {
                        manager.createProgram(entry.id, slot);
                        callback.callback(slot);
                    },
                    manager.getProgram(entry.id, slot),
                    x + 30 + col * 20 + pw * col + pw / 2f,
                    y + h - 620 - row * 90,
                    pw,
                    70
                );
            }
        }
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        for (TrialProgramItem item : programs) item.onMouseMoved(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        boolean handled = false;
        for (TrialProgramItem item : programs) handled |= item.onMousePressed(pressed);
        return handled;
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

        for (TrialProgramItem item : programs) item.render(sb);

    }
}
