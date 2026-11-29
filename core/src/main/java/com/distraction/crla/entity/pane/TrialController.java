package com.distraction.crla.entity.pane;

import com.distraction.crla.entity.Instruction;
import com.distraction.crla.entity.LMA;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.entry.TrialData;

import java.util.Arrays;

public class TrialController {

    public enum Mode {
        SIMULATION,
        EXECUTION,
        EXTRACTION,
        RESULTS
    }

    private final LMA lma;
    private final TrialData trialData;
    private final ProgressionManager manager;
    private final Instruction[][] queue;

    private Mode mode = Mode.SIMULATION;

    public TrialController(LMA lma, TrialData trialData, ProgressionManager manager) {
        this.lma = lma;
        this.trialData = trialData;
        this.manager = manager;
        queue = new Instruction[trialData.arms.length][LMA.MAX_CYCLES];
        for (Instruction[] row : queue) Arrays.fill(row, Instruction.IDLE);
        lma.calculate(queue);
    }

    public void reset() {
        lma.reset();
    }

    public int getArmCount() {
        return trialData.arms.length;
    }

    public int getTrimmedLength() {
        return lma.solver.cycleCount;
    }

    public int getInstructionCount() {
        int sum = 0;
        for (int col = queue[0].length - 1; col >= 0; col--) {
            for (int arm = 0; arm < queue.length; arm++) {
                if (queue[arm][col] != Instruction.IDLE) sum++;
            }
        }
        return sum;
    }

    public int getCost(int cycles, int instructions) {
        return 3 * cycles + instructions;
    }

    public void clear() {
        mode = Mode.SIMULATION;
        for (Instruction[] row : queue) Arrays.fill(row, Instruction.IDLE);
        lma.reset();
        lma.calculate(queue);
    }

    public void execute() {
        if (mode != Mode.SIMULATION) return;
        mode = Mode.EXECUTION;
        lma.jumpTo(0f);
        lma.play();
    }

    public void pause() {
        mode = Mode.SIMULATION;
        lma.pause();
    }

    public void stop() {
        mode = Mode.SIMULATION;
        lma.reset();
    }

    public void toggleExecution() {
        if (mode == Mode.EXECUTION) stop();
        else execute();
    }

    public void setInstruction(int arm, int cycle, Instruction instruction) {
//        if (mode != Mode.SIMULATION) return;
        pause();
        if (queue[arm][cycle] == instruction) return;
        queue[arm][cycle] = instruction;
        lma.onQueueChanged(queue, cycle);
    }

    public Instruction getInstruction(int arm, int cycle) {
        return queue[arm][cycle];
    }

    public int getCharge() {
        return lma.getCharge();
    }

    public int getResonance() {
        return lma.getResonance();
    }

    public Mode getMode() {
        return mode;
    }

    public boolean isExecuting() {
        return mode == Mode.EXECUTION;
    }

    public boolean isExtracting() {
        return mode == Mode.EXTRACTION;
    }

    public boolean canEdit() {
        return mode == Mode.SIMULATION;
    }

    public void update(float dt) {
        boolean playing = lma.isPlaying();
        lma.update(dt);
        if (playing && !lma.isPlaying()) onPlaybackFinished();
    }

    private void onPlaybackFinished() {
        if (mode == Mode.EXECUTION) mode = Mode.SIMULATION;
        if (lma.isSuccessful()) {
            mode = Mode.EXTRACTION;
            int cycles = (int) lma.getEndTime();
            int instructions = getInstructionCount();
            int cost = getCost(cycles, instructions);
            manager.completeTrial(trialData.id, cycles, instructions, cost);
        } else {
            mode = Mode.SIMULATION;
        }
    }
}
