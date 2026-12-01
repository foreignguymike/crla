package com.distraction.crla.entity.pane;

import com.distraction.crla.Context;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;

public class LogEntryContentPane extends Pane {

    protected ProgressionManager manager;
    public LogEntry entry;

    public LogEntryContentPane(Context context, ProgressionManager manager, LogEntry entry, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        this.manager = manager;
        this.entry = entry;
    }

}
