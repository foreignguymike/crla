package com.distraction.crla.entry;

import com.distraction.crla.entity.ArmType;
import com.distraction.crla.entity.Instruction;
import com.distraction.crla.entity.LMAType;
import com.distraction.crla.entity.NodeType;

public class TrialData {
    public String id;
    public String title;
    public LMAType version;
    public String briefing;
    public int targetCycles;
    public int targetInstructions;
    public int targetCost;
    public int minCharge;
    public int maxCharge;
    public int requiredResonance;
    public Instruction[] allowedInstructions;
    public int initialDeg;
    public ArmData[] arms;
    public NodeData[] nodes;

    public static class ArmData {
        public ArmType type;
        public int deg;
    }

    public static class NodeData {
        public NodeType type;
        public float x;
        public float y;
    }
}
