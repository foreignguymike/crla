package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.Color;
import com.distraction.crla.Constants;

import java.util.Objects;

public enum GameCharacter {
    ALEX("Alex", Constants.POSITIVE, Constants.UI4),
    SARAH("Sarah", Constants.RESONANCE, Constants.UI3),
    MARCO("Marco", Constants.DANGER, Constants.UI3)
    ;
    public final String name;
    public final Color nameColor;
    public final Color bubbleColor;
    GameCharacter(String name, Color nameColor, Color bubbleColor) {
        this.name = name;
        this.nameColor = nameColor;
        this.bubbleColor = bubbleColor;
    }

    public static GameCharacter from(String name) {
        if (Objects.equals(name, ALEX.name)) return ALEX;
        else if (Objects.equals(name, SARAH.name)) return SARAH;
        else return MARCO;
    }
}
