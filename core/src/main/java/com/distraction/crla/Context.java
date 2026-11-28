package com.distraction.crla;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Json;
import com.distraction.crla.audio.AudioHandler;
import com.distraction.crla.entity.pane.MainScreen;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.entry.TrialData;
import com.distraction.crla.screens.ScreenManager;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Context {

    private static final String ATLAS = "crla.atlas";

    public static final String INTER_22 = "fonts/Inter22.fnt";

    public static final String ENTRIES = "data/entries.json";
    public static final String TRIALS = "data/trials.json";

    public final AssetManager assets;
    public final AudioHandler audio;

    public ScreenManager sm;
    public SpriteBatch sb;

    private final BitmapFont uiFont;
    private final BitmapFont headerFont;

    private final LogEntry[] entries;
    private final TrialData[] trialData;
    private final ProgressionManager manager;

    public Context() {
        assets = new AssetManager();
        assets.load(ATLAS, TextureAtlas.class);
        assets.load(INTER_22, BitmapFont.class);
        assets.finishLoading();

        uiFont = assets.get(INTER_22, BitmapFont.class);
        BitmapFont.BitmapFontData data = new BitmapFont.BitmapFontData(Gdx.files.internal(INTER_22), uiFont.getData().flipped);
        headerFont = new BitmapFont(data, uiFont.getRegion(), uiFont.usesIntegerPositions());
        addTracking(headerFont, 4);

        for (Texture t : assets.get(ATLAS, TextureAtlas.class).getTextures()) {
            t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }

        Json json = new Json();
        entries = json.fromJson(LogEntry[].class, Gdx.files.internal(ENTRIES));
        trialData = json.fromJson(TrialData[].class, Gdx.files.internal(TRIALS));

        Map<String, TrialData> trialDataMap = new HashMap<>(trialData.length);
        for (TrialData item : trialData) trialDataMap.put(item.id, item);
        manager = new ProgressionManager(trialDataMap);

        audio = new AudioHandler();

        sb = new SpriteBatch();
//        sm = new ScreenManager(new TrialScreen(this));
        sm = new ScreenManager(new MainScreen(this));
    }

    public TextureRegion getImage(String key) {
        TextureRegion region = assets.get(ATLAS, TextureAtlas.class).findRegion(key);
        if (region == null) throw new IllegalArgumentException("image " + key + " not found");
        return region;
    }

    public TextureRegion getPixel() {
        return getImage("pixel");
    }

    public BitmapFont getUIFont() {
        return uiFont;
    }

    public BitmapFont getHeaderFont() {
        return headerFont;
    }

    private static void addTracking(BitmapFont font, int spacing) {
        BitmapFont.BitmapFontData data = font.getData();
        for (BitmapFont.Glyph[] page : data.glyphs) {
            if (page == null) continue;
            for (BitmapFont.Glyph glyph : page) {
                if (glyph == null) continue;
                glyph.xadvance += spacing;
            }
        }
        data.spaceXadvance += spacing * data.scaleX;
    }

    public TrialData getTrialData(LogEntry entry) {
        for (int i = 0; i < trialData.length; i++) {
            TrialData data = trialData[i];
            if (Objects.equals(entry.id, data.id)) return data;
        }
        throw new IllegalArgumentException("Trial not found: " + entry.id);
    }

    public LogEntry[] getEntries() {
        return entries;
    }

    public ProgressionManager getManager() {
        return manager;
    }

    public void dispose() {
        sb.dispose();
        audio.dispose();
        assets.dispose();
    }

}
