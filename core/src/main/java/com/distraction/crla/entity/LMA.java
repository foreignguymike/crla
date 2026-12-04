package com.distraction.crla.entity;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.TrialData;
import com.distraction.crla.utils.Utils;

import java.util.Arrays;
import java.util.List;

/**
 * Lattice Manipulation Apparatus
 */
public class LMA extends Entity {

    public static final int MAX_CYCLES = 10;
    public static final int SAMPLES_PER_CYCLE = 180;
    public static final int MAX_SAMPLES = MAX_CYCLES * SAMPLES_PER_CYCLE;
    public static final float RESET_INTERVAL = 0.35f;
    public static final int MIN_CHARGE = -3;
    public static final int MAX_CHARGE = 3;
    public static final int CHARGE_COUNT = 1 + MAX_CHARGE - MIN_CHARGE;

    private static final float PATH_SPACING = 36f;
    private static final float PATH_DOT_SIZE = 8f;

    private final TextureRegion root;

    public final Solver solver;
    private final List<Arm> arms;
    private final List<Node> nodes;
    private final TrialData trialData;

    private final Crystal crystal;

    public float t;
    private int speed = 1;
    private boolean playing;
    public boolean resetting;
    private float resetTime;

    private final float[] resetStartRads;
    private final float[] resetDeltaRads;
    private final TextureRegion dot;

    private boolean renderPath = true;

    public LMA(Context context, List<Arm> arms, List<Node> nodes, TrialData trialData) {
        root = context.getImage("root");
        crystal = new Crystal(context);

        this.arms = arms;
        this.nodes = nodes;
        solver = new Solver(trialData, arms, nodes, crystal.w / 2f);
        this.trialData = trialData;

        resetStartRads = new float[arms.size()];
        resetDeltaRads = new float[arms.size()];

        dot = context.getImage("dot");
    }

    public boolean isPlaying() {
        return playing;
    }

    public boolean isAtEnd() {
        return t >= solver.cycleCount;
    }

    public float getReach() {
        float sum = 0;
        for (Arm arm : arms) sum += arm.getReach();
        return sum;
    }

    public void onQueueChanged(Instruction[][] queue, int cycle) {
        pause();
        if (!resetting && cycle < t) {
            startReset();
            t = 0f;
        }
        solver.calculate(queue);
    }

    public void play() {
        playing = true;
    }

    public void reset() {
        pause();
        if (!resetting) {
            startReset();
            t = 0f;
        }
    }

    private void startReset() {
        float sample = t * SAMPLES_PER_CYCLE;
        int a = (int) sample;
        int b = Math.min(a + 1, MAX_SAMPLES);
        float alpha = sample - a;
        int count = arms.size();
        float previousRad = 0f;
        float previousInitialRad = 0f;
        for (int i = 0; i < count; i++) {
            float rad = MathUtils.lerp(
                solver.rads[a * count + i],
                solver.rads[b * count + i],
                alpha
            );
            float initialRad = solver.rads[i];
            float relativeRad = rad - previousRad;
            float initialRelativeRad = initialRad - previousInitialRad;
            resetStartRads[i] = relativeRad;
            resetDeltaRads[i] = shortestDelta(relativeRad, initialRelativeRad);
            previousRad = rad;
            previousInitialRad = initialRad;
        }
        resetting = true;
        resetTime = RESET_INTERVAL;
    }

    private float shortestDelta(float from, float to) {
        float delta = (to - from) % MathUtils.PI2;
        if (delta > MathUtils.PI) delta -= MathUtils.PI2;
        if (delta < -MathUtils.PI) delta += MathUtils.PI2;
        return delta;
    }

    public void calculate(Instruction[][] queue) {
        solver.calculate(queue);
    }

    public void togglePath() {
        renderPath = !renderPath;
    }

    public void togglePlay() {
        playing = !playing;
        if (playing) t = 0;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public void jumpTo(float t) {
        this.t = t;
        playing = false;
    }

    public void pause() {
        playing = false;
    }

    public int getCharge() {
        int sample = MathUtils.clamp(
            (int) (t * SAMPLES_PER_CYCLE),
            0,
            MAX_SAMPLES - 1
        );
        return solver.charges[sample];
    }

    public int getResonance() {
        int sample = MathUtils.clamp(
            (int) (t * SAMPLES_PER_CYCLE),
            0,
            MAX_SAMPLES - 1
        );
        return solver.resonances[sample];
    }

    public boolean hasSolution() {
        return solver.terminalSample >= 0 && solver.outcome == TrialOutcome.SUCCESS;
    }

    public boolean isSuccessful() {
        return hasSolution() && t >= getEndTime();
    }

    public TrialOutcome getOutcome() {
        if (t < getEndTime()) return TrialOutcome.NONE;
        return solver.outcome;
    }

    public float getEndTime() {
        if (solver.terminalSample >= 0) return solver.terminalSample / (float) SAMPLES_PER_CYCLE;
        return solver.cycleCount;
    }

    public void update(float dt) {
        if (resetting) {
            resetTime -= dt;
            if (resetTime <= 0f) {
                resetTime = 0f;
                resetting = false;
            }
            return;
        }

        if (playing) {
            t += dt * 1.5f * speed;
            float end = getEndTime();
            if (t >= end) {
                t = end;
                playing = false;
            }
        }
    }

    public void render(SpriteBatch sb) {
        int sample = MathUtils.clamp(
            (int) (t * SAMPLES_PER_CYCLE),
            0,
            MAX_SAMPLES - 1
        );
        renderNodes(sb, sample);
        if (renderPath) renderPath(sb, sample);
        if (resetting) renderReset(sb);
        else renderArms(sb);
    }

    private void renderNodes(SpriteBatch sb, int sample) {
        int charge = solver.charges[sample];
        int resonance = solver.resonances[sample];
        boolean exitReady = meetsRequirements(charge, resonance);
        for (Node node : nodes) node.render(sb, resonance, exitReady);
    }

    private boolean meetsRequirements(int charge, int resonance) {
        if (charge < trialData.minCharge || charge > trialData.maxCharge) return false;
        return resonance == trialData.requiredResonance;
    }

    private void renderReset(SpriteBatch sb) {
        sb.setColor(Color.WHITE);
        Utils.drawCentered(sb, root, 0, 0, 100, 100);
        float progress = 1f - resetTime / RESET_INTERVAL;
        progress = Interpolation.sine.apply(progress);
        float x = 0f;
        float y = 0f;
        float rad = 0f;
        for (int i = 0; i < arms.size(); i++) {
            Arm arm = arms.get(i);
            rad += resetStartRads[i] + resetDeltaRads[i] * progress;
            float len = arm.w;
            arm.render(sb, x, y, rad, len);
            x += MathUtils.cos(rad) * len;
            y += MathUtils.sin(rad) * len;
        }
        crystal.render(sb, x, y, 0, 0);
    }

    private void renderArms(SpriteBatch sb) {
        sb.setColor(Color.WHITE);
        Utils.drawCentered(sb, root, 0, 0, 100, 100);
        float sample = MathUtils.clamp(
            t * SAMPLES_PER_CYCLE,
            0,
            MAX_SAMPLES
        );
        int a = (int) sample;
        int b = Math.min(a + 1, MAX_SAMPLES - 1);
        int ja = a * solver.jointCount;
        int jb = b * solver.jointCount;
        int ra = a * solver.armCount;
        int rb = b * solver.armCount;
        float alpha = sample - a;
        int armCount = arms.size();
        for (int i = 0; i < armCount; i++) {
            float jx = MathUtils.lerp(solver.jx[ja + i], solver.jx[jb + i], alpha);
            float jy = MathUtils.lerp(solver.jy[ja + i], solver.jy[jb + i], alpha);
            float rad = MathUtils.lerp(solver.rads[ra + i], solver.rads[rb + i], alpha);
            float njx = MathUtils.lerp(solver.jx[ja + i + 1], solver.jx[jb + i + 1], alpha);
            float njy = MathUtils.lerp(solver.jy[ja + i + 1], solver.jy[jb + i + 1], alpha);
            float len = Vector2.dst(jx, jy, njx, njy);
            arms.get(i).render(sb, x + jx, y + jy, rad, len);
        }
        float cx = MathUtils.lerp(
            solver.jx[ja + armCount],
            solver.jx[jb + armCount],
            alpha
        );
        float cy = MathUtils.lerp(
            solver.jy[ja + armCount],
            solver.jy[jb + armCount],
            alpha
        );
        crystal.render(sb, cx, cy, solver.charges[a], solver.resonances[a]);
    }

    private void renderPath(SpriteBatch sb, int sample) {
        int jointCount = arms.size() + 1;

        float px = solver.jx[jointCount - 1];
        float py = solver.jy[jointCount - 1];

        float remaining = PATH_SPACING;

        sb.setColor(Constants.UI5);
        for (int i = 1; i <= sample; i++) {
            int index = i * jointCount + jointCount - 1;
            float x = solver.jx[index];
            float y = solver.jy[index];
            float dx = x - px;
            float dy = y - py;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);
            while (dist >= remaining) {
                float t = remaining / dist;
                px += (x - px) * t;
                py += (y - py) * t;
                sb.draw(dot, px - PATH_DOT_SIZE / 2, py - PATH_DOT_SIZE / 2, PATH_DOT_SIZE, PATH_DOT_SIZE);
                dist -= remaining;
                remaining = PATH_SPACING;
            }
            remaining -= dist;
            px = x;
            py = y;
        }
    }
}
