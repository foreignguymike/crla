package com.distraction.crla.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.ChatMessageItem;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.entity.pane.GameCharacter;
import com.distraction.crla.entity.pane.Scrollbar;
import com.distraction.crla.entry.CorrespondenceHistory;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.utils.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ChatScreen extends Screen {

    private static final float INTERVAL = 0.3f;
    private static final float PADDING = 30;
    private static final float HEADER_HEIGHT = 90;
    private static final float FOOTER_HEIGHT = 90;
    private static final float CHAT_PADDING = 16;
    private static final float GROUP_GAP = 20;
    private static final float MESSAGE_GAP = 8;
    private static final float MAX_DIM = 0.8f;

    private final float x, y, w, h;
    private final float left;
    private final LogEntry entry;
    private final ProgressionManager manager;
    private final Runnable onClose;

    private final NinePatch patch;
    private final NinePatch typingPatch;
    private final NinePatch buttonPatch;
    private final TextureRegion dot;
    private final BitmapFont smallLabelFont;
    private final BitmapFont font;

    private final List<LogEntry.Message> messages;
    private final List<ChatMessageItem> liveMessages = new ArrayList<>();
    private final float[] offsets;
    private Scrollbar scrollbar;
    private final Rectangle window = new Rectangle();
    private final Rectangle scissors = new Rectangle();
    private final Rectangle closeBounds = new Rectangle();
    private final Rectangle buttonBounds = new Rectangle();

    private final InputProcessor previousInputProcessor;
    private final InputAdapter chatInputProcessor;

    private int visibleCount;
    private boolean started;
    private boolean waitingForAlex;
    private float[] typingTimers;
    private float typingElapsed;
    private float typingDuration;
    private float transitionTime;
    private float alpha;
    private boolean exiting;
    private boolean closed;

    public ChatScreen(Context context, LogEntry entry, ProgressionManager manager, Runnable onClose) {
        super(context);
        this.entry = entry;
        this.manager = manager;
        this.onClose = onClose;
        transparent = true;

        x = Constants.WIDTH / 2f;
        y = Constants.HEIGHT / 2f;
        w = 500;
        h = 800;
        left = x - w / 2f + PADDING;
        patch = new NinePatch(context, 20, 2, Constants.UI5, Constants.UI3, x, y, (int) w, (int) h);
        typingPatch = new NinePatch(context, 8, 1, Constants.UI4, Constants.UI4, 0, 0, ChatMessageItem.TYPING_WIDTH, ChatMessageItem.TYPING_HEIGHT);
        typingPatch.renderStroke = false;
        buttonPatch = new NinePatch(context, 8, 1, Constants.UI5, Constants.UI4, x, y - h / 2f + 43, (int) (w - PADDING * 2), 44);

        dot = context.getImage("dot");
        smallLabelFont = context.getSmallLabelFont();
        font = context.getUIFont();

        // Use the same camera for the panel, message clipping and mouse input.
        // A small local animation avoids needing a second viewport or camera.
        setPanelPosition(0);
        window.set(x - w / 2f + 2, y - h / 2f + FOOTER_HEIGHT, w - 20, h - HEADER_HEIGHT - FOOTER_HEIGHT);
        closeBounds.set(x + w / 2f - 54, y + h / 2f - 54, 36, 36);
        buttonBounds.set(buttonPatch.x - buttonPatch.w / 2f, buttonPatch.y - buttonPatch.h / 2f, buttonPatch.w, buttonPatch.h);

        CorrespondenceHistory history = manager.getCorrespondenceHistory(entry.id);
        if (history == null) {
            List<Boolean> choices = new ArrayList<>();
            for (LogEntry.Message message : entry.messages) {
                if (message.condition != null) choices.add(manager.meetsRequirement(message.condition));
            }
            manager.addCorrespondenceHistory(entry.id, choices);
            history = manager.getCorrespondenceHistory(entry.id);
        }
        messages = parseMessages(entry, history);
        offsets = new float[messages.size()];
        float offset = CHAT_PADDING;
        String previousSpeaker = null;
        for (int i = 0; i < messages.size(); i++) {
            LogEntry.Message message = messages.get(i);
            boolean showName = i == 0 || !Objects.equals(previousSpeaker, message.speaker);
            if (i > 0) offset += showName ? GROUP_GAP : MESSAGE_GAP;
            offsets[i] = offset;
            ChatMessageItem item = new ChatMessageItem(context, GameCharacter.from(message.speaker), showName, message.text, x, window.y + window.height - offset, w);
            liveMessages.add(item);
            offset += item.h;
            previousSpeaker = message.speaker;
        }
        visibleCount = 0;
        refreshScrollbar();

        previousInputProcessor = Gdx.input.getInputProcessor();
        chatInputProcessor = new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                if (started && !exiting) {
                    m.set(Gdx.input.getX(), Gdx.input.getY(), 0);
                    viewport.unproject(m);
                    if (window.contains(m.x, m.y) || overScrollbar(m.x, m.y)) {
                        scrollbar.scroll(amountY);
                    }
                }
                return true;
            }
        };
        Gdx.input.setInputProcessor(chatInputProcessor);
    }

    private List<LogEntry.Message> parseMessages(LogEntry entry, CorrespondenceHistory history) {
        List<LogEntry.Message> result = new ArrayList<>();
        int bindex = 0;
        for (LogEntry.Message message : entry.messages) {
            if (message.condition == null) {
                result.add(message);
            } else {
                LogEntry.Message[] branch = history.choices.get(bindex++) ? message.onTrue : message.onFalse;
                if (branch != null) {
                    for (LogEntry.Message inner : branch) result.add(inner);
                }
            }
        }
        return result;
    }

    private boolean isComplete() {
        return visibleCount >= messages.size();
    }

    private boolean isAlex(LogEntry.Message message) {
        return GameCharacter.from(message.speaker) == GameCharacter.ALEX;
    }

    private void startNextMessage() {
        typingTimers = null;
        typingElapsed = 0;
        typingDuration = 0;
        waitingForAlex = false;
        if (isComplete()) {
            manager.completeEntry(entry.id);
        } else {
            LogEntry.Message message = messages.get(visibleCount);
            if (isAlex(message)) waitingForAlex = true;
            else startTyping(message);
        }
        refreshScrollbar();
    }

    private void startTyping(LogEntry.Message message) {
        waitingForAlex = false;
        typingElapsed = 0;
        typingDuration = 0;
        typingTimers = message.bubbleTimer;
        if (typingTimers == null) {
            typingTimers = new float[] { MathUtils.clamp(0.45f + message.text.length() * 0.03f, 0.65f, 3f) };
        }
        for (float duration : typingTimers) {
            if (duration < 0 || Float.isNaN(duration) || Float.isInfinite(duration)) {
                throw new IllegalArgumentException("Invalid typing timer in " + entry.id);
            }
            typingDuration += duration;
        }
    }

    private boolean isTypingVisible() {
        if (typingTimers == null) return false;
        float remaining = typingElapsed;
        for (int i = 0; i < typingTimers.length; i++) {
            if (remaining < typingTimers[i]) return i % 2 == 0;
            remaining -= typingTimers[i];
        }
        return false;
    }

    private void revealMessage() {
        if (isComplete()) return;
        visibleCount++;
        manager.updateCorrespondenceIndex(entry.id, visibleCount);
        startNextMessage();
    }

    private void advance() {
        if (isComplete()) {
            close();
        } else if (waitingForAlex) {
            LogEntry.Message message = messages.get(visibleCount);
            // Alex's default messages send immediately on click. Custom timing is optional.
            if (message.bubbleTimer == null) revealMessage();
            else {
                startTyping(message);
                if (typingDuration == 0) revealMessage();
                else refreshScrollbar();
            }
        } else if (typingTimers != null) {
            // Skip just this message's remaining typing / hesitation delay.
            revealMessage();
        }
    }

    private void refreshScrollbar() {
        float previousScroll = scrollbar == null ? 0 : scrollbar.getScroll();
        boolean follow = scrollbar == null || previousScroll >= scrollbar.getMaxScroll() - 1;
        float contentHeight = CHAT_PADDING * 2;
        if (visibleCount > 0) {
            int last = visibleCount - 1;
            contentHeight = offsets[last] + liveMessages.get(last).h + CHAT_PADDING;
        }
        if (typingTimers != null && !isComplete()) {
            // Reserve this space even when the indicator is temporarily hidden.
            contentHeight = offsets[visibleCount] + liveMessages.get(visibleCount).getTypingHeight() + CHAT_PADDING;
        }
        // The existing Scrollbar has no content-height setter. Rebuild only when
        // a message starts or arrives, never per frame or per typing toggle.
        scrollbar = new Scrollbar(pixel, x + w / 2f - 12, window.y, 8, window.height, contentHeight);
        scrollbar.setScroll(follow ? scrollbar.getMaxScroll() : previousScroll);
    }

    private boolean overScrollbar(float mx, float my) {
        return mx >= x + w / 2f - 12 && mx <= x + w / 2f - 4
            && my >= window.y && my <= window.y + window.height;
    }

    private void setPanelPosition(float progress) {
        // Same full-height camera pan as the original, with a clamped progress.
        cam.position.set(x, y + Constants.HEIGHT * (1 - progress), 0);
        cam.update();
    }

    private void close() {
        if (!isComplete()) return;
        if (exiting) return;
        exiting = true;
        transitionTime = 0;
    }

    private void finishClose() {
        if (closed) return;
        closed = true;
        if (Gdx.input.getInputProcessor() == chatInputProcessor) {
            Gdx.input.setInputProcessor(previousInputProcessor);
        }
        if (context.sm.peek() == this) context.sm.pop();
        if (onClose != null) onClose.run();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
        uiViewport.update(width, height, true);
    }

    @Override
    public void input() {
        if (!started || exiting) return;
        m.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(m);
        boolean pressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        boolean scrollHandled = scrollbar.input(m.x, m.y, pressed);
        boolean clicked = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || (clicked && closeBounds.contains(m.x, m.y))) {
            close();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || (clicked && !scrollHandled && buttonBounds.contains(m.x, m.y))) {
            advance();
            scrollbar.setScroll(scrollbar.getMaxScroll());
        }
    }

    @Override
    public void update(float dt) {
        if (exiting) {
            transitionTime += dt;
            float p = MathUtils.clamp(transitionTime / INTERVAL, 0, 1);
            setPanelPosition(1 - Interpolation.pow3In.apply(p));
            alpha = MAX_DIM * (1 - p);
            if (p >= 1) finishClose();
            return;
        }
        if (!started) {
            transitionTime += dt;
            float p = MathUtils.clamp(transitionTime / INTERVAL, 0, 1);
            setPanelPosition(Interpolation.pow3Out.apply(p));
            alpha = MAX_DIM * p;
            if (p >= 1) {
                started = true;
                startNextMessage();
            }
            return;
        }
        if (typingTimers != null && !isComplete()) {
            typingElapsed += dt;
            if (typingElapsed >= typingDuration) revealMessage();
        }
    }

    @Override
    public void render() {
        sb.begin();
        sb.setProjectionMatrix(uiCam.combined);
        sb.setColor(0, 0, 0, alpha);
        sb.draw(pixel, 0, 0, Constants.WIDTH, Constants.HEIGHT);

        sb.setProjectionMatrix(cam.combined);
        patch.render(sb);

        float top = y + h / 2f;
        sb.setColor(Constants.ACCEPT);
        Utils.drawCentered(sb, dot, left + 10, top - 30, 10, 10);
        smallLabelFont.setColor(Constants.ACCEPT);
        smallLabelFont.draw(sb, "LIVE CORRESPONDENCE", left + 30, top - 24);
        font.setColor(Constants.UI6);
        font.draw(sb, "Lattice Research Team", left, top - 50);
        font.setColor(closeBounds.contains(m.x, m.y) ? Constants.UI6 : Constants.UI55);
        if (isComplete()) font.draw(sb, "X", closeBounds.x, closeBounds.y + closeBounds.height - 5, closeBounds.width, Align.center, false);
        sb.setColor(Constants.UI4);
        sb.draw(pixel, x - w / 2f + 2, window.y + window.height, w - 4, 1);

        // The scroll window is a bottom-left Rectangle, not a centered Entity.
        // Calculate with the animated camera and its actual screen viewport.
        sb.flush();
        ScissorStack.calculateScissors(cam, viewport.getScreenX(), viewport.getScreenY(), viewport.getScreenWidth(), viewport.getScreenHeight(), sb.getTransformMatrix(), window, scissors);
        if (ScissorStack.pushScissors(scissors)) {
            float contentTop = window.y + window.height + scrollbar.getScroll();
            for (int i = 0; i < visibleCount; i++) {
                ChatMessageItem item = liveMessages.get(i);
                float itemTop = contentTop - offsets[i];
                if (itemTop >= window.y && itemTop - item.h <= window.y + window.height) {
                    item.render(sb, itemTop);
                }
            }
            if (!isComplete() && isTypingVisible()) {
                liveMessages.get(visibleCount).renderTyping(sb, contentTop - offsets[visibleCount], typingPatch, dot, typingElapsed);
            }
            sb.flush();
            ScissorStack.popScissors();
        }
        scrollbar.render(sb);

        sb.setColor(Constants.UI4);
        sb.draw(pixel, x - w / 2f + 2, window.y, w - 4, 1);
        buttonPatch.setFillColor(buttonBounds.contains(m.x, m.y) ? Constants.UI5 : Constants.UI4);
        buttonPatch.render(sb);
        String buttonText = isComplete() ? "Close correspondence" : waitingForAlex ? "Send message" : "Skip typing";
        font.setColor(Constants.UI6);
        font.draw(sb, buttonText, buttonBounds.x, buttonPatch.y + font.getCapHeight() / 2f, buttonBounds.width, Align.center, false);
        sb.setColor(1, 1, 1, 1);
        sb.end();
    }
}
