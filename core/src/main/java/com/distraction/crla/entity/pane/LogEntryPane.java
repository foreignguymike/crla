package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.utils.LogEntryCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LogEntryPane extends Pane {

    private final LogEntry[] entries;
    private final List<LogEntryButton> buttons;
    private final ProgressionManager manager;

    private final TextureRegion pixel;
    private final BitmapFont headerFont;
    private final BitmapFont titleFont;

    private final Scrollbar scrollbar;
    private final float windowHeight;
    private final float entryHeights;

    public LogEntryPane(Context context, LogEntryCallback callback, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        pixel = context.getPixel();
        headerFont = context.getHeaderFont();
        titleFont = context.getUiLargeValueFont();
        manager = context.getManager();
        entries = context.getEntries();
        buttons = new ArrayList<>();
        for (int i = 0; i < entries.length; i++) {
            LogEntry entry = entries[i];
            buttons.add(
                new LogEntryButton(
                    context,
                    (left) -> callback.callback(entry),
                    Button.ColorData.LOG_ENTRY,
                    entry,
                    manager,
                    x + w / 2f - 10, y + h - 300 - i * 70, w - 70, 50
                )
            );
        }

        windowHeight = h - 120;
        entryHeights = buttons.size() * 70;
        scrollbar = new Scrollbar(
            pixel,
            x + w - 22,
            y + 3,
            8,
            windowHeight - 20,
            entryHeights
        );
    }

    public void setActiveEntry(String id) {
        for (int i = 0; i < buttons.size(); i++) {
            buttons.get(i).setActive(Objects.equals(entries[i].id, id));
        }
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        for (int i = 0; i < buttons.size(); i++) {
            Button button = buttons.get(i);
            if (manager.isUnlocked(entries[i])) button.onMouseMoved(mx, my);
        }
        m.set(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        boolean handled = false;
        for (Button button : buttons) handled |= button.onMousePressed(pressed);
        handled |= scrollbar.input(m.x, m.y, pressed);
        return handled;
    }

    @Override
    public void onScrolled(float amount) {
        if (m.x > x && m.x < x + w && m.y > y + 40 && m.y < y + 40 + windowHeight) {
            scrollbar.scroll(amount);
        }
    }

    @Override
    public void render(SpriteBatch sb) {
//        super.render(sb);
        sb.setColor(Constants.UI3);
        sb.draw(pixel, x + w, y - 6, 3, h + 12);

        float top = y + h;
        headerFont.setColor(Constants.UI4);
        headerFont.draw(sb, "CHAPTER 01", x + 20, top -= 20);
        titleFont.setColor(Constants.UI6);
        titleFont.draw(sb, "Proof of Concept", x + 20, top -= 40);
        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 20, top -= 60, w - 60, 3);
        top += 20 + scrollbar.getScroll();
        for (LogEntryButton button : buttons) {
            button.sety(top -= 70);
            button.render(sb);
        }
        scrollbar.render(sb);
    }
}
