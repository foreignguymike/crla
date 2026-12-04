package com.distraction.crla.entry;

import java.util.HashMap;
import java.util.HashSet;

public class SaveData {
    int version = 1;

    public HashSet<String> completedEntries = new HashSet<>();
    public HashMap<String, TrialResult> trialResults = new HashMap<>();
    public HashMap<String, CorrespondenceHistory> correspondenceHistories = new HashMap<>();

    public int unlockedChapter;
    public int activeChapter = 0;
}
