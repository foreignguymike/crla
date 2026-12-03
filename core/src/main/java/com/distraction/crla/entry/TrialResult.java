package com.distraction.crla.entry;

public class TrialResult {
    public int bestCycles = Integer.MAX_VALUE;
    public int bestInstructions = Integer.MAX_VALUE;
    public int bestCost = Integer.MAX_VALUE;
    public boolean validated;

    public TrialProgram[] programs = new TrialProgram[4];

    public void update(int cycles, int instructions, int cost) {
        bestCycles = Math.min(bestCycles, cycles);
        bestInstructions = Math.min(bestInstructions, instructions);
        bestCost = Math.min(bestCost, cost);
    }

    public boolean isCertified(TrialData data) {
        return bestCost <= data.targetCost;
    }

    public boolean hasDistinction(TrialData data) {
        return bestCycles <= data.targetCycles
            && bestInstructions <= data.targetInstructions
            && bestCost <= data.targetCost;
    }

    public int getBestCycles() {
        return bestCycles == Integer.MAX_VALUE ? 0 : bestCycles;
    }

    public int getBestInstructions() {
        return bestInstructions == Integer.MAX_VALUE ? 0 : bestInstructions;
    }

    public int getBestCost() {
        return bestCost == Integer.MAX_VALUE ? 0 : bestCost;
    }
}
