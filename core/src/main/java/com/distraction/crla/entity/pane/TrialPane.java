package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.Arm;
import com.distraction.crla.entity.Instruction;
import com.distraction.crla.entity.LMA;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.entity.Node;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.entry.TrialData;
import com.distraction.crla.entry.TrialResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

    private final NinePatch lmaPatch;
    private final LMA lma;

    private final OrthographicCamera previewCam;
    private final Matrix4 previousProjection = new Matrix4();

    public TrialPane(Context context, ProgressionManager manager, LogEntry entry, TrialCallback callback) {
        super(context, manager, entry);

        pixel = context.getPixel();
        smallLabelFont = context.getSmallLabelFont();
        titleFont = context.getUiValueFont();
        labelFont = context.getLabelFont();

        TrialData data = manager.getTrialData(entry.id);
        TrialResult result = manager.getTrialResult(entry.id);
        int cycles = result == null ? 0 : result.getBestCycles();
        int instructions = result == null ? 0 : result.getBestInstructions();
        int cost = result == null ? 0 : result.getBestCost();
        String[] titles = {"CYCLES", "INSTRUCTIONS", "COST"};
        int[] best = {cycles, instructions, cost};
        int[] targets = {data.targetCycles, data.targetInstructions, data.targetCost};
        TrialData.Histogram[] histograms = {data.benchmarks.cycles, data.benchmarks.instructions, data.benchmarks.cost};
        int pw = (int) (w - 60 - 40) / 3;
        productionTargets = new ProductionTargetItem[3];
        for (int i = 0; i < productionTargets.length; i++) {
            productionTargets[i] = new ProductionTargetItem(context, titles[i], best[i], targets[i], histograms[i].min, histograms[i].counts, x + 30 + 20 * i + pw * i + pw / 2f, y + h - 466, pw + 4, 74);
        }

        layout = new GlyphLayout(labelFont, data.briefing, Constants.UI55, w / 2f - 80, Align.left, true);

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

        TrialData trialData = context.getTrialData(entry);
        List<Arm> arms = new ArrayList<>();
        for (int i = 0; i < trialData.arms.length; i++) {
            TrialData.ArmData arm = trialData.arms[i];
            arms.add(new Arm(context, arm.type, Constants.ARM_COLORS[i], arm.deg));
        }
        List<Node> nodes = new ArrayList<>();
        for (int i = 0; i < trialData.nodes.length; i++) {
            TrialData.NodeData node = trialData.nodes[i];
            nodes.add(new Node(context, node.type, node.x, node.y));
        }
        lma = new LMA(context, arms, nodes, trialData);
        Instruction[][] queue = new Instruction[arms.size()][LMA.MAX_CYCLES];
        for (Instruction[] row : queue) Arrays.fill(row, Instruction.IDLE);
        lma.solver.calculate(queue);
        lmaPatch = new NinePatch(context, 8, 2, Constants.UI4, Constants.UI1, x + 3f * w / 4f - 30, y + h - 240, (int) w / 2, 240);
        previewCam = new OrthographicCamera(
            Constants.WIDTH, Constants.HEIGHT
        );
        initializePreviewCamera(arms, nodes);
    }

    private void initializePreviewCamera(List<Arm> arms, List<Node> nodes) {
        float minX = 0f;
        float minY = 0f;
        float maxX = 0f;
        float maxY = 0f;

        // Calculate initial arm configuration bounds.
        float jx = 0f;
        float jy = 0f;
        float deg = 0f;
        for (Arm arm : arms) {
            deg += arm.deg;
            jx += MathUtils.cosDeg(deg) * arm.w;
            jy += MathUtils.sinDeg(deg) * arm.w;
            minX = Math.min(minX, jx);
            minY = Math.min(minY, jy);
            maxX = Math.max(maxX, jx);
            maxY = Math.max(maxY, jy);
        }

        // Account for joints and crystal housing.
        float padding = 60f;
        minX -= padding;
        minY -= padding;
        maxX += padding;
        maxY += padding;

        // Include all nodes.
        for (Node node : nodes) {
            minX = Math.min(minX, node.x - node.w / 2f);
            minY = Math.min(minY, node.y - node.h / 2f);
            maxX = Math.max(maxX, node.x + node.w / 2f);
            maxY = Math.max(maxY, node.y + node.h / 2f);
        }

        // Padding inside the preview pane (UI units).
        float margin = 16f;
        float availableW = lmaPatch.w - margin * 2f;
        float availableH = lmaPatch.h - margin * 2f;
        float boundsW = maxX - minX;
        float boundsH = maxY - minY;
        previewCam.zoom = Math.max(boundsW / availableW, boundsH / availableH);

        float centerX = (minX + maxX) / 2f;
        float centerY = (minY + maxY) / 2f;
        float offsetX = (lmaPatch.x - previewCam.viewportWidth / 2f) * previewCam.zoom;
        float offsetY = (lmaPatch.y - previewCam.viewportHeight / 2f) * previewCam.zoom;
        previewCam.position.set(centerX - offsetX, centerY - offsetY, 0f);
        previewCam.update();
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        for (TrialProgramItem item : programs) item.onMouseMoved(mx, my);
        for (ProductionTargetItem item : productionTargets) item.onMouseMoved(mx, my);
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

        smallLabelFont.setColor(Constants.UI5);
        smallLabelFont.draw(sb, "EXPERIMENT BRIEFING", x + 30, top - 126);
        labelFont.draw(sb, layout, x + 30, top - 160);

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 30, top - 386, w - 60, 3);
        lmaPatch.render(sb);
        renderLMAPreview(sb);

        smallLabelFont.setColor(Constants.UI5);
        smallLabelFont.draw(sb, "PRODUCTION TARGETS", x + 30, top - 401);

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 30, top - 526, w - 60, 3);

        for (ProductionTargetItem item : productionTargets) item.render(sb);

        smallLabelFont.setColor(Constants.UI5);
        smallLabelFont.draw(sb, "OPERATIONAL PROGRAMS", x + 30, top - 552);

        for (TrialProgramItem item : programs) item.render(sb);

    }

    private void renderLMAPreview(SpriteBatch sb) {
        previousProjection.set(sb.getProjectionMatrix());
        sb.setProjectionMatrix(previewCam.combined);
        sb.setColor(Color.WHITE);
        lma.render(sb);
        sb.setProjectionMatrix(previousProjection);
        sb.setColor(Color.WHITE);
    }
}
