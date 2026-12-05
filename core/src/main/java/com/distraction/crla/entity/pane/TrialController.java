package com.distraction.crla.entity.pane;

import com.distraction.crla.entity.Instruction;
import com.distraction.crla.entity.LMA;
import com.distraction.crla.entity.TrialOutcome;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.entry.TrialData;
import com.distraction.crla.entry.TrialProgram;

import java.util.Arrays;

public class TrialController {

    private static final float SAVE_INTERVAL = 3;

    public enum Mode {
        SIMULATION,
        PREPARING,
        EXECUTION,
        EXTRACTION,
        FAILURE
    }

    private final LMA lma;
    private final TrialData trialData;
    private final ProgressionManager manager;
    private final Instruction[][] queue;
    private final int programSlot;

    private float saveTime = -1;

    private Mode mode = Mode.SIMULATION;
    public boolean dirty;

    public TrialController(LMA lma, TrialData trialData, ProgressionManager manager, int programSlot) {
        this.lma = lma;
        this.trialData = trialData;
        this.manager = manager;
        this.programSlot = programSlot;
        TrialProgram program = manager.getProgram(trialData.id, programSlot);
        Instruction[][] queue = program == null ? null : program.queue;
        if (queue == null) {
            this.queue = new Instruction[trialData.arms.length][LMA.MAX_CYCLES];
            for (Instruction[] row : this.queue) Arrays.fill(row, Instruction.IDLE);
        } else {
            this.queue = new Instruction[queue.length][];
            for (int i = 0; i < queue.length; i++) this.queue[i] = Arrays.copyOf(queue[i], queue[i].length);
        }
        lma.calculate(this.queue);
    }

    public void reset() {
        mode = Mode.SIMULATION;
        lma.reset();
    }

    public void saveProgram() {
        ProgramAnalysis analysis = calculateProgramAnalysis();
        manager.saveProgram(trialData.id, programSlot, queue,analysis.cycles, analysis.instructions, analysis.cost);
        scheduleSave();
    }

    private void scheduleSave() {
        saveTime = SAVE_INTERVAL;
    }

    public int getArmCount() {
        return trialData.arms.length;
    }

    public int getTrimmedLength() {
        return lma.solver.cycleCount;
    }

    public int getInstructionCount(int arm) {
        int sum = 0;
        for (int col = queue[0].length - 1; col >= 0; col--) {
            if (queue[arm][col] != Instruction.IDLE) sum++;
        }
        return sum;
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

    public void clear() {
        mode = Mode.SIMULATION;
        for (Instruction[] row : queue) Arrays.fill(row, Instruction.IDLE);
        lma.reset();
        lma.calculate(queue);
    }

    public void execute() {
        if (isExecuting()) return;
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
        else prepareExecution();
    }

    private void prepareExecution() {
        lma.pause();
        if (lma.t > 0f && lma.t < getTrimmedLength()) {
            mode = Mode.EXECUTION;
            lma.play();
            return;
        }
        if (lma.t > 0f || lma.resetting) {
            mode = Mode.PREPARING;
            if (!lma.resetting) lma.reset();
        } else {
            execute();
        }
    }

    public float getTime() {
        return lma.t;
    }

    public void setInstruction(int arm, int cycle, Instruction instruction) {
        pause();
        if (queue[arm][cycle] == instruction) return;
        dirty = true;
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

    public boolean isExecuting() {
        return mode == Mode.EXECUTION || mode == Mode.PREPARING;
    }

    public boolean isExtracting() {
        return mode == Mode.EXTRACTION;
    }

    public boolean isFailure() {
        return mode == Mode.FAILURE;
    }

    public void update(float dt) {
        boolean playing = lma.isPlaying();
        lma.update(dt);
        if (mode == Mode.PREPARING) {
            if (!lma.resetting) {
                mode = Mode.SIMULATION;
                execute();
            }
        } else if (mode == Mode.EXECUTION) {
            if (playing && !lma.isPlaying()) onPlaybackFinished();
        }

        saveTime -= dt;
        if (saveTime < 0 && saveTime + dt > 0) {
            save();
        }
    }

    private void save() {
        if (dirty) {
            dirty = false;
            manager.save();
            saveTime = -1;
        }
    }

    private void onPlaybackFinished() {
        if (mode == Mode.EXECUTION) mode = Mode.SIMULATION;
        TrialOutcome outcome = lma.getOutcome();
        if (outcome == TrialOutcome.SUCCESS) {
            mode = Mode.EXTRACTION;
            // animate extraction here
            ProgramAnalysis analysis = calculateProgramAnalysis();
            manager.completeTrial(trialData.id, analysis.cycles, analysis.instructions, analysis.cost);
            manager.completeProgram(trialData.id, programSlot);
            save();
        } else if (outcome == TrialOutcome.FAILURE) {
            mode = Mode.FAILURE;
            // animation failure here
        } else {
            mode = Mode.SIMULATION;
        }
    }

    private ProgramAnalysis calculateProgramAnalysis() {
        ProgramAnalysis analysis = new ProgramAnalysis();
        calculateProgramAnalysis(analysis);
        return analysis;
    }

    public void calculateProgramAnalysis(ProgramAnalysis analysis) {
        int cycles = getTrimmedLength();
        int instructions = 0;
        int cost = 2 * cycles;
        for (int arm = 0; arm < queue.length; arm++) {
            int i = getInstructionCount(arm);
            instructions += i;
            cost += i * (queue.length - arm);
        }
        analysis.cycles = cycles;
        analysis.instructions = instructions;
        analysis.cost = cost;
    }
}
