package com.distraction.crla.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entity.NinePatch;
import com.distraction.crla.entity.pane.CorrespondencePane;
import com.distraction.crla.entity.pane.LogEntryPane;
import com.distraction.crla.entity.pane.NoticePane;
import com.distraction.crla.entity.pane.Pane;
import com.distraction.crla.entry.EntryType;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.entry.TrialData;

import java.util.ArrayList;
import java.util.List;

public class TerminalScreen extends Screen {

    private final ProgressionManager manager;

    private final NinePatch patch;
    private final List<Pane> panes;
    private final LogEntryPane logEntryPane;
    private Pane contentPane;
    private Pane newPane;

    public TerminalScreen(Context context) {
        super(context);

        ignoreInput = true;
        in = new Transition(context, Transition.Type.FLASH_IN, 0.5f, () -> ignoreInput = false);
        in.start();
        out = new Transition(context, Transition.Type.FLASH_OUT, 0.5f);

        manager = context.getManager();

        patch = new NinePatch(
            context.getImage("dialogcorner"),
            context.getImage("dialogside"),
            context.getPixel(),
            Constants.UI3,
            Constants.UI2,
            Constants.WIDTH / 2f,
            Constants.HEIGHT / 2f,
            (int) (Constants.WIDTH * 0.7f),
            (int) (Constants.HEIGHT * 0.7f)
        );

        logEntryPane = new LogEntryPane(context, this::onEntrySelected, 288, 162, 400, 756);
        contentPane = null;

        panes = new ArrayList<>();
        panes.add(logEntryPane);
    }

    private void onEntrySelected(LogEntry entry) {
        if (entry.type == EntryType.TRIAL) {
            TrialData trialData = context.getTrialData(entry);
            ignoreInput = true;
            out.setCallback(() -> context.sm.replace(new TrialScreen(context, trialData)));
            out.start();
        } else {
            if (entry.type == EntryType.NOTICE && !(contentPane instanceof NoticePane)) {
                newPane = new NoticePane(context, entry, 700, 162, 934, 756);
                manager.completeEntry(entry.id);
            } else if (entry.type == EntryType.CORRESPONDENCE && !(contentPane instanceof CorrespondencePane)) {
                newPane = new CorrespondencePane(context, entry, () -> onEntryCompleted(entry), 700, 162, 934, 756);
            }
            logEntryPane.setActiveEntry(entry.id);
        }
    }

    private void onEntryCompleted(LogEntry entry) {
        manager.completeEntry(entry.id);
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

        if (newPane != null) {
            panes.remove(contentPane);
            contentPane = newPane;
            panes.add(contentPane);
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
