package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.LMA;
import com.distraction.crla.entry.TrialData;

public class InfoPane extends Pane {

    private static final float PADDING = 28;
    private static final float BAR_PADDING = 20f;
    private static final float BAR_GAP = 10f;
    private static final float BAR_HEIGHT = 15;

    private final TrialController controller;
    private final TrialData trialData;

    private final TextureRegion pixel;

    private final BitmapFont headerFont;
    private final BitmapFont labelFont;
    private final BitmapFont uiFont;
    private final BitmapFont uiValueFont;
    private final BitmapFont uiLargeValueFont;

    private final StatusIndicator status;

    public InfoPane(Context context, TrialController controller, TrialData trialData, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        this.controller = controller;
        this.trialData = trialData;
        headerFont = context.getHeaderFont();
        labelFont = context.getLabelFont();
        uiFont = context.getUIFont();
        uiValueFont = context.getUiValueFont();
        uiLargeValueFont = context.getUiLargeValueFont();
        pixel = context.getPixel();
        status = new StatusIndicator(context, controller, x + w / 2f, y + 48, w - 30, 70);
    }

    private String getChargeText(int charge) {
        if (charge > 0) return "[POSITIVE]+" + charge;
        else if (charge == 0) return "" + charge;
        else return "[NEGATIVE]" + charge;
    }

    private String getResonanceText(int resonance) {
        if (trialData.requiredResonance == 0) return "" + resonance;
        else return "[RESONANCE]" + resonance + " / " + trialData.requiredResonance;
    }

    private float getBarWidth(int count) {
        return (w - 2f * BAR_PADDING
            - (count - 1) * BAR_GAP) / count;
    }

    private float getBarX(int index, float barw) {
        return x + BAR_PADDING + index * (barw + BAR_GAP);
    }

    private void renderRangeBand(SpriteBatch sb, float by, int count, int first, int last, Color color) {
        float barw = getBarWidth(count);
        float left = getBarX(first, barw);
        float right = getBarX(last, barw) + barw;
        float thickness = 2f;
        float height = 8f;
        float gap = 5f;
        float bottom = by + BAR_HEIGHT + gap;
        float top = bottom + height;

        sb.setColor(color);
        sb.draw(pixel, left, top - thickness, right - left, thickness);
        sb.draw(pixel, left, bottom, thickness, height);
        sb.draw(pixel, right - thickness, bottom, thickness, height);
    }

    private void renderCharge(SpriteBatch sb, float by) {
        int charge = controller.getCharge();
        int min = trialData.minCharge;
        int max = trialData.maxCharge;

        int count = LMA.CHARGE_COUNT;
        float barw = getBarWidth(count);

        for (int i = 0; i < count; i++) {
            int norm = i - LMA.MAX_CHARGE;

            boolean active = (norm < 0 && norm >= charge)
                || (norm > 0 && norm <= charge);

            Color color;

            if (norm == 0)
                color = Constants.INACTIVE;
            else if (active)
                color = Constants.CHARGE_COLORS[i];
            else
                color = Constants.UI3;

            sb.setColor(color);
            sb.draw(pixel, getBarX(i, barw), by,
                barw, BAR_HEIGHT);
        }

        boolean required = min > -LMA.MAX_CHARGE
            || max < LMA.MAX_CHARGE;

        if (required) {
            boolean satisfied = charge >= min && charge <= max;

            renderRangeBand(sb, by, count,
                min + LMA.MAX_CHARGE,
                max + LMA.MAX_CHARGE,
                satisfied ? Constants.ACCEPT : Constants.UI5);
        }

        sb.setColor(Color.WHITE);
    }

    private void renderResonance(SpriteBatch sb, float by) {
        int resonance = controller.getResonance();
        int required = trialData.requiredResonance;

        int count = LMA.MAX_RESONANCE;
        float barw = getBarWidth(count);

        for (int i = 0; i < count; i++) {
            sb.setColor(resonance > i ? Constants.RESONANCE : Constants.UI3);
            sb.draw(pixel, getBarX(i, barw), by, barw, BAR_HEIGHT);
        }

        if (required > 0) {
            renderRangeBand(sb, by, count, 0, required - 1, resonance >= required ? Constants.ACCEPT : Constants.UI5);
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        float top = y + h;

        sb.setColor(Color.WHITE);
        uiValueFont.setColor(Constants.UI5);
        uiLargeValueFont.setColor(Constants.UI5);
        headerFont.setColor(Constants.UI5);
        labelFont.setColor(Constants.UI5);
        uiFont.setColor(Constants.UI55);

        // crystal telemetry
        headerFont.draw(sb, "CRYSTAL TELEMETRY", x + PADDING, top -= 23);
        uiFont.draw(sb, "Charge", x + PADDING, top -= 60);
        uiLargeValueFont.draw(sb, getChargeText(controller.getCharge()), x, top + 10, w - 40, Align.right, false);
        renderCharge(sb, top -= 60);
        uiFont.draw(sb, "Resonance", x + PADDING, top -= 40);
        uiLargeValueFont.draw(sb, getResonanceText(controller.getResonance()), x, top + 10, w - 40, Align.right, false);
        renderResonance(sb, top -= 60);

        // section divider
        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 30, top -= 40, w - 60, 3);

        // protocol analysis
        int cycles = controller.getTrimmedLength();
        int instructions = controller.getInstructionCount();
        int cost = controller.getCost(cycles, instructions);
        headerFont.draw(sb, "PROGRAM ANALYSIS", x + PADDING, top -= 40);
        labelFont.draw(sb, "CURRENT", x, top -= 50, w - 140, Align.right, false);
        labelFont.draw(sb, "TARGET", x, top, w - 40, Align.right, false);
        uiValueFont.setColor(Constants.UI5);
        uiFont.draw(sb, "Cycles", x + PADDING, top -= 40);
        uiValueFont.setColor(Constants.UI6);
        uiValueFont.draw(sb, cycles + "", x, top + 4, w - 140, Align.right, false);
        uiValueFont.setColor(Constants.UI5);
        uiValueFont.draw(sb, trialData.targetCycles + "", x, top + 4, w - 40, Align.right, false);
        uiFont.draw(sb, "Instructions", x + PADDING, top -= 45);
        uiValueFont.setColor(Constants.UI6);
        uiValueFont.draw(sb, instructions + "", x, top + 4, w - 140, Align.right, false);
        uiValueFont.setColor(Constants.UI5);
        uiValueFont.draw(sb, trialData.targetInstructions + "", x, top + 4, w - 40, Align.right, false);
        uiFont.draw(sb, "Production Cost", x + PADDING, top -= 45);
        uiValueFont.setColor(Constants.UI6);
        uiValueFont.draw(sb, cost + "", x, top + 4, w - 140, Align.right, false);
        uiValueFont.setColor(Constants.UI5);
        uiValueFont.draw(sb, trialData.targetCost + "", x, top + 4, w - 40, Align.right, false);

        status.render(sb);
    }
}
