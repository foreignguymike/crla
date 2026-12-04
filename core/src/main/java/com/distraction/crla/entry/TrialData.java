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
    public Benchmarks benchmarks = new Benchmarks();

    public static class Benchmarks {
        public int searchedThrough;
        public boolean includeIdle;
        public Histogram cycles = new Histogram();
        public Histogram instructions = new Histogram();
        public Histogram cost = new Histogram();
    }

    public static class Histogram {
        public int min = -1;
        public int[] counts = new int[0];
    }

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
