package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.Instruction;
import com.distraction.crla.entity.LMA;
import com.distraction.crla.entity.LMAType;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.utils.Utils;

import java.util.Locale;

public class InstructionPane extends Pane {

    private static final int ARM_GAP = 56;
    private static final int CELL_WIDTH = 120;
    public static final int CURSOR_START = 205;
    public static final int TOTAL_BAR_LENGTH = 1190;

    private final TextureRegion pixel;

    private final TrialController controller;

    private final TextureRegion armQueueBar;
    private final int armCount;
    private final NinePatch placeholder;

    private final BitmapFont headerFont;
    private final BitmapFont uiFont;
    private final BitmapFont labelFont;

    private final InstructionButton[][] buttons;

    private final float[] ys;

    private final String[] armNames;
    private final String[] cycleCounts;

    private final int maxSimultaneous;
    private float cursor = CURSOR_START;

    public InstructionPane(Context context, TrialController controller, float x, float y, int w, int h, int armCount, LMAType version) {
        super(context, x, y, w, h);
        this.controller = controller;
        headerFont = context.getHeaderFont();
        uiFont = context.getUIFont();
        labelFont = context.getLabelFont();
        armQueueBar = context.getImage("armqueuebar");
        pixel = context.getPixel();

        this.armCount = armCount;
        placeholder = new NinePatch(
            context,
            8, 2,
            Constants.UI3,
            Constants.UI2,
            x + 788, 0, 1188, 44
        );

        maxSimultaneous = version.simul;

        ys = new float[4];
        for (int i = 0; i < ys.length; i++) ys[i] = y + h - 114 - i * ARM_GAP;

        buttons = new InstructionButton[4][LMA.MAX_CYCLES];
        for (int row = 0; row < buttons.length; row++) {
            boolean enabled = row < armCount;
            for (int col = 0; col < buttons[0].length; col++) {
                final int r = row;
                final int c = col;
                buttons[row][col] = new InstructionButton(
                    context,
                    row,
                    (left) -> {
                        if (left) buttons[r][c].cycleInstruction();
                        else buttons[r][c].removeInstruction();
                        controller.setInstruction(r, c, buttons[r][c].getInstruction());
                        controller.saveProgram();
                    },
                    x + 248 + col * CELL_WIDTH,
                    ys[0] - 5 - row * ARM_GAP - 8,
                    CELL_WIDTH - 8,
                    48
                );
                buttons[row][col].enabled = enabled;
            }
        }

        armNames = new String[4];
        for (int i = 0; i < armNames.length; i++) {
            armNames[i] = "Arm " + (i + 1);
        }
        cycleCounts = new String[buttons[0].length];
        for (int i = 0; i < cycleCounts.length; i++) {
            int s = i + 1;
            if (s == 10) cycleCounts[i] = "10";
            else cycleCounts[i] = "0" + s;
        }
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        for (int row = 0; row < buttons.length; row++) {
            for (int col = 0; col < buttons[0].length; col++) {
                InstructionButton b = buttons[row][col];
                if (!b.isLocked()) b.onMouseMoved(mx, my);
            }
        }
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        boolean press = false;
        for (int row = 0; row < buttons.length; row++) {
            for (int col = 0; col < buttons[0].length; col++) {
                press |= buttons[row][col].onMousePressed(pressed);
            }
        }
        return press;
    }

    @Override
    public boolean onMouseRightPressed(boolean pressed) {
        boolean press = false;
        for (int row = 0; row < buttons.length; row++) {
            for (int col = 0; col < buttons[0].length; col++) {
                press |= buttons[row][col].onMouseRightPressed(pressed);
            }
        }
        return press;
    }

    @Override
    public void update(float dt) {
        cursor = CURSOR_START + TOTAL_BAR_LENGTH * controller.getTime() / 10f;
        if (maxSimultaneous != -1) {
            for (int col = 0; col < buttons[0].length; col++) {
                int instructionCount = 0;
                for (int row = 0; row < armCount; row++) {
                    if (buttons[row][col].getInstruction() != Instruction.IDLE) instructionCount++;
                }
                for (int row = 0; row < armCount; row++) {
                    InstructionButton b = buttons[row][col];
                    b.setLocked(instructionCount == maxSimultaneous && b.getInstruction() == Instruction.IDLE);
                }
            }
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        headerFont.setColor(Constants.UI5);
        headerFont.draw(sb, "INSTRUCTION QUEUE", x + 28, y + h - 23);
        labelFont.setColor(Constants.UI5);
        labelFont.draw(sb, "2 Cost / Cycle", x - 20, y + h - 23, w, Align.right, false);

        int length = controller.getTrimmedLength();
        for (int i = 0; i < cycleCounts.length; i++) {
            if (i >= length) {
                sb.setColor(Constants.UI3);
                labelFont.setColor(Constants.UI3);
            } else {
                sb.setColor(Constants.UI5);
                labelFont.setColor(Constants.UI5);
            }
            labelFont.draw(sb, cycleCounts[i], x + 238 + i * CELL_WIDTH, ys[0] + 48);
            sb.draw(pixel, x + 193 + i * CELL_WIDTH, ys[0] + 22, CELL_WIDTH - 10, 4);
        }
        sb.setColor(Constants.POSITIVE);
        sb.draw(pixel, cursor - 1, y + h - 95, 3, 10);

        for (int arm = 0; arm < buttons.length; arm++) {
            float ax = x + 24;
            float ay = ys[arm];
            if (arm < armCount) {
                uiFont.setColor(Constants.ARM_COLORS[arm]);
                uiFont.draw(sb, armNames[arm], ax + 30, ay + 6);
                labelFont.setColor(Constants.UI5);
                labelFont.draw(sb, (armCount - arm) + " Cost / Op", ax + 30, ay - 16);
                sb.setColor(Constants.ARM_COLORS[arm]);
                Utils.drawCentered(sb, armQueueBar, ax, ay - 12, 5, 30);
                for (int col = 0; col < buttons[0].length; col++) {
                    buttons[arm][col].setInstruction(controller.getInstruction(arm, col));
                    buttons[arm][col].render(sb);
                }
            } else {
                placeholder.y = ys[arm] - 13;
                placeholder.render(sb);
            }
        }
    }
}
