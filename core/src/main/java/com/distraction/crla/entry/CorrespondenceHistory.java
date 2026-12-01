package com.distraction.crla.entry;

import java.util.List;

public class CorrespondenceHistory {
    public int index;
    public final List<Boolean> choices;
    public CorrespondenceHistory(List<Boolean> choices) {
        this.choices = choices;
    }
}
