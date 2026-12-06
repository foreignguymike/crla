package com.distraction.crla.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.entity.pane.ChapterPane;
import com.distraction.crla.entity.pane.CorrespondencePane;
import com.distraction.crla.entity.pane.LogEntryContentPane;
import com.distraction.crla.entity.pane.LogEntryPane;
import com.distraction.crla.entity.pane.NewsPane;
import com.distraction.crla.entity.pane.NoticePane;
import com.distraction.crla.entity.pane.Pane;
import com.distraction.crla.entity.pane.TrialPane;
import com.distraction.crla.entry.EntryType;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.entry.TrialData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TerminalScreen extends Screen {

    private final ProgressionManager manager;

    private final NinePatch patch;
    private final List<Pane> panes;
    private LogEntryPane logEntryPane;
    private LogEntryPane newLogEntryPane;
    private LogEntryContentPane contentPane;
    private LogEntryContentPane newPane;

    private boolean goToLiveChat;

    public TerminalScreen(Context context) {
        this(context, context.activeChapter);
    }

    public TerminalScreen(Context context, int chapter) {
        super(context);

        ignoreInput = true;
        in = new Transition(context, Transition.Type.FLASH_IN, 0.5f, () -> ignoreInput = false);
        in.start();
        out = new Transition(context, Transition.Type.FLASH_OUT, 0.5f);

        manager = context.getManager();

        patch = new NinePatch(
            context,
            20, 3,
            Constants.UI3,
            Constants.UI2,
            Constants.WIDTH / 2f,
            Constants.HEIGHT / 2f,
            (int) (Constants.WIDTH * 0.7f) + 19,
            (int) (Constants.HEIGHT * 0.7f) + 19
        );

        logEntryPane = new LogEntryPane(context, chapter, this::onChapter, uiCam, this::onEntrySelected, 288, 162, 400, 756);
        contentPane = null;

        panes = new ArrayList<>();
        panes.add(logEntryPane);

        // for scroll
        Gdx.input.setInputProcessor(
            new InputAdapter() {
                @Override
                public boolean scrolled(float amountX, float amountY) {
                    if (ignoreInput) return false;
                    for (Pane pane : panes) pane.onScrolled(amountY);
                    return true;
                }
            }
        );

        if (context.lastSelectedEntry != null) onEntrySelected(context.lastSelectedEntry);
    }

    private void onChapter() {
        newPane = new ChapterPane(
            context,
            (chapter) -> {
                if (context.activeChapter == chapter) return;
                context.activeChapter = chapter;
                newLogEntryPane = new LogEntryPane(context, chapter, this::onChapter, uiCam, this::onEntrySelected, 288, 162, 400, 756);
            }
        );
        logEntryPane.setActiveEntry(null);
        context.lastSelectedEntry = null;
    }

    private void onEntrySelected(LogEntry entry) {
        if (contentPane != null && contentPane.entry != null && Objects.equals(contentPane.entry.id, entry.id)) return;
        if (entry.type == EntryType.TRIAL) {
            newPane = new TrialPane(context, manager, entry, (slot) -> {
                TrialData trialData = context.getTrialData(entry);
                ignoreInput = true;
                out.setCallback(() -> context.sm.replace(new TrialScreen(context, trialData, slot)));
                out.start();
            });
        } else if (entry.type == EntryType.NOTICE) {
            newPane = new NoticePane(context, manager, entry, () -> onNewChapter(entry.chapterUnlock));
        } else if (entry.type == EntryType.CORRESPONDENCE) {
            if (entry.live && !manager.isCompleted(entry.id)) goToLiveChat = true;
            addCorrespondence(entry);
            newPane = new CorrespondencePane(context, manager, entry, uiCam);
        } else if (entry.type == EntryType.NEWS) {
            newPane = new NewsPane(context, manager, entry);
        }
        logEntryPane.setActiveEntry(entry.id);
        context.lastSelectedEntry = entry;
    }

    private void onNewChapter(int chapter) {
        if (context.unlockedChapter >= chapter) return;
        context.lastSelectedEntry = null;
        ignoreInput = true;
        out = new Transition(context, Transition.Type.FLASH_OUT, 1f);
        out.setCallback(() -> context.sm.replace(new ChapterScreen(context, chapter)));
        out.start();
    }

    private void addCorrespondence(LogEntry entry) {
        List<Boolean> b = new ArrayList<>();
        for (LogEntry.Message message : entry.messages) {
            if (message.condition != null) {
                b.add(manager.meetsRequirement(message.condition));
            }
        }
        manager.addCorrespondenceHistory(entry.id, b);
    }

    @Override
    public void input() {
        if (ignoreInput) return;

        m.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        uiCam.unproject(m);

        for (Pane pane : panes) {
            pane.onMouseMoved(m.x, m.y);
            pane.onMousePressed(Gdx.input.isButtonPressed(Input.Buttons.LEFT));
            pane.onMouseRightPressed(Gdx.input.isButtonPressed(Input.Buttons.RIGHT));
        }
    }

    @Override
    public void update(float dt) {
        in.update(dt);
        out.update(dt);

        if (newLogEntryPane != null) {
            panes.remove(logEntryPane);
            logEntryPane = newLogEntryPane;
            panes.add(logEntryPane);
            newLogEntryPane = null;
        }
        if (newPane != null) {
            panes.remove(contentPane);
            contentPane = newPane;
            panes.add(contentPane);
            if (goToLiveChat && newPane.entry.type == EntryType.CORRESPONDENCE) {
                goToLiveChat = false;
                ChatScreen screen = new ChatScreen(context, context.lastSelectedEntry, manager);
                screen.transparent = true;
                context.sm.push(screen);
            }
            newPane = null;
        }
        for (Pane pane : panes) pane.update(dt);
    }

    @Override
    public void render() {
        sb.begin();
        sb.setProjectionMatrix(uiCam.combined);
        sb.setColor(Constants.UI1);
        sb.draw(pixel, 0, 0, Constants.WIDTH, Constants.HEIGHT);

        sb.setColor(Color.WHITE);
        patch.render(sb);
        for (Pane pane : panes) pane.render(sb);

        sb.setColor(Color.WHITE);
        sb.setProjectionMatrix(uiCam.combined);
        in.render(sb);
        out.render(sb);
        sb.end();
    }

}
