package com.distraction.crla.entity.pane;

public class ProgramAnalysis {
    public int cycles;
    public int instructions;
    public int cost;
    public ProgramAnalysis() {}
    public ProgramAnalysis(int cycles, int instructions, int cost) {
        this.cycles = cycles;
        this.instructions = instructions;
        this.cost = cost;
    }
}
