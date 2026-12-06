package com.distraction.crla.entry;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;
import com.distraction.crla.Context;
import com.distraction.crla.entity.Instruction;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ProgressionManager {

    private final Preferences prefs = Gdx.app.getPreferences("critical_lattice");
    private final Json json = new Json();

    private final Context context;
    private final Map<String, TrialData> trialData;

    private final Set<String> completedEntries = new HashSet<>();
    private final Map<String, TrialResult> trialResults = new HashMap<>();
    private final Map<String, CorrespondenceHistory> correspondenceHistories = new HashMap<>();

    public ProgressionManager(Context context, Map<String, TrialData> trialData) {
        this.context = context;
        this.trialData = trialData;
    }

    public void clearSave() {
        prefs.clear();
        prefs.flush();
    }

    public void load() {
        if (!prefs.contains("save")) return;
        SaveData data = json.fromJson(SaveData.class, prefs.getString("save"));
        completedEntries.clear();
        completedEntries.addAll(data.completedEntries);
        trialResults.clear();
        trialResults.putAll(data.trialResults);
        correspondenceHistories.clear();
        correspondenceHistories.putAll(data.correspondenceHistories);
        context.unlockedChapter = data.unlockedChapter;
        context.activeChapter = data.unlockedChapter;
    }

    public void save() {
        SaveData data = new SaveData();
        data.completedEntries.addAll(completedEntries);
        data.trialResults.putAll(trialResults);
        data.correspondenceHistories.putAll(correspondenceHistories);
        data.unlockedChapter = context.unlockedChapter;
        data.activeChapter = context.activeChapter;
//        System.out.println("SAVING: " + json.toJson(data));
        prefs.putString("save", json.toJson(data));
        prefs.flush();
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
        return completedEntries.contains(id) || isTrialPassed(id, trialData.get(id));
    }

    public void uncomplete(String id) {
        System.out.println("uncomplete: " + id);
        completedEntries.remove(id);
        save();
    }

    public void completeEntry(String id) {
        if (!completedEntries.contains(id)) {
            completedEntries.add(id);
            save();
        }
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
        if (req.type == RequirementType.AND) {
            for (Requirement r : req.requirements) if (!meetsRequirement(r)) return false;
            return true;
        }
        if (req.type == RequirementType.OR) {
            for (Requirement r : req.requirements) if (meetsRequirement(r)) return true;
            return false;
        }
        if (req.type == RequirementType.AT_LEAST) {
            int count = 0;
            for (Requirement r : req.requirements) if (meetsRequirement(r)) count++;
            return count >= req.count;
        }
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
