package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.distraction.crla.Context;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;

public class NewsPane extends LogEntryContentPane {
    public NewsPane(Context context, ProgressionManager manager, LogEntry entry) {
        super(context, manager, entry);
        manager.completeEntry(entry.id);
    }

    @Override
    public void render(SpriteBatch sb) {

    }
}
