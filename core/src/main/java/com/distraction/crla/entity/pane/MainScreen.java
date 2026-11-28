package com.distraction.crla.entity.pane;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.EntryType;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.TrialData;
import com.distraction.crla.screens.Screen;
import com.distraction.crla.screens.Transition;
import com.distraction.crla.screens.TrialScreen;

import java.util.ArrayList;
import java.util.List;

public class MainScreen extends Screen {

    private final List<Pane> panes;
    private final LogEntryPane logEntryPane;

    public MainScreen(Context context) {
        super(context);

        ignoreInput = true;
        in = new Transition(context, Transition.Type.FLASH_IN, 0.5f, () -> ignoreInput = false);
        in.start();
        out = new Transition(context, Transition.Type.FLASH_OUT, 0.5f);

        logEntryPane = new LogEntryPane(context, this::onEntrySelected, 50, 50, 400, Constants.HEIGHT - 100);

        panes = new ArrayList<>();
        panes.add(logEntryPane);
    }

    private void onEntrySelected(LogEntry entry) {
        if (entry.type == EntryType.TRIAL) {
            TrialData trialData = context.getTrialData(entry);
            ignoreInput = true;
            out.setCallback(() -> context.sm.replace(new TrialScreen(context, trialData)));
            out.start();
        }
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
    }

    @Override
    public void render() {
        sb.begin();
        sb.setProjectionMatrix(uiCam.combined);
        sb.setColor(Constants.UI1);
        sb.draw(pixel, 0, 0, Constants.WIDTH, Constants.HEIGHT);

        logEntryPane.render(sb);

        sb.setColor(Color.WHITE);
        sb.setProjectionMatrix(uiCam.combined);
        in.render(sb);
        out.render(sb);
        sb.end();
    }

}
