package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.CorrespondenceHistory;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class CorrespondencePane extends LogEntryContentPane {

    private final static float PADDING = 30;

    private static class CharMessage {
        public String name;
        public List<String> messages;

        public CharMessage(String name, String message) {
            this.name = name;
            messages = new ArrayList<>();
            messages.add(message);
        }

        public void addMessage(String message) {
            messages.add(message);
        }

        public String getFlattenedMessage() {
            return String.join("\n\n", messages);
        }
    }

    private final Context context;
    private final List<ArchiveMessage> messages;
    private final Set<String> names;
    private final String dateString;

    private final BitmapFont headerFont;
    private final BitmapFont titleFont;
    private final BitmapFont labelFont;

    private final float archiveHeight;
    private final float windowHeight;
    private final TextureRegion pixel;

    private final Scrollbar scrollbar;
    private final Rectangle window = new Rectangle();
    private final Rectangle scissors = new Rectangle();
    private final OrthographicCamera cam;

    public CorrespondencePane(Context context, ProgressionManager manager, LogEntry entry, OrthographicCamera cam, float x, float y, int w, int h) {
        super(context, manager, entry, x, y, w, h);
        this.context = context;
        headerFont = context.getHeaderFont();
        titleFont = context.getUiLargeValueFont();
        labelFont = context.getSmallLabelFont();
        this.cam = cam;

        names = new LinkedHashSet<>();
        messages = parseMessages();
        dateString = entry.date + " - " + String.join(", ", names);

        float sum = 0;
        for (ArchiveMessage message : messages) sum += message.h + 36;
        archiveHeight = sum;
        windowHeight = h - 190;
        pixel = context.getPixel();
        scrollbar = new Scrollbar(
            pixel,
            x + w - 22,
            y + 50,
            8,
            windowHeight - 20,
            archiveHeight
        );

        window.set(x, y + 40, w, windowHeight);

        manager.completeEntry(entry.id);
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        m.set(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        return scrollbar.input(m.x, m.y, pressed);
    }

    @Override
    public void onScrolled(float amount) {
        if (m.x > x && m.x < x + w && m.y > y + 40 && m.y < y + 40 + windowHeight) {
            scrollbar.scroll(amount);
        }
    }

    private List<ArchiveMessage> parseMessages() {
        List<ArchiveMessage> list = new ArrayList<>();
        List<CharMessage> charMessages = groupMessages();
        for (CharMessage charMessage : charMessages) {
            names.add(charMessage.name);
            list.add(new ArchiveMessage(context, GameCharacter.from(charMessage.name), charMessage.getFlattenedMessage(), x, w));
        }
        return list;
    }

    private List<CharMessage> groupMessages() {
        List<CharMessage> charMessages = new ArrayList<>();
        CorrespondenceHistory history = manager.getCorrespondenceHistory(entry.id);
        List<Boolean> b = history.choices;
        int bindex = 0;
        String previousSpeaker = null;
        for (LogEntry.Message message : entry.messages) {
            if (message.condition != null) {
                if (b.get(bindex++)) {
                    for (LogEntry.Message inner : message.onTrue) {
                        if (!Objects.equals(previousSpeaker, inner.speaker)) {
                            previousSpeaker = inner.speaker;
                            charMessages.add(new CharMessage(inner.speaker, inner.text));
                        } else {
                            charMessages.get(charMessages.size() - 1).addMessage(inner.text);
                        }
                    }
                } else {
                    for (LogEntry.Message inner : message.onFalse) {
                        if (!Objects.equals(previousSpeaker, inner.speaker)) {
                            previousSpeaker = inner.speaker;
                            charMessages.add(new CharMessage(inner.speaker, inner.text));
                        } else {
                            charMessages.get(charMessages.size() - 1).addMessage(inner.text);
                        }
                    }
                }
            } else {
                if (!Objects.equals(previousSpeaker, message.speaker)) {
                    previousSpeaker = message.speaker;
                    charMessages.add(new CharMessage(message.speaker, message.text));
                } else {
                    charMessages.get(charMessages.size() - 1).addMessage(message.text);
                }
            }
        }
        return charMessages;
    }

    @Override
    public void render(SpriteBatch sb) {
        float top = this.y + h;

        headerFont.setColor(Constants.UI55);
        headerFont.draw(sb, "CORRESPONDENCE / ARCHIVE", x + PADDING, top -= 20);
        titleFont.setColor(Constants.UI6);
        titleFont.draw(sb, entry.title, x + PADDING, top -= 40);
        labelFont.setColor(Constants.UI55);
        labelFont.draw(sb, dateString, x + PADDING, top -= 50);

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 30, top -= 40, w - 60, 3);
        top += 10 + scrollbar.getScroll();

        sb.flush();
        ScissorStack.calculateScissors(cam, sb.getTransformMatrix(), window, scissors);
        if (ScissorStack.pushScissors(scissors)) {
//            sb.setProjectionMatrix(cam.combined);
            for (ArchiveMessage message : messages) {
                message.render(sb, top -= message.h + 36);
            }
            sb.flush();
            ScissorStack.popScissors();
        }

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x + 30, y + 40, w - 60, 3);
        labelFont.setColor(Constants.UI4);
        labelFont.draw(sb, "STORED CORRESPONDENCE", x + w - 240, y + 22);

        sb.setColor(Constants.UI6);
        // debug measuring
//        sb.draw(pixel, x + 30, y + 40, 4, archiveHeight);
//        sb.draw(pixel, x + 36, y + 40, 4, windowHeight);
        scrollbar.render(sb);

    }
}
