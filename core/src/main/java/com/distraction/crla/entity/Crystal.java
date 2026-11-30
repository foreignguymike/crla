package com.distraction.crla.entity;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.utils.Utils;

public class Crystal extends Entity {

    private final TextureRegion crystal;
    private final TextureRegion container;
    private final TextureRegion glow;

    public Crystal(Context context) {
        crystal = context.getImage("crystal");
        container = context.getImage("container");
        glow = context.getImage("crystalglow");
        w = h = 100;
    }

    public void render(SpriteBatch sb, float x, float y, int charge, int resonance) {
        Color c = Constants.CHARGE_COLORS[charge + LMA.MAX_CHARGE];
        sb.setColor(c.r, c.g, c.b, Math.abs(charge) / 3f * 0.6f);
        Utils.drawCentered(sb, glow, x, y, w + 40, h + 40);

        sb.setColor(Color.WHITE);
        Utils.drawCentered(sb, container, x, y, w, h);

//        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
//        sb.setColor(c);
        sb.setColor(Color.WHITE);
        Utils.drawCentered(sb, crystal, x, y, w, h);
//        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }
}
