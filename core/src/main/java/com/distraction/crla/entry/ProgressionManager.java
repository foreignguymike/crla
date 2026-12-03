package com.distraction.crla.entry;

import com.distraction.crla.entity.Instruction;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ProgressionManager {
    private final Map<String, TrialData> trialData;

    private final Set<String> completedEntries = new HashSet<>();
    private final Map<String, TrialResult> trialResults = new HashMap<>();
    private final Set<String> productionCycles = new HashSet<>();
    private final Set<String> productionInstructions = new HashSet<>();
    private final Set<String> productionEfficiency = new HashSet<>();

    private final Map<String, CorrespondenceHistory> correspondenceHistories = new HashMap<>();

    public ProgressionManager(Map<String, TrialData> trialData) {
        this.trialData = trialData;
    }

    public void loadResults(Map<String, TrialResult> trialResults) {
        this.trialResults.clear();
        this.trialResults.putAll(trialResults);
    }

    public TrialData getTrialData(String id) {
        return trialData.get(id);
    }

    public TrialResult getTrialResult(String id) {
        return trialResults.get(id);
    }

    public TrialProgram getProgram(String id, int slot) {
        TrialResult result = trialResults.get(id);
        return result == null ? null : result.programs[slot];
    }

    public void createProgram(String id, int slot) {
        TrialResult result = trialResults.get(id);
        if (result == null) {
            result = new TrialResult();
            trialResults.put(id, result);
        }
        if (result.programs[slot] == null) {
            result.programs[slot] = new TrialProgram(slot);
        }
    }

    public void saveProgram(String id, int slot, Instruction[][] queue, int cycles, int instructions, int cost) {
        TrialResult result = getTrialResult(id);
        if (result.programs[slot] == null) {
            result.programs[slot] = new TrialProgram(slot);
        }
        result.programs[slot].update(queue, cycles, instructions, cost);
    }

    public void completeProgram(String id, int slot) {
        TrialResult result = getTrialResult(id);
        if (result.programs[slot] == null) return;
        result.programs[slot].complete();
    }

    public boolean isCompleted(String id) {
        return completedEntries.contains(id) || trialResults.containsKey(id);
    }

    public void completeEntry(String id) {
        completedEntries.add(id);
    }

    public void completeTrial(String id, int cycles, int instructions, int cost) {
        TrialResult result = trialResults.get(id);
        if (result == null) {
            result = new TrialResult();
            trialResults.put(id, result);
        }
        result.update(cycles, instructions, cost);
    }

    public void addCorrespondenceHistory(String id, List<Boolean> b) {
        if (correspondenceHistories.containsKey(id)) return;
        correspondenceHistories.put(id, new CorrespondenceHistory(b));
    }

    public void updateCorrespondenceIndex(String id, int index) {
        if (!correspondenceHistories.containsKey(id)) return;
        correspondenceHistories.get(id).index = index;
    }

    public CorrespondenceHistory getCorrespondenceHistory(String id) {
        return correspondenceHistories.get(id);
    }

    public boolean isUnlocked(LogEntry entry) {
        for (Requirement r : entry.requirements) {
            if (!meetsRequirement(r)) return false;
        }
        return true;
    }

    public boolean hasDistinction(String id) {
        TrialResult result = trialResults.get(id);
        if (result == null) return false;
        TrialData data = trialData.get(id);
        if (data == null) return false;
        return result.hasDistinction(data);
    }

    public boolean isCertified(String id) {
        TrialResult result = trialResults.get(id);
        if (result == null) return false;
        TrialData data = trialData.get(id);
        if (data == null) return false;
        return result.isCertified(data);
    }

    public boolean meetsRequirement(Requirement req) {
        if (req.type == RequirementType.ENTRY_COMPLETED) return completedEntries.contains(req.id);
        if (req.type == RequirementType.TRIAL_PASSED) return isTrialPassed(req.id, trialData.get(req.id));
        if (req.type == RequirementType.PRODUCTION_CYCLES) return meetsCycleTarget(req.id, trialData.get(req.id));
        if (req.type == RequirementType.PRODUCTION_INSTRUCTIONS) return meetsInstructionTarget(req.id, trialData.get(req.id));
        if (req.type == RequirementType.PRODUCTION_COST) return meetsCostTarget(req.id, trialData.get(req.id));
        return false;
    }

    private boolean isTrialPassed(String id, TrialData data) {
        return data != null && trialResults.containsKey(id) && trialResults.get(id).getBestCycles() != 0;
    }

    private boolean meetsCycleTarget(String id, TrialData data) {
        TrialResult result = trialResults.get(id);
        return result != null && result.bestCycles <= data.targetCycles;
    }

    private boolean meetsInstructionTarget(String id, TrialData data) {
        TrialResult result = trialResults.get(id);
        return result != null && result.bestInstructions <= data.targetInstructions;
    }

    private boolean meetsCostTarget(String id, TrialData data) {
        TrialResult result = trialResults.get(id);
        return result != null && result.bestCost <= data.targetCost;
    }

}
