package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.distraction.crla.Context;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.utils.LogEntryCallback;

import java.util.ArrayList;
import java.util.List;

public class LogEntryPane extends Pane {

    private final LogEntry[] entries;
    private final List<LogEntryButton> buttons;
    private final ProgressionManager manager;

    public LogEntryPane(Context context, LogEntryCallback callback, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        manager = context.getManager();
        entries = context.getEntries();
        buttons = new ArrayList<>();
        for (int i = 0; i < entries.length; i++) {
            LogEntry entry = entries[i];
            buttons.add(
                new LogEntryButton(
                    context,
                    (left) -> callback.callback(entry),
                    Button.ColorData.DEFAULT,
                    entry.title,
                    x + 200, y + h - 100 - i * 64, w, 50
                )
            );
        }
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        for (int i = 0; i < buttons.size(); i++) {
            Button button = buttons.get(i);
            if (manager.isUnlocked(entries[i])) button.onMouseMoved(mx, my);
        }
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        boolean handled = false;
        for (Button button : buttons) handled |= button.onMousePressed(pressed);
        return handled;
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        for (int i = 0; i < buttons.size(); i++) {
            LogEntryButton button = buttons.get(i);
            LogEntry entry = entries[i];
            button.render(sb, manager.isUnlocked(entry));
        }
    }
}
