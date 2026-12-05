package com.distraction.crla.utils;

public class ChapterResult {
    public int numTrials;
    public int numTrialsCompleted;
    public int numTrialsCertified;
    public ChapterResult(int numTrials, int numTrialsCompleted, int numTrialsCertified) {
        this.numTrials = numTrials;
        this.numTrialsCompleted = numTrialsCompleted;
        this.numTrialsCertified = numTrialsCertified;
    }
}
