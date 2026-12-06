package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.utils.LogEntryCallback;
import com.distraction.crla.utils.SimpleCallback;
import com.distraction.crla.utils.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LogEntryPane extends Pane {

    private final Context context;

    private final TextButton chapterButton;
    private final String chapterSubtitle;
    private final LogEntry[] entries;
    private final List<LogEntryButton> buttons;
    private final ProgressionManager manager;

    private final TextureRegion pixel;
    private final BitmapFont headerFont;

    private final Scrollbar scrollbar;
    private final float windowHeight;
    private final Rectangle window = new Rectangle();
    private final Rectangle scissors = new Rectangle();
    private final OrthographicCamera cam;

    private final NinePatch profile;
    private final BitmapFont smallLabelFont;
    private final BitmapFont nameFont;

    private final TextureRegion caret;

    public LogEntryPane(Context context, int chapter, SimpleCallback chapterCallback, OrthographicCamera cam, LogEntryCallback callback, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        this.context = context;
        chapterButton = new TextButton(context, (left) -> chapterCallback.callback(), Button.ColorData.CHAPTER, context.getUiLargeValueFont(), Constants.UI6, context.getChapter(chapter).title, x + w / 2f - (context.unlockedChapter > 1 ? 10 : 30), y + h - (context.unlockedChapter > 1 ? 70 : 60), w - 60, 110);
        chapterButton.align = Align.left;
        chapterButton.yoffset = -15;
        chapterButton.enabled = context.unlockedChapter > 1;
        caret = context.getImage("caret");
        chapterSubtitle = "CHAPTER 0" + chapter;
        this.cam = cam;
        pixel = context.getPixel();
        headerFont = context.getHeaderFont();
        manager = context.getManager();
        entries = context.getEntries(chapter);
        buttons = new ArrayList<>();
        for (int i = 0; i < entries.length; i++) {
            LogEntry entry = entries[i];
            buttons.add(
                new LogEntryButton(
                    context,
                    (left) -> {
                        // debug
                        if (!left) manager.uncomplete(entry.id);
                        else callback.callback(entry);
                    },
                    Button.ColorData.LOG_ENTRY,
                    entry,
                    manager,
                    x + w / 2f - 10,
                    y + h - 300 - i * 70,
                    w - 58,
                    62
                )
            );
        }

        windowHeight = h - (context.unlockedChapter > 1 ? 135 : 105);
        float entryHeights = buttons.size() * 70 + 30;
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
            context,
            8, 1,
            Constants.UI3,
            Constants.UI3,
            x + 52,
            y + 40,
            58, 58
        );
        smallLabelFont = context.getSmallLabelFont();
        nameFont = context.getUiValueFont();
    }

    public void setActiveEntry(String id) {
        for (int i = 0; i < buttons.size(); i++) {
            boolean active = Objects.equals(entries[i].id, id);
            buttons.get(i).setActive(active);
            if (id != null && active) scrollToEntry(i);
        }
    }

    private void scrollToEntry(int index) {
        float scroll = scrollbar.getScroll();
        float center = y + h - (context.unlockedChapter > 1 ? 200 : 170) - index * 70 + scroll;
        float bottom = center - 31;
        float top = center + 31;
        float windowBottom = window.y;
        float windowTop = window.y + window.height;
        if (bottom < windowBottom) {
            scroll += windowBottom - bottom;
        } else if (top > windowTop) {
            scroll -= top - windowTop;
        }
        scrollbar.setScroll(scroll);
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        for (int i = 0; i < buttons.size(); i++) {
            Button button = buttons.get(i);
            if (manager.isUnlocked(entries[i])) button.onMouseMoved(mx, my);
        }
        chapterButton.onMouseMoved(mx, my);
        m.set(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        boolean handled = false;
        for (Button button : buttons) handled |= button.onMousePressed(pressed);
        handled |= chapterButton.onMousePressed(pressed);
        handled |= scrollbar.input(m.x, m.y, pressed);
        return handled;
    }

    @Override
    public boolean onMouseRightPressed(boolean pressed) {
        boolean handled = false;
        for (Button button : buttons) handled |= button.onMouseRightPressed(pressed);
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
        sb.setColor(Constants.UI3);
        sb.draw(pixel, x + w, y - 6, 3, h + 12);

        float top = y + h;
        chapterButton.render(sb);
        if (chapterButton.enabled) {
            sb.setColor(Constants.UI6);
            Utils.drawCentered(sb, caret, x + w - 70, chapterButton.y, 20, 20);
        }
        headerFont.setColor(Constants.UI5);
        headerFont.draw(sb, chapterSubtitle, x + (context.unlockedChapter > 1 ? 40 : 20), top -= context.unlockedChapter > 1 ? 35 : 20);
        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 20, top -= context.unlockedChapter > 1 ? 115 : 100, w - 60, 3);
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
