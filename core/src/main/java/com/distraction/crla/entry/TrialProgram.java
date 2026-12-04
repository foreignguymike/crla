package com.distraction.crla.entry;

import com.distraction.crla.entity.Instruction;

public class TrialProgram {
    public int slot;
    public Instruction[][] queue;
    public int cycles;
    public int instructions;
    public int cost;

    public boolean validated;

    public TrialProgram() {}

    public TrialProgram(int slot) {
        this.slot = slot;
        queue = null;
        cycles = 0;
        instructions = 0;
        cost = 0;
    }

    public void update(Instruction[][] queue, int cycles, int instructions, int cost) {
        this.queue = queue;
        this.cycles = cycles;
        this.instructions = instructions;
        this.cost = cost;
    }

    public void complete() {
        validated = true;
    }

    public boolean isValidated() {
        return validated;
    }
}
