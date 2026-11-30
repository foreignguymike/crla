package com.distraction.crla.entity;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.utils.Utils;

public class Node extends Entity {

    final NodeType type;

    private final TextureRegion base;
    private final TextureRegion mask;
    private final TextureRegion mark;
    private final TextureRegion check;

    public Node(Context context, NodeType type, float x, float y) {
        this.type = type;
        base = context.getImage(type.baseFile);
        mask = context.getImage(type.maskFile);
        mark = context.getImage(type.markFile);
        check = context.getImage("check");
        this.x = x;
        this.y = y;
        w = h = type.nodeSize;
    }

    public boolean overlaps(float px, float py, float radius) {
        float dx = px - x;
        float dy = py - y;
        float r = type.getCollisionRadius() / 2f + radius;
        return dx * dx + dy * dy <= r * r;
    }

    private boolean isComplete(int resonance) {
        return type.isResonance() && resonance > type.resIndex;
    }

    private Color getColor(int resonance, boolean exitReady) {
        if (type.isResonance() && resonance != type.resIndex) return Constants.INACTIVE;
        if (type == NodeType.EXIT && !exitReady) return Constants.INACTIVE;
        return type.color;
    }

    public void render(SpriteBatch sb, int resonance, boolean exitReady) {
        sb.setColor(Color.WHITE);
        Utils.drawCentered(sb, base, x, y, w, h);

        sb.setColor(getColor(resonance, exitReady));
        Utils.drawCentered(sb, mask, x, y, w, h);
        Utils.drawCentered(sb, mark, x, y, type.markSize, type.markSize);

        sb.setColor(Color.WHITE);
        if (isComplete(resonance)) {
            float offset = w / 2f * 0.7f;
            Utils.drawCentered(sb, check, x + offset, y + offset, 40, 40);
        }
    }
}
