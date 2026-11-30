package com.distraction.crla.entity;

import com.badlogic.gdx.graphics.Color;
import com.distraction.crla.Constants;

public enum NodeType {
    POSITIVE("node", "nodemask", "plus", Constants.POSITIVE, 100f, 40f, 0f, -1),
    NEGATIVE("node", "nodemask", "minus", Constants.NEGATIVE, 100f, 40f, 0f, -1),

    RES1("node", "nodemask", "res1", Constants.RESONANCE, 100f, 70f, 0f, 0),
    RES2("node", "nodemask", "res2", Constants.RESONANCE, 100f, 70f, 0f, 1),
    RES3("node", "nodemask", "res3", Constants.RESONANCE, 100f, 70f, 0f, 2),

    DANGER("dangernode", "dangermask", "danger", Constants.DANGER, 100f, 200f, -10f, -20),

    EXIT("exitnode", "exitmask", "exit", Constants.ACCEPT, 150f, 70f, -25f, -20);

    final String baseFile;
    final String maskFile;
    final String markFile;

    final Color color;
    final float nodeSize;
    final float markSize;
    final float collisionPadding;
    final int resIndex;

    NodeType(String baseFile, String maskFile,
             String markFile, Color color,
             float nodeSize, float markSize,
             float collisionPadding, int resIndex) {
        this.baseFile = baseFile;
        this.maskFile = maskFile;
        this.markFile = markFile;
        this.color = color;
        this.nodeSize = nodeSize;
        this.markSize = markSize;
        this.collisionPadding = collisionPadding;
        this.resIndex = resIndex;
    }

    public boolean isResonance() {
        return resIndex >= 0;
    }

    public float getCollisionRadius() {
        return nodeSize / 2f + collisionPadding;
    }
}
