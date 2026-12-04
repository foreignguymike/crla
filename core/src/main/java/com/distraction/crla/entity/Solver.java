package com.distraction.crla.entity;

import com.badlogic.gdx.math.MathUtils;
import com.distraction.crla.entry.TrialData;

import java.util.List;

public class Solver {

    private final TrialData trialData;
    final List<Arm> arms;
    final int armCount;
    final int jointCount;

    final List<Node> nodes;

    final float[] jx;
    final float[] jy;
    final float[] rads;

    final int[] startDegs;
    final int[] deltaDegs;
    final float[] lengths;

    final int[] charges;
    final int[] resonances;
    final long[] overlaps;
    private int charge;
    private int resonance;
    private long previousOverlap;

    public int cycleCount;

    public int terminalSample = -1;
    public Node terminalNode = null;
    public TrialOutcome outcome = TrialOutcome.NONE;

    private final float crystalRadius;

    public Solver(TrialData trialData, List<Arm> arms, List<Node> nodes, float crystalRadius) {
        this.trialData = trialData;
        this.arms = arms;
        armCount = arms.size();
        jointCount = armCount + 1;

        this.nodes = nodes;
        if (nodes.size() > Long.SIZE) throw new IllegalArgumentException("64 nodes max (" + nodes.size() + ")");

        int samples = LMA.MAX_SAMPLES + 1;
        jx = new float[samples * jointCount];
        jy = new float[samples * jointCount];
        rads = new float[samples * armCount];

        startDegs = new int[armCount];
        deltaDegs = new int[armCount];
        lengths = new float[armCount];

        charges = new int[samples];
        resonances = new int[samples];
        overlaps = new long[samples];

        this.crystalRadius = crystalRadius;
    }

    private int calculateCycleCount(Instruction[][] queue) {
        for (int col = queue[0].length - 1; col >= 0; col--) {
            for (int arm = 0; arm < queue.length; arm++) {
                if (queue[arm][col] != Instruction.IDLE) return col + 1;
            }
        }
        return 0;
    }

    private void setTerminal(int sample, Node node, TrialOutcome outcome) {
        if (terminalSample != -1) return;
        terminalSample = sample;
        terminalNode = node;
        this.outcome = outcome;
    }

    public void calculate(Instruction[][] queue) {
        charge = 0;
        resonance = 0;
        previousOverlap = 0L;
        cycleCount = calculateCycleCount(queue);
        terminalSample = -1;
        terminalNode = null;
        outcome = TrialOutcome.NONE;

        for (int i = 0; i < armCount; i++) {
            Arm arm = arms.get(i);
            startDegs[i] = arm.deg;
            lengths[i] = arm.w;
        }

        calculateSample(0, 0f);

        int sample = 0;
        for (int cycle = 0; cycle < cycleCount; cycle++) {
            for (int i = 0; i < armCount; i++) deltaDegs[i] = getDeltaDeg(queue[i][cycle]);
            for (int s = 1; s <= LMA.SAMPLES_PER_CYCLE; s++) {
                float progress = 1f * s / LMA.SAMPLES_PER_CYCLE;
                sample++;
                calculateSample(sample, progress);
            }
            for (int i = 0; i < armCount; i++) startDegs[i] += deltaDegs[i];
        }
    }

    private void calculateSample(int sample, float progress) {
        float x = 0f;
        float y = 0f;
        float deg = 0f;

        int jointOffset = sample * jointCount;
        int armOffset = sample * armCount;

        for (int i = 0; i < armCount; i++) {
            deg += startDegs[i] + deltaDegs[i] * progress;

            jx[jointOffset + i] = x;
            jy[jointOffset + i] = y;
            rads[armOffset + i] = deg * MathUtils.degRad;

            x += MathUtils.cosDeg(deg) * lengths[i];
            y += MathUtils.sinDeg(deg) * lengths[i];
        }

        jx[jointOffset + armCount] = x;
        jy[jointOffset + armCount] = y;

        calculateCollisions(sample, x, y, crystalRadius);
    }

    private void calculateCollisions(int sample, float cx, float cy, float cr) {
        long currentOverlap = 0;
        for (int i = 0; i < nodes.size(); i++) {
            Node node = nodes.get(i);
            if (!node.overlaps(cx, cy, cr)) continue;
            long bit = 1L << i;
            currentOverlap |= bit;
            if ((previousOverlap & bit) != 0) continue;

            if (node.type == NodeType.POSITIVE) charge++;
            else if (node.type == NodeType.NEGATIVE) charge--;
            else if (node.type.isResonance() && node.type.resIndex == resonance) resonance++;
            else if (node.type == NodeType.DANGER) {
                setTerminal(sample, node, TrialOutcome.FAILURE);
            }
            else if (node.type == NodeType.EXIT) {
                if (meetsRequirements(charge, resonance)) {
                    setTerminal(sample, node, TrialOutcome.SUCCESS);
                }
            }
            charge = MathUtils.clamp(charge, -3, 3);
        }
        previousOverlap = currentOverlap;
        charges[sample] = charge;
        resonances[sample] = resonance;
        overlaps[sample] = currentOverlap;
    }

    // Debug search: use the exact gameplay sampling and collision code.
    // This Solver instance is private to the analyzer, never the preview LMA.
    void analyzeInitial() {
        for (int i = 0; i < armCount; i++) {
            startDegs[i] = arms.get(i).deg;
            lengths[i] = arms.get(i).w;
            deltaDegs[i] = 0;
        }
        seedAnalysis(0, 0, 0L);
        calculateSample(0, 0f);
    }

    void analyzeCycle(int[] angles, int charge, int resonance, long overlap,
                      Instruction[] instructions) {
        seedAnalysis(charge, resonance, overlap);
        for (int i = 0; i < armCount; i++) {
            startDegs[i] = angles[i];
            deltaDegs[i] = getDeltaDeg(instructions[i]);
        }
        for (int s = 1; s <= LMA.SAMPLES_PER_CYCLE; s++) {
            calculateSample(s, 1f * s / LMA.SAMPLES_PER_CYCLE);
            if (terminalSample != -1) break;
        }
    }

    private void seedAnalysis(int charge, int resonance, long overlap) {
        this.charge = charge;
        this.resonance = resonance;
        this.previousOverlap = overlap;
        terminalSample = -1;
        terminalNode = null;
        outcome = TrialOutcome.NONE;
    }

    private boolean meetsRequirements(int charge, int resonance) {
        return charge >= trialData.minCharge && charge <= trialData.maxCharge && resonance >= trialData.requiredResonance;
    }

    static int getDeltaDeg(Instruction instruction) {
        if (instruction == Instruction.CW90) return -90;
        if (instruction == Instruction.CCW90) return 90;
        return 0;
    }
}
