package com.distraction.crla.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScalingViewport;

public class MyViewport extends ScalingViewport {

    public MyViewport(float worldWidth, float worldHeight) {
        super(Scaling.stretch, worldWidth, worldHeight);
        update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

}
