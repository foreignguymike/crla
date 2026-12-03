package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.TrialProgram;
import com.distraction.crla.utils.MouseCallback;
import com.distraction.crla.utils.Utils;

public class TrialProgramItem extends Button {

    private TrialProgram program;

    private final BitmapFont labelFont;
    private final BitmapFont smallLabelFont;
    private final TextureRegion check;

    private final GlyphLayout layout;

    public TrialProgramItem(Context context, MouseCallback callback, TrialProgram program, float x, float y, int w, int h) {
        super(context, callback, ColorData.PROGRAM_NULL, x, y, w, h);
        setProgram(program);
        labelFont = context.getLabelFont();
        smallLabelFont = context.getSmallLabelFont();
        check = context.getImage("iconcheck");

        if (program == null) {
            layout = null;
        } else {
            String info = program.cycles + " CYC / " + program.instructions + " INS / " + program.cost + " COST";
            layout = new GlyphLayout(smallLabelFont, info, Constants.UI5, w, Align.right, false);
        }

    }

    public void setProgram(TrialProgram program) {
        this.program = program;
        if (program == null) {
            patch.setDash(12, 8);
            colorData = ColorData.PROGRAM_NULL;
        } else {
            patch.setDash(0, 0);
            colorData = ColorData.PROGRAM;
        }
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        super.onMouseMoved(mx, my);
    }

    public void render(SpriteBatch sb) {
        super.render(sb);
        if (program == null) renderNull(sb);
        else renderProgram(sb);
    }

    private void renderNull(SpriteBatch sb) {
        labelFont.setColor(Constants.UI5);
        labelFont.draw(sb, "+ Create Program", x - w / 2f, y + 6, w, Align.center, false);
    }

    private void renderProgram(SpriteBatch sb) {
        labelFont.setColor(Constants.UI6);
        labelFont.draw(sb, "Program 0" + (program.slot + 1), x - w / 2f + 16, y + 20);
        if (program.isValidated()) {
            sb.setColor(Constants.ACCEPT);
            Utils.drawCentered(sb, check, x - w / 2f + 20, y - 12, 30, 30);
            smallLabelFont.setColor(Constants.ACCEPT);
            smallLabelFont.draw(sb, "Validated", x - w / 2f + 30, y - 6);
        } else {
            smallLabelFont.setColor(Constants.UI4);
            smallLabelFont.draw(sb, "Not Validated", x - w / 2f + 16, y - 6);
        }
        smallLabelFont.draw(sb, layout, x - w / 2f - 10, y - 10);
    }
}
