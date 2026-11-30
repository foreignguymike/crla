package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.utils.SimpleCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CorrespondencePane extends Pane {

    private final Context context;
    private final List<TextMessage> messages;
    private final SimpleCallback callback;

    private int index = 0;
    private final List<TextButton> buttons;

    public CorrespondencePane(Context context, LogEntry entry, SimpleCallback callback, float x, float y, int w, int h) {
        super(context, x, y, w, h);
        this.context = context;
        this.callback = callback;

        messages = parseMessages(entry);

        buttons = new ArrayList<>();
        buttons.add(
            new TextButton(
                context,
                (left) -> incrementIndex(1),
                Button.ColorData.DEFAULT,
                context.getLabelFont(),
                Constants.UI5, "NEXT",
                x + w - 100,
                y + 30,
                100,
                30
            )
        );
        buttons.add(
            new TextButton(
                context,
                (left) -> incrementIndex(messages.size()),
                Button.ColorData.DEFAULT,
                context.getLabelFont(),
                Constants.UI5, "SKIP >>",
                x + w - 250,
                y + 30,
                100,
                30
            )
        );
    }

    private List<TextMessage> parseMessages(LogEntry entry) {
        List<TextMessage> list = new ArrayList<>();
        float y = this.y + h;
        for (LogEntry.Message message : entry.messages) {
            if (message.condition != null) {

            } else {
                int align;
                if (Objects.equals(message.speaker, entry.playerName)) align = Align.right;
                else align = Align.left;
                TextMessage textMessage = new TextMessage(context, message.speaker, message.text, align, x, y, w);
                y -= textMessage.h + 40;
                list.add(textMessage);
            }
        }
        return list;
    }

    private void incrementIndex(int amount) {
        boolean done = isDone();
        index = Math.min(index + amount, messages.size() - 1);
        if (!done && isDone()) callback.callback();
    }

    public boolean isDone() {
        return index >= messages.size() - 1;
    }

    @Override
    public void onMouseMoved(float mx, float my) {
        for (Button b : buttons) b.onMouseMoved(mx, my);
    }

    @Override
    public boolean onMousePressed(boolean pressed) {
        for (Button b : buttons) {
            if (b.onMousePressed(pressed)) return true;
        }
        return false;
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        for (int i = 0; i <= index; i++) {
            TextMessage message = messages.get(i);
            message.render(sb);
        }
        for (Button b : buttons) b.render(sb);
    }
}
