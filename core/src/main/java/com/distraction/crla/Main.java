package com.distraction.crla;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.distraction.crla.screens.TerminalScreen;
import com.distraction.crla.screens.TrialEditorScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {

    private Context context;

    @Override
    public void create() {

        // todo catch keys for html here
        // Gdx.input.setCatchKey(Input.Keys.UP, true);

        context = new Context();
    }

    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            if (context.sm.peek() instanceof TrialEditorScreen) context.sm.pop();
            else context.sm.push(new TrialEditorScreen(context));
        }

        context.sm.input();
        context.sm.update(Gdx.graphics.getDeltaTime());
        context.sm.render();
    }

    @Override
    public void dispose() {
        context.dispose();
    }
}
