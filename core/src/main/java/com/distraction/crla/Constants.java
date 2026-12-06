package com.distraction.crla;

import com.badlogic.gdx.graphics.Color;

public class Constants {

    private Constants() {
    }

    public static final boolean DEBUG = true;

    public static final String TITLE = "Critical Lattice";
    public static final int WIDTH = 1920;
    public static final int HEIGHT = 1080;
    public static final int SWIDTH = 1920;
    public static final int SHEIGHT = 1080;

    public static final boolean FULLSCREEN = false;

    public static final Color TRANSPARENT = Color.valueOf("00000000");

    public static final Color ARM_BLUE = Color.valueOf("64B5F6");
    public static final Color ARM_GREEN = Color.valueOf("56D6B0");
    public static final Color ARM_YELLOW = Color.valueOf("F2BC68");
    public static final Color ARM_PURPLE = Color.valueOf("B39DDB");
    public static final Color[] ARM_COLORS = new Color[]{
        ARM_BLUE, ARM_GREEN, ARM_YELLOW, ARM_PURPLE
    };

    public static final Color POSITIVE = Color.valueOf("55D9F3");
    public static final Color NEGATIVE = Color.valueOf("C18AF5");
    public static final Color RESONANCE = Color.valueOf("F2CF76");
    public static final Color INACTIVE = Color.valueOf("9CAAB9");
    public static final Color ACCEPT = Color.valueOf("72D99B");
    public static final Color DANGER = Color.valueOf("E66B70");

    public static final Color RESONANCE60 = RESONANCE.cpy().mul(0.6f, 0.6f, 0.6f, 1f);
    public static final Color RESONANCE80 = RESONANCE.cpy().mul(0.8f, 0.8f, 0.8f, 1f);

    public static final Color UI1 = Color.valueOf("0C121C");
    public static final Color UI2 = Color.valueOf("131E2B");
    public static final Color UI3 = Color.valueOf("1D2C3C");
    public static final Color UI4 = Color.valueOf("30465A");
    public static final Color UI5 = Color.valueOf("71889E");
    public static final Color UI55 = Color.valueOf("A7B8C8");
    public static final Color UI6 = Color.valueOf("DCE7F2");

    public static final Color TRIAL_BG = UI1;
    public static final Color DIALOG_BORDER = UI3;
    public static final Color DIALOG_FILL = UI2;

    public static final Color[] DEFAULT_BORDER_COLORS = new Color[]{
        Constants.UI4,
        Constants.UI5,
        Constants.UI6,
        Constants.UI4
    };
    public static final Color[] DEFAULT_FILL_COLORS = new Color[]{
        Constants.UI1,
        Constants.UI3,
        Constants.UI4,
        Constants.UI1
    };

    public static final Color[] LIGHT_BORDER_COLORS = new Color[]{
        Constants.UI4,
        Constants.UI5,
        Constants.UI6,
        Constants.UI4
    };
    public static final Color[] LIGHT_FILL_COLORS = new Color[]{
        Constants.UI3,
        Constants.UI4,
        Constants.UI5,
        Constants.UI3
    };

    public static final Color POSITIVE30 = POSITIVE.cpy().mul(0.3f, 0.3f, 0.3f, 1f);
    public static final Color POSITIVE70 = POSITIVE.cpy().mul(0.7f, 0.7f, 0.7f, 1f);
    public static final Color DANGER30 = DANGER.cpy().mul(0.3f, 0.3f, 0.3f, 1f);
    public static final Color DANGER70 = DANGER.cpy().mul(0.7f, 0.7f, 0.7f, 1f);
    public static final Color[] TRIAL_BORDER_COLORS = new Color[]{
        Constants.POSITIVE,
        Constants.UI6,
        Constants.UI6,
        Constants.POSITIVE,
    };
    public static final Color[] TRIAL_FILL_COLORS = new Color[]{
        Constants.POSITIVE30,
        Constants.POSITIVE70,
        Constants.POSITIVE70,
        Constants.POSITIVE30,
    };
    public static final Color[] TRIAL_DANGER_BORDER_COLORS = new Color[]{
        Constants.DANGER,
        Constants.DANGER,
        Constants.DANGER,
        Constants.DANGER
    };
    public static final Color[] TRIAL_DANGER_FILL_COLORS = new Color[]{
        Constants.DANGER30,
        Constants.DANGER70,
        Constants.DANGER70,
        Constants.DANGER30,
    };

    public static final Color[] ENTRY_BORDER_COLORS = new Color[]{
        Constants.UI2,
        Constants.UI4,
        Constants.UI4,
        Constants.UI5
    };
    public static final Color[] ENTRY_FILL_COLORS = new Color[]{
        Constants.UI2,
        Constants.UI4,
        Constants.UI4,
        Constants.UI4
    };

    public static final Color[] PROGRAM_BORDER_COLORS = new Color[]{
        Constants.UI4,
        Constants.UI5,
        Constants.UI6,
        Constants.UI5
    };
    public static final Color[] PROGRAM_FILL_COLORS = new Color[]{
        Constants.UI3,
        Constants.UI4,
        Constants.UI4,
        Constants.UI4
    };
    public static final Color[] PROGRAM_NULL_BORDER_COLORS = new Color[]{
        Constants.UI3,
        Constants.UI3,
        Constants.UI3,
        Constants.UI3
    };
    public static final Color[] PROGRAM_NULL_FILL_COLORS = new Color[]{
        Constants.UI2,
        Constants.UI3,
        Constants.UI3,
        Constants.UI3
    };

    public static final Color[] CHAPTER_UNLOCK_BORDER_COLORS = new Color[]{
        Constants.UI4,
        Constants.UI5,
        Constants.UI6,
        Constants.UI5
    };
    public static final Color[] CHAPTER_UNLOCK_FILL_COLORS = new Color[]{
        Constants.UI4,
        Constants.UI5,
        Constants.UI5,
        Constants.UI5
    };

    public static final Color[] CHAPTER_BORDER_COLORS = new Color[]{
        Constants.UI4,
        Constants.UI5,
        Constants.UI5,
        Constants.UI5
    };
    public static final Color[] CHAPTER_FILL_COLORS = new Color[]{
        Constants.TRANSPARENT,
        Constants.UI4,
        Constants.UI4,
        Constants.UI4
    };

    public static final Color[] CHAPTER_CARD_BORDER_COLORS = new Color[]{
        Constants.UI4,
        Constants.UI5,
        Constants.UI5,
        Constants.UI5
    };
    public static final Color[] CHAPTER_CARD_FILL_COLORS = new Color[]{
        Constants.UI3,
        Constants.UI4,
        Constants.UI4,
        Constants.UI4
    };

    public static final Color[] CHARGE_COLORS = {
        Color.valueOf("C18AF5"), // -3
        Color.valueOf("A17BC5"), // -2
        Color.valueOf("796B98"), // -1
        Color.valueOf("9CAAB9"), //  0
        Color.valueOf("638FAD"), // +1
        Color.valueOf("55B9D8"), // +2
        Color.valueOf("55D9F3")  // +3
    };

}
