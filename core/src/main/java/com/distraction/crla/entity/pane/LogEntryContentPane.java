package com.distraction.crla.entity.pane;

import com.distraction.crla.Context;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;

public class LogEntryContentPane extends Pane {

    protected ProgressionManager manager;
    public LogEntry entry;

    public LogEntryContentPane(Context context, ProgressionManager manager, LogEntry entry) {
        super(context, 695, 160, 940, 760);
        this.manager = manager;
        this.entry = entry;
    }

}
