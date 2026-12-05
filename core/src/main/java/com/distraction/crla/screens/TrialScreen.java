package com.distraction.crla.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.Arm;
import com.distraction.crla.entity.LMA;
import com.distraction.crla.entity.Node;
import com.distraction.crla.entity.pane.ControlPane;
import com.distraction.crla.entity.pane.InfoPane;
import com.distraction.crla.entity.pane.InstructionPane;
import com.distraction.crla.entity.pane.LMAPane;
import com.distraction.crla.entity.pane.Pane;
import com.distraction.crla.entity.pane.TrialController;
import com.distraction.crla.entity.pane.TrialHeaderPane;
import com.distraction.crla.entry.TrialData;

import java.util.ArrayList;
import java.util.List;

public class TrialScreen extends Screen {

    private static final float CAM_PADDING = 0f;
    private static final float ZOOM_STEP = 1.2f;

    private final Rectangle fieldBounds = new Rectangle();
    private final Rectangle scissors = new Rectangle();

    private final LMA lma;
    private final List<Pane> panes;

    private final List<Node> nodes;

    private boolean dragging;
    private final Vector2 pm = new Vector2();
    private final Rectangle panBounds = new Rectangle();
    private final float initialZoom;
    private final float maxZoom;

    private final TrialController controller;

    private final int programSlot;

    public TrialScreen(Context context, TrialData trialData, int programSlot) {
        super(context);
        this.programSlot = programSlot;

        ignoreInput = true;
        in = new Transition(context, Transition.Type.FLASH_IN, 0.5f, () -> ignoreInput = false);
        in.start();
        out = new Transition(context, Transition.Type.FLASH_OUT, 0.5f);

        List<Arm> arms = new ArrayList<>();
        for (int i = 0; i < trialData.arms.length; i++) {
            TrialData.ArmData arm = trialData.arms[i];
            arms.add(new Arm(context, arm.type, Constants.ARM_COLORS[i], arm.deg));
        }
        nodes = new ArrayList<>();
        for (int i = 0; i < trialData.nodes.length; i++) {
            TrialData.NodeData node = trialData.nodes[i];
            nodes.add(new Node(context, node.type, node.x, node.y));
        }

        lma = new LMA(context, arms, nodes, trialData);
        controller = new TrialController(lma, trialData, context.getManager(), programSlot);

        TrialHeaderPane trialHeaderPane = new TrialHeaderPane(context, trialData, (left) -> onBack(), -10, Constants.HEIGHT - 88, 2000, 100);
        LMAPane lmaPane = new LMAPane(context, trialData, lma, (left) -> resetCamera(), 18, 368, 1404, 604);
        InstructionPane instructionPane = new InstructionPane(context, controller, 12, 12, 1416, 336, arms.size(), trialData.version);
        ControlPane controlPane = new ControlPane(context, controller, 1442, 12, 462, 236);
        InfoPane infoPane = new InfoPane(context, controller, trialData, 1442, 262, 466, 716);
        panes = new ArrayList<>();
        panes.add(trialHeaderPane);
        panes.add(lmaPane);
//        panes.add(new Pane(context, 20, 270, 1400, 70)); // seek pane?
        panes.add(instructionPane);
        panes.add(infoPane);
        panes.add(controlPane);

        fieldBounds.set(lmaPane.x - 6, lmaPane.y - 6, lmaPane.w + 12, lmaPane.h + 12);
        calculatePanBounds(lma.getReach());
        resetCamera();
        float reach = lma.getReach();
        float diameter = (reach + 100f) * 2f;
        initialZoom = Math.max(1f, diameter / Math.min(fieldBounds.width, fieldBounds.height));
        maxZoom = Math.max(2f, initialZoom * 1.25f);
        initializeCamera();

        // for scroll
        Gdx.input.setInputProcessor(
            new InputAdapter() {
                @Override
                public boolean scrolled(float amountX, float amountY) {
                    if (ignoreInput) return false;
                    m.set(Gdx.input.getX(), Gdx.input.getY(), 0);
                    uiCam.unproject(m);
                    if (!fieldBounds.contains(m.x, m.y)) return false;
                    zoomCamera(m.x, m.y, amountY);
                    return true;
                }
            }
        );
    }

    private void initializeCamera() {
        float diameter = (lma.getReach() + 100f) * 2f;
        cam.zoom = Math.max(1f, Math.max(diameter / fieldBounds.width, diameter / fieldBounds.height));
        cam.position.set(-getCameraOffsetX(), -getCameraOffsetY(), 0f);
        cam.update();
    }

    private void onBack() {
        ignoreInput = true;
        out.setCallback(() -> context.sm.replace(new TerminalScreen(context)));
        out.start();
    }

    private void calculatePanBounds(float reach) {
        float minX = -reach;
        float minY = -reach;
        float maxX = reach;
        float maxY = reach;
        for (Node node : nodes) {
            minX = Math.min(minX, node.x - node.w / 2f);
            minY = Math.min(minY, node.y - node.w / 2f);
            maxX = Math.max(maxX, node.x + node.w / 2f);
            maxY = Math.max(maxY, node.y + node.w / 2f);
        }
        panBounds.set(
            minX - CAM_PADDING,
            minY - CAM_PADDING,
            maxX - minX + CAM_PADDING * 2,
            maxY - minY + CAM_PADDING * 2
        );
    }

    private void clampCamera() {
        float ox = getCameraOffsetX();
        float oy = getCameraOffsetY();
        cam.position.x = MathUtils.clamp(
            cam.position.x,
            panBounds.x - ox,
            panBounds.x + panBounds.width - ox
        );
        cam.position.y = MathUtils.clamp(
            cam.position.y,
            panBounds.y - oy,
            panBounds.y + panBounds.height - oy
        );
    }

    private void handleCameraDrag(float mx, float my) {
        boolean pressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        boolean justPressed = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (justPressed && fieldBounds.contains(mx, my)) {
            dragging = true;
            pm.set(mx, my);
        }
        if (!pressed) dragging = false;
        if (dragging) {
            float dx = mx - pm.x;
            float dy = my - pm.y;
            cam.translate(-dx * cam.zoom, -dy * cam.zoom);
            clampCamera();
            cam.update();
            pm.set(mx, my);
        }
    }

    private void zoomCamera(float mx, float my, float amount) {
        if (!fieldBounds.contains(mx, my)) return;
        float oldZoom = cam.zoom;
        float newZoom = MathUtils.clamp(
            oldZoom * (float) Math.pow(ZOOM_STEP, amount),
            1f, maxZoom
        );
        if (oldZoom == newZoom) return;
        float dx = mx - cam.viewportWidth / 2f;
        float dy = my - cam.viewportHeight / 2f;
        cam.position.x += dx * (oldZoom - newZoom);
        cam.position.y += dy * (oldZoom - newZoom);
        cam.zoom = newZoom;
        clampCamera();
        cam.update();
    }

    private float getCameraOffsetX() {
        return (fieldBounds.x + fieldBounds.width / 2f - cam.viewportWidth / 2f) * cam.zoom;
    }

    private float getCameraOffsetY() {
        return (fieldBounds.y + fieldBounds.height / 2f - cam.viewportHeight / 2f) * cam.zoom;
    }

    private void resetCamera() {
        cam.zoom = initialZoom;
        cam.position.set(
            -getCameraOffsetX(),
            -getCameraOffsetY(),
            0
        );
        cam.update();
    }

    @Override
    public void input() {
        if (ignoreInput) return;

        m.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        uiCam.unproject(m);

        handleCameraDrag(m.x, m.y);

        for (Pane pane : panes) {
            pane.onMouseMoved(m.x, m.y);
            pane.onMousePressed(Gdx.input.isButtonPressed(Input.Buttons.LEFT));
            pane.onMouseRightPressed(Gdx.input.isButtonPressed(Input.Buttons.RIGHT));
        }
    }

    @Override
    public void update(float dt) {
        in.update(dt);
        out.update(dt);

        controller.update(dt);
        for (Pane pane : panes) pane.update(dt);
    }

    @Override
    public void render() {
        sb.begin();

        sb.setProjectionMatrix(uiCam.combined);
        sb.setColor(Constants.TRIAL_BG);
        sb.draw(pixel, 0, 0, Constants.WIDTH, Constants.HEIGHT);

        renderUi();
        renderLMA();

        sb.setColor(Color.WHITE);
        sb.setProjectionMatrix(uiCam.combined);
        in.render(sb);
        out.render(sb);
        sb.end();
    }

    private void renderLMA() {
        sb.flush();
        ScissorStack.calculateScissors(uiCam, sb.getTransformMatrix(), fieldBounds, scissors);
        if (ScissorStack.pushScissors(scissors)) {
            sb.setProjectionMatrix(cam.combined);
            sb.setColor(Color.WHITE);
            lma.render(sb);
            sb.flush();
            ScissorStack.popScissors();
        }
    }

    private void renderUi() {
        sb.setProjectionMatrix(uiCam.combined);
        for (Pane pane : panes) pane.render(sb);
    }

}
