package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.NinePatch;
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
    private final Rectangle window = new Rectangle();
    private final Rectangle scissors = new Rectangle();
    private final OrthographicCamera cam;

    private final NinePatch profile;
    private final BitmapFont smallLabelFont;
    private final BitmapFont nameFont;

    public LogEntryPane(Context context, OrthographicCamera cam, LogEntryCallback callback, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        this.cam = cam;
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

        windowHeight = h - 105;
        entryHeights = buttons.size() * 70 + 30;
        scrollbar = new Scrollbar(
            pixel,
            x + w - 22,
            y + 3 + 70 + 15,
            8,
            windowHeight - 20 - 70 - 15,
            entryHeights
        );
        window.set(x, y + 73 + 15, w, windowHeight - 73 - 30);

        profile = new NinePatch(
            context.getImage("buttoncorner"),
            context.getImage("buttonside"),
            context.getPixel(),
            Constants.UI3,
            Constants.UI3,
            x + 52,
            y + 40,
            50, 50
        );
        smallLabelFont = context.getSmallLabelFont();
        nameFont = context.getUiValueFont();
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
        headerFont.setColor(Constants.UI5);
        headerFont.draw(sb, "CHAPTER 01", x + 20, top -= 20);
        titleFont.setColor(Constants.UI6);
        titleFont.draw(sb, "Proof of Concept", x + 20, top -= 40);
        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 20, top -= 60, w - 60, 3);
        top += 20 + scrollbar.getScroll();

        sb.flush();
        ScissorStack.calculateScissors(cam, sb.getTransformMatrix(), window, scissors);
        if (ScissorStack.pushScissors(scissors)) {
            for (LogEntryButton button : buttons) {
                button.sety(top -= 70);
                button.render(sb);
            }
            sb.flush();
            ScissorStack.popScissors();
        }

        scrollbar.render(sb);
        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 20, y + 85, w - 60, 3);

        profile.render(sb);
        smallLabelFont.setColor(Constants.UI5);
        smallLabelFont.draw(sb, "APPARATUS OPERATOR", x + 100, y + 62);
        nameFont.setColor(Constants.UI6);
        nameFont.draw(sb, GameCharacter.ALEX.name, x + 100, y + 38);
    }
}
