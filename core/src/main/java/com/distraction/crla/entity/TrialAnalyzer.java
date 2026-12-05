package com.distraction.crla.entity;

import com.badlogic.gdx.utils.TimeUtils;
import com.distraction.crla.entry.TrialData;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Exact, depth-layered enumeration of first-success programs without redundant
 * immediate backtracks, with merged prefixes.
 * No threads, rendering, progression writes or approximate state quantization. */
public final class TrialAnalyzer {
    public static final int MAX_TRANSITIONS = 1_000_000;
    public static final int MAX_STATES = 30_000;
    // Bound the additional history storage independently of geometric states.
    public static final int MAX_PREDECESSORS = 150_000;
    private static final BigInteger ZERO = BigInteger.ZERO;
    private static final BigInteger ONE = BigInteger.ONE;

    public static final class Row {
        public final BigInteger[] costs;
        public final BigInteger[] instructionCounts;
        public BigInteger total = ZERO;
        public int minCost = -1, minInstructions = -1;
        private Path cheapest;
        Row(int maxCost, int maxInstructions) {
            costs = new BigInteger[maxCost + 1];
            instructionCounts = new BigInteger[maxInstructions + 1];
        }
        public BigInteger atCost(int cost) {
            return cost < 0 || cost >= costs.length || costs[cost] == null ? ZERO : costs[cost];
        }
        public BigInteger atMost(int cost) {
            BigInteger count = ZERO;
            for (int c = 0; c <= cost && c < costs.length; c++) count = count.add(atCost(c));
            return count;
        }
    }

    private static final class State {
        final int[] angles;
        final int charge, resonance;
        final long overlap;
        final int hash;
        State(int[] angles, int charge, int resonance, long overlap) {
            this.angles = angles;
            this.charge = charge; this.resonance = resonance; this.overlap = overlap;
            hash = 31 * (31 * (31 * Arrays.hashCode(angles) + charge) + resonance)
                + (int)(overlap ^ (overlap >>> 32));
        }
        @Override public int hashCode() { return hash; }
        @Override public boolean equals(Object obj) {
            if (!(obj instanceof State)) return false;
            State s = (State)obj;
            return charge == s.charge && resonance == s.resonance && overlap == s.overlap
                && Arrays.equals(angles, s.angles);
        }
    }

    private static final class Action {
        final Instruction[] instructions;
        final int[] delta;
        final int count, cost;
        Action(Instruction[] instructions) {
            this.instructions = instructions.clone();
            delta = new int[instructions.length];
            int n = 0, c = 2;
            for (int i = 0; i < instructions.length; i++) {
                Instruction op = instructions[i];
                if (op == Instruction.IDLE) continue;
                if (op != Instruction.CW90 && op != Instruction.CCW90)
                    throw new IllegalArgumentException("Unsupported instruction: " + op);
                delta[i] = Solver.getDeltaDeg(op);
                n++; c += instructions.length - i;
            }
            count = n; cost = c;
        }
    }

    private static final class Path {
        final Path previous;
        final Action action;
        Path(Path previous, Action action) { this.previous = previous; this.action = action; }
    }

    private static class Bucket {
        final BigInteger[] counts;
        final BigInteger[] instructionCounts;
        int minCost = Integer.MAX_VALUE, minInstructions = Integer.MAX_VALUE;
        int maxCost;
        Path cheapest;
        Bucket(int maxCost, int maxInstructions) {
            counts = new BigInteger[maxCost + 1];
            instructionCounts = new BigInteger[maxInstructions + 1];
        }
    }

    // Keep aggregate histograms and split them by the immediately preceding
    // boundary state. A transition to that predecessor excludes only its bucket.
    // This preserves one Solver simulation per current state/action, not per path.
    private static final class FrontierBucket extends Bucket {
        final Map<State, Bucket> incoming = new HashMap<>();
        FrontierBucket(int maxCost, int maxInstructions) {
            super(maxCost, maxInstructions);
        }
    }

    private final Solver solver;
    private final int armCount, depthLimit, costPerCycleMax;
    private final List<Action> actions = new ArrayList<>();
    private final Row[] rows;
    private Map<State, FrontierBucket> frontier = new HashMap<>(), next = new HashMap<>();
    private Iterator<Map.Entry<State, FrontierBucket>> iterator;
    private Map.Entry<State, FrontierBucket> current;
    private int actionIndex, nextPredecessors;
    private int depth = 1, completedDepth = 0, transitions;
    private boolean running = true;
    private String status = "Calculating";
    private final long startTime = TimeUtils.millis();
    private long finishTime;

    public TrialAnalyzer(TrialData data, List<Arm> arms, List<Node> nodes,
                         float crystalRadius, int depthLimit, boolean includeIdle) {
        armCount = arms.size();
        this.depthLimit = Math.max(1, Math.min(depthLimit, LMA.MAX_CYCLES));
        int maxActive = data.version.simul < 0 ? armCount : Math.min(armCount, data.version.simul);
        costPerCycleMax = 2 + maxActive * (2 * armCount - maxActive + 1) / 2;
        rows = new Row[this.depthLimit + 1];
        for (int d = 0; d < rows.length; d++) rows[d] = new Row(d * costPerCycleMax, d * armCount);
        // The current game only supports +/-90 and IDLE. InstructionPane does not
        // currently consult allowedInstructions, so mirror its actual legal input.
        buildActions(new Instruction[armCount], 0, 0, maxActive, includeIdle);
        solver = new Solver(data, arms, nodes, crystalRadius);
        solver.analyzeInitial();
        if (solver.outcome == TrialOutcome.SUCCESS) {
            rows[0].total = ONE; rows[0].costs[0] = ONE; rows[0].instructionCounts[0] = ONE;
            rows[0].minCost = rows[0].minInstructions = 0;
            completedDepth = this.depthLimit; stop("Complete: exit reached at sample 0");
        } else if (solver.outcome == TrialOutcome.FAILURE) {
            completedDepth = this.depthLimit; stop("Complete: failure at sample 0");
        } else {
            int[] angles = new int[armCount];
            for (int i = 0; i < armCount; i++) angles[i] = arms.get(i).deg;
            FrontierBucket start = new FrontierBucket(0, 0);
            start.counts[0] = ONE; start.instructionCounts[0] = ONE; start.minCost = start.minInstructions = 0;
            frontier.put(new State(angles, solver.charges[0], solver.resonances[0], solver.overlaps[0]), start);
            iterator = frontier.entrySet().iterator();
        }
    }

    private void buildActions(Instruction[] ops, int i, int used, int max, boolean idle) {
        if (i == ops.length) {
            if (used != 0 || idle) actions.add(new Action(ops));
            return;
        }
        ops[i] = Instruction.IDLE; buildActions(ops, i + 1, used, max, idle);
        if (used < max) {
            ops[i] = Instruction.CW90; buildActions(ops, i + 1, used + 1, max, idle);
            ops[i] = Instruction.CCW90; buildActions(ops, i + 1, used + 1, max, idle);
        }
    }

    /** Call once per update. Time limit is soft, checked between transitions. */
    public void advance(long budgetNanos) {
        if (!running) return;
        long start = TimeUtils.nanoTime();
        do {
            if (current == null) {
                if (!iterator.hasNext()) {
                    completedDepth = depth;
                    if (depth == depthLimit || next.isEmpty()) {
                        completedDepth = depthLimit;
                        stop("Complete"); return;
                    }
                    frontier = next; next = new HashMap<>(); nextPredecessors = 0;
                    iterator = frontier.entrySet().iterator(); depth++;
                }
                current = iterator.next(); actionIndex = 0;
            }
            if (transitions >= MAX_TRANSITIONS || next.size() >= MAX_STATES) {
                stop("Safety limit reached; increase limits or reduce depth"); return;
            }
            if (nextPredecessors >= MAX_PREDECESSORS) {
                stop("Backtrack history limit reached; increase MAX_PREDECESSORS or reduce depth"); return;
            }
            process(current.getKey(), current.getValue(), actions.get(actionIndex++));
            transitions++;
            if (actionIndex == actions.size()) current = null;
        } while (TimeUtils.nanoTime() - start < budgetNanos);
    }

    private void process(State state, FrontierBucket source, Action action) {
        solver.analyzeCycle(state.angles, state.charge, state.resonance, state.overlap, action.instructions);
        if (solver.outcome == TrialOutcome.FAILURE) return;
        int cost = source.minCost + action.cost;
        int instructions = source.minInstructions + action.count;
        if (solver.outcome == TrialOutcome.SUCCESS) {
            Row row = rows[depth];
            shiftInstructions(source.instructionCounts, row.instructionCounts, action.count);
            for (int c = source.minCost; c <= source.maxCost; c++) {
                BigInteger count = source.counts[c];
                if (count == null) continue;
                int at = c + action.cost;
                row.costs[at] = add(row.costs[at], count);
                row.total = row.total.add(count);
            }
            if (row.minCost < 0 || cost < row.minCost) {
                row.minCost = cost; row.cheapest = new Path(source.cheapest, action);
            }
            if (row.minInstructions < 0 || instructions < row.minInstructions) row.minInstructions = instructions;
        } else if (depth < depthLimit) {
            int[] angles = state.angles.clone();
            // Keep unwrapped integer angles: identical to Solver's trig inputs,
            // including floating-point differences around grazing contacts.
            for (int i = 0; i < armCount; i++) angles[i] += action.delta[i];
            int end = LMA.SAMPLES_PER_CYCLE;
            State key = new State(angles, solver.charges[end], solver.resonances[end], solver.overlaps[end]);
            // The simulation must finish first: inverse motion can change charge,
            // resonance or overlap, or reach the exit before returning.
            Bucket excluded = source.incoming.get(key);
            if (excluded != null && source.incoming.size() == 1) return;

            // Find a cheapest surviving prefix for example reconstruction.
            // If the aggregate's cheapest path was excluded, choose another
            // incoming bucket. The histograms themselves are subtracted exactly.
            Bucket cheapest = source;
            if (excluded != null && source.cheapest == excluded.cheapest) {
                cheapest = null;
                for (Bucket candidate : source.incoming.values()) {
                    if (candidate == excluded) continue;
                    if (cheapest == null || candidate.minCost < cheapest.minCost) cheapest = candidate;
                }
            }
            Path path = new Path(cheapest.cheapest, action);
            int survivingCost = cheapest.minCost + action.cost;

            FrontierBucket target = next.get(key);
            if (target == null) {
                target = new FrontierBucket(depth * costPerCycleMax, depth * armCount);
                next.put(key, target);
            }
            Bucket incoming = target.incoming.get(state);
            if (incoming == null) {
                incoming = new Bucket(depth * costPerCycleMax, depth * armCount);
                target.incoming.put(state, incoming);
                nextPredecessors++;
            }
            mergeSurviving(source, excluded, target, incoming, action, path, survivingCost);
        }
    }

    private static BigInteger survivingCount(BigInteger count, BigInteger excluded) {
        if (count == null) return ZERO;
        return excluded == null ? count : count.subtract(excluded);
    }

    private static void mergeSurviving(Bucket source, Bucket excluded, Bucket target,
                                       Bucket incoming, Action action, Path path, int cost) {
        for (int c = source.minCost; c <= source.maxCost; c++) {
            BigInteger count = survivingCount(source.counts[c], excluded == null ? null : excluded.counts[c]);
            if (count.signum() == 0) continue;
            int at = c + action.cost;
            target.counts[at] = add(target.counts[at], count);
            incoming.counts[at] = add(incoming.counts[at], count);
            target.maxCost = Math.max(target.maxCost, at);
            incoming.maxCost = Math.max(incoming.maxCost, at);
        }
        for (int i = source.minInstructions; i < source.instructionCounts.length; i++) {
            BigInteger count = survivingCount(source.instructionCounts[i],
                excluded == null ? null : excluded.instructionCounts[i]);
            if (count.signum() == 0) continue;
            int at = i + action.count;
            target.instructionCounts[at] = add(target.instructionCounts[at], count);
            incoming.instructionCounts[at] = add(incoming.instructionCounts[at], count);
            target.minInstructions = Math.min(target.minInstructions, at);
            incoming.minInstructions = Math.min(incoming.minInstructions, at);
        }
        if (cost < target.minCost) { target.minCost = cost; target.cheapest = path; }
        if (cost < incoming.minCost) { incoming.minCost = cost; incoming.cheapest = path; }
    }

    private static void shiftInstructions(BigInteger[] source, BigInteger[] target, int shift) {
        for (int i = 0; i < source.length; i++)
            if (source[i] != null) target[i + shift] = add(target[i + shift], source[i]);
    }

    private static BigInteger add(BigInteger a, BigInteger b) { return a == null ? b : a.add(b); }
    private void stop(String reason) {
        running = false; status = reason; finishTime = TimeUtils.millis();
        frontier.clear(); next.clear(); iterator = null; current = null;
    }
    public void cancel() { if (running) stop("Cancelled; only completed rows are final"); }
    public boolean isRunning() { return running; }
    public String getStatus() { return status; }
    public int getCompletedDepth() { return completedDepth; }
    public int getDepthLimit() { return depthLimit; }
    public int getTransitions() { return transitions; }
    public int getActionCount() { return actions.size(); }
    public int getFrontierSize() { return frontier.size(); }
    public int getCurrentDepth() { return depth; }
    public float getSeconds() { return ((running ? TimeUtils.millis() : finishTime) - startTime) / 1000f; }
    /** Partial rows deliberately inaccessible. */
    public Row getRow(int d) { return d >= 0 && d <= completedDepth ? rows[d] : null; }
    public Instruction[][] cheapestQueue(int d) {
        Row row = getRow(d);
        if (row == null || row.minCost < 0) return null;
        Instruction[][] queue = new Instruction[armCount][LMA.MAX_CYCLES];
        for (Instruction[] r : queue) Arrays.fill(r, Instruction.IDLE);
        Path path = row.cheapest;
        for (int col = d - 1; col >= 0 && path != null; col--, path = path.previous) {
            for (int i = 0; i < armCount; i++) queue[i][col] = path.action.instructions[i];
        }
        return queue;
    }
}
