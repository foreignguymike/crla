package com.distraction.crla.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.utils.Align;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.Chapter;
import com.distraction.crla.utils.Utils;

public class ChapterScreen extends Screen {

    private final int chapter;

    private final String header;
    private final String title;
    private final String date;

    private final BitmapFont headerFont;
    private final BitmapFont titleFont;

    private final TextureRegion pixel;

    private float t;

    public ChapterScreen(Context context, int chapter) {
        super(context);
        this.chapter = chapter;
        Chapter c = context.getChapter(chapter);
        header = "CHAPTER " + getRomanNumeral(chapter);
        title = c.title;
        date = c.date;
        headerFont = context.getLabelFont();
        titleFont = context.getUiLargeValueFont();
        pixel = context.getPixel();

        ignoreInput = true;
        in = new Transition(context, Transition.Type.FLASH_IN, 1f, () -> ignoreInput = false);
        in.start();
        out = new Transition(context, Transition.Type.FLASH_OUT, 1f);

        context.activeChapter = chapter;
        context.unlockedChapter = chapter;
        context.getManager().save();
    }

    private String getRomanNumeral(int chapter) {
        if (chapter == 1) return "I";
        else if (chapter == 2) return "II";
        else if (chapter == 3) return "III";
        else if (chapter == 4) return "IV";
        else return "V";
    }

    private float progress(float t, float start, float end) {
        return Math.max(0f, Math.min(1f, (t - start) / (end - start)));
    }

    @Override
    public void input() {

    }

    @Override
    public void update(float dt) {
        t += dt;

        in.update(dt);
        out.update(dt);

        if (t > 7 && !out.started()) {
            ignoreInput = true;
            out.setCallback(() -> context.sm.replace(new TerminalScreen(context, chapter)));
            out.start();
        }
    }

    @Override
    public void render() {
        sb.begin();
        sb.setProjectionMatrix(uiCam.combined);
        sb.setColor(Constants.UI1);
        sb.draw(pixel, 0, 0, Constants.WIDTH, Constants.HEIGHT);

        float w = Constants.WIDTH;
        float x = w / 2f;
        float y = Constants.HEIGHT / 2f;

        float p = progress(t, 1f, 3f);
        Utils.setColorAlpha(headerFont, Constants.UI5, p);
        headerFont.draw(sb, header, 0, y + 60, w, Align.center, false);

        p = Interpolation.pow3Out.apply(progress(t, 2f, 5f));
        Utils.setColorAlpha(sb, Constants.UI5, progress(t, 0.5f, 1.5f));
        sb.draw(pixel, x - 140 * p, y + 20, 280 * p, 4);

        p = progress(t, 3f, 5f);
        Utils.setColorAlpha(titleFont, Constants.UI6, p);
        titleFont.draw(sb, title, 0, y, w, Align.center, false);

        p = progress(t, 4f, 6f);
        Utils.setColorAlpha(headerFont, Constants.UI5, p);
        headerFont.draw(sb, date, 0, y - 55, w, Align.center, false);

        sb.setColor(Color.WHITE);
        in.render(sb);
        out.render(sb);

        sb.end();
    }
}
