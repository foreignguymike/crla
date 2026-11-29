package com.distraction.crla.entity;

import com.badlogic.gdx.graphics.Color;
import com.distraction.crla.Constants;

public enum NodeType {
    POSITIVE("node", "nodemask", "plus", Constants.POSITIVE, 100f, 40f),
    NEGATIVE("node", "nodemask", "minus", Constants.NEGATIVE, 100f, 40f),

    RES1("node", "nodemask", "res1", Constants.RESONANCE, 100f, 70f, 0),
    RES2("node", "nodemask", "res2", Constants.RESONANCE, 100f, 70f, 1),
    RES3("node", "nodemask", "res3", Constants.RESONANCE, 100f, 70f, 2),

    EXIT("exitnode", "exitmask", "exit", Constants.ACCEPT, 150f, 70f);

    final String baseFile;
    final String maskFile;
    final String markFile;

    final Color color;
    final float nodeSize;
    final float markSize;
    final int resIndex;

    NodeType(String baseFile, String maskFile, String markFile, Color color, float nodeSize, float markSize) {
        this(baseFile, maskFile, markFile, color, nodeSize, markSize, -1);
    }

    NodeType(String baseFile, String maskFile, String markFile, Color color, float nodeSize,float markSize, int resIndex) {
        this.baseFile = baseFile;
        this.maskFile = maskFile;
        this.markFile = markFile;
        this.color = color;
        this.nodeSize = nodeSize;
        this.markSize = markSize;
        this.resIndex = resIndex;
    }

    public boolean isResonance() {
        return resIndex >= 0;
    }
}
