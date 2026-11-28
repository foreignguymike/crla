package com.distraction.crla.entry;

public class TrialResult {
    public int bestCycles = Integer.MAX_VALUE;
    public int bestInstructions = Integer.MAX_VALUE;
    public int bestCost = 0;

    public void update(int cycles, int instructions, int cost) {
        bestCycles = Math.min(bestCycles, cycles);
        bestInstructions = Math.min(bestInstructions, instructions);
        bestCost = Math.min(bestCost, cost);
    }
}
