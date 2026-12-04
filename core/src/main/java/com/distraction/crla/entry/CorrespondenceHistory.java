package com.distraction.crla.entry;

import java.util.ArrayList;
import java.util.List;

public class CorrespondenceHistory {
    public int index;
    public List<Boolean> choices = new ArrayList<>();
    public CorrespondenceHistory() {}
    public CorrespondenceHistory(List<Boolean> choices) {
        this.choices = choices;
    }
}
