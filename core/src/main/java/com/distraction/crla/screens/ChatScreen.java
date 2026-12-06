package com.distraction.crla.screens;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.ChatMessageItem;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.entity.pane.GameCharacter;
import com.distraction.crla.entity.pane.Scrollbar;
import com.distraction.crla.entry.CorrespondenceHistory;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.utils.ChatMessage;
import com.distraction.crla.utils.MyViewport;
import com.distraction.crla.utils.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ChatScreen extends Screen {

    private static final float INTERVAL = 0.3f;
    private static final float PADDING = 30;

    private final float x, y, w, h;
    private final float left;

    private final LogEntry entry;

    private final TextureRegion pixel;
    private final NinePatch patch;

    private float alpha;
    private boolean exiting;

    private final Viewport chatViewport;
    private final OrthographicCamera chatCam;

    private final TextureRegion dot;
    private final BitmapFont labelFont;
    private final BitmapFont smallLabelFont;
    private final BitmapFont font;

    private final List<ChatMessageItem> liveMessages;
    private final Scrollbar scrollbar;
    private final Rectangle window = new Rectangle();
    private final Rectangle scissors = new Rectangle();

    public ChatScreen(Context context, LogEntry entry, ProgressionManager manager) {
        super(context);
        this.entry = entry;
        pixel = context.getPixel();

        x = Constants.WIDTH / 2f;
        y = Constants.HEIGHT / 2f;
        w = 500;
        h = 800;
        left = x - w / 2f + PADDING;
        patch = new NinePatch(context, 20, 2, Constants.UI5, Constants.UI3, x, y, (int) w, (int) h);

        in = new Transition(context, Transition.Type.PAN, cam, new Vector2(Constants.WIDTH / 2f, Constants.HEIGHT * 1.5f), new Vector2(Constants.WIDTH / 2f, Constants.HEIGHT / 2f), INTERVAL, () -> {});
        in.panInterpolation = Interpolation.pow3Out;
        in.start();
        out = new Transition(context, Transition.Type.PAN, cam, new Vector2(Constants.WIDTH / 2f, Constants.HEIGHT / 2f), new Vector2(Constants.WIDTH / 2f, Constants.HEIGHT * 1.5f), INTERVAL, () -> {});
        out.panInterpolation = Interpolation.pow3In;

        chatViewport = new MyViewport(Constants.WIDTH, Constants.HEIGHT);
        chatCam = (OrthographicCamera) chatViewport.getCamera();

        dot = context.getImage("dot");
        labelFont = context.getLabelFont();
        smallLabelFont = context.getSmallLabelFont();
        font = context.getUIFont();

        List<ChatMessage> grouped = parseMessages(entry, manager);
        liveMessages = new ArrayList<>();
        float top = y + h / 2f - 90;
        for (ChatMessage chatMessage : grouped) {
            for (int i = 0; i < chatMessage.messages.size(); i++) {
                ChatMessageItem item = new ChatMessageItem(context, GameCharacter.from(chatMessage.name), i == 0, chatMessage.getFlattenedMessage(), x, top, (int) w);
                top -= item.h + 20;
                liveMessages.add(item);
            }
        }

        float chatHeight = 0;
        for (ChatMessageItem item : liveMessages) chatHeight += item.h + 20;
        scrollbar = new Scrollbar(
            pixel,
            x + w / 2f - 10,
            y - h / 2f - 90,
            8,
            h - 180,
            chatHeight
        );
        window.set(x, y + 40, w, h - 180);
    }

    private List<ChatMessage> parseMessages(LogEntry entry, ProgressionManager manager) {
        List<ChatMessage> chatMessages = new ArrayList<>();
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
                            chatMessages.add(new ChatMessage(inner.speaker, inner.text));
                        } else {
                            chatMessages.get(chatMessages.size() - 1).addMessage(inner.text);
                        }
                    }
                } else {
                    for (LogEntry.Message inner : message.onFalse) {
                        if (!Objects.equals(previousSpeaker, inner.speaker)) {
                            previousSpeaker = inner.speaker;
                            chatMessages.add(new ChatMessage(inner.speaker, inner.text));
                        } else {
                            chatMessages.get(chatMessages.size() - 1).addMessage(inner.text);
                        }
                    }
                }
            } else {
                if (!Objects.equals(previousSpeaker, message.speaker)) {
                    previousSpeaker = message.speaker;
                    chatMessages.add(new ChatMessage(message.speaker, message.text));
                } else {
                    chatMessages.get(chatMessages.size() - 1).addMessage(message.text);
                }
            }
        }
        return chatMessages;
    }

    @Override
    public void input() {

    }

    @Override
    public void update(float dt) {
        in.update(dt);
        out.update(dt);

        if (exiting) alpha -= dt * 3;
        else alpha += dt * 3;
        alpha = MathUtils.clamp(alpha, 0, 0.7f);
    }

    @Override
    public void render() {
        sb.begin();
        sb.setProjectionMatrix(uiCam.combined);
        sb.setColor(0, 0, 0, alpha);
        sb.draw(pixel, 0, 0, Constants.WIDTH , Constants.HEIGHT);

        sb.setProjectionMatrix(cam.combined);
        patch.render(sb);

        float top = y + h / 2f;
        sb.setColor(Constants.ACCEPT);
        Utils.drawCentered(sb, dot, left + 10, top -= 30, 10, 10);
        smallLabelFont.setColor(Constants.ACCEPT);
        smallLabelFont.draw(sb, "LIVE CORRESPONDENCE", left + 30, top + 6);
        font.setColor(Constants.UI6);
        font.draw(sb, "Lattice Research Team", left, top -= 20);

        sb.setColor(Constants.UI4);
        sb.draw(pixel, left - PADDING + 2, top -= 40, w - 4, 1);

        top += scrollbar.getScroll();

//        sb.flush();
//        ScissorStack.calculateScissors(cam, sb.getTransformMatrix(), window, scissors);
//        if (ScissorStack.pushScissors(scissors)) {
            for (ChatMessageItem item : liveMessages) item.render(sb, top -= item.h + 20);
//            sb.flush();
//            ScissorStack.popScissors();
//        }

        scrollbar.render(sb);
        sb.end();
    }

}
