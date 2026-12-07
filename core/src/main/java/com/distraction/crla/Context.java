package com.distraction.crla;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.BitmapFontLoader;
import com.badlogic.gdx.graphics.Colors;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Json;
import com.distraction.crla.audio.AudioHandler;
import com.distraction.crla.entry.Chapter;
import com.distraction.crla.entry.EntryType;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.entry.TrialData;
import com.distraction.crla.entry.TrialType;
import com.distraction.crla.screens.ScreenManager;
import com.distraction.crla.screens.TerminalScreen;
import com.distraction.crla.utils.ChapterResult;
import com.distraction.crla.utils.ContentValidator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Context {

    private static final String ATLAS = "crla.atlas";

    public static final String INTER_14 = "fonts/Inter14.fnt";
    public static final String INTER_18 = "fonts/Inter18.fnt";
    public static final String INTER_22 = "fonts/Inter22.fnt";
    public static final String INTER_28 = "fonts/Inter28.fnt";
    public static final String INTER_38 = "fonts/Inter38.fnt";

    public static final int NUM_CHAPTERS = 2;

    public final AssetManager assets;
    public final AudioHandler audio;

    public ScreenManager sm;
    public SpriteBatch sb;

    private final BitmapFont smallLabelFont;
    private final BitmapFont labelFont;
    private final BitmapFont uiFont;
    private final BitmapFont headerFont;
    private final BitmapFont uiValueFont;
    private final BitmapFont uiLargeValueFont;

    private final Chapter[] chapters;
    private final TrialData[] trialData;
    private final ProgressionManager manager;

    public int unlockedChapter = 1;
    public int activeChapter = 1;
    public LogEntry lastSelectedEntry = null;

    public Context() {
        BitmapFontLoader.BitmapFontParameter params = new BitmapFontLoader.BitmapFontParameter();
        params.genMipMaps = true;
        params.minFilter = Texture.TextureFilter.MipMapLinearLinear;
        params.magFilter = Texture.TextureFilter.Linear;

        assets = new AssetManager();
        assets.load(ATLAS, TextureAtlas.class);
        assets.load(INTER_14, BitmapFont.class, params);
        assets.load(INTER_18, BitmapFont.class, params);
        assets.load(INTER_22, BitmapFont.class, params);
        assets.load(INTER_28, BitmapFont.class, params);
        assets.load(INTER_38, BitmapFont.class, params);

        assets.finishLoading();

        configureFont(assets.get(INTER_14, BitmapFont.class));
        configureFont(assets.get(INTER_22, BitmapFont.class));
        configureFont(assets.get(INTER_28, BitmapFont.class));
        configureFont(assets.get(INTER_38, BitmapFont.class));

        Colors.put("POSITIVE", Constants.POSITIVE);
        Colors.put("NEGATIVE", Constants.NEGATIVE);
        Colors.put("RESONANCE", Constants.RESONANCE);

        smallLabelFont = assets.get(INTER_14, BitmapFont.class);
        labelFont = assets.get(INTER_18, BitmapFont.class);
        labelFont.getData().markupEnabled = true;
        uiFont = assets.get(INTER_22, BitmapFont.class);
        BitmapFont.BitmapFontData data = new BitmapFont.BitmapFontData(Gdx.files.internal(INTER_22), uiFont.getData().flipped);
        headerFont = new BitmapFont(data, uiFont.getRegion(), uiFont.usesIntegerPositions());
        addTracking(headerFont, 4);
        uiValueFont = assets.get(INTER_28, BitmapFont.class);
        uiValueFont.getData().markupEnabled = true;
        uiLargeValueFont = assets.get(INTER_38, BitmapFont.class);
        uiLargeValueFont.getData().markupEnabled = true;

        for (Texture t : assets.get(ATLAS, TextureAtlas.class).getTextures()) {
            t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }

        Json json = new Json();

        chapters = new Chapter[NUM_CHAPTERS];
        for (int i = 0; i < chapters.length; i++) chapters[i] = json.fromJson(Chapter.class, Gdx.files.internal("data/chapter" + (i + 1) + ".json"));

        List<TrialData> trialDataList = new ArrayList<>();
        for (int i = 0; i < NUM_CHAPTERS; i++) {
            TrialData[] chapter = json.fromJson(
                TrialData[].class,
                Gdx.files.internal("data/trials" + (i + 1) + ".json")
            );
            if (chapter != null) {
                Collections.addAll(trialDataList, chapter);
            }
        }
        Collections.addAll(trialDataList, json.fromJson(TrialData[].class, Gdx.files.internal("data/extrials.json")));
        trialData = trialDataList.toArray(new TrialData[0]);

        Map<String, TrialData> trialDataMap = new HashMap<>(trialData.length);
        for (TrialData item : trialData) {
            initialize(item);
            trialDataMap.put(item.id, item);
        }

        ContentValidator.validate(chapters, trialData);

        manager = new ProgressionManager(this, trialDataMap);
        manager.load();

        audio = new AudioHandler();

        sb = new SpriteBatch();
        sm = new ScreenManager(new TerminalScreen(this));
    }

    public TextureRegion getImage(String key) {
        TextureRegion region = assets.get(ATLAS, TextureAtlas.class).findRegion(key);
        if (region == null) throw new IllegalArgumentException("image " + key + " not found");
        return region;
    }

    public TextureRegion getCorner(int radius, int stroke) {
        String key = "cornerstroke-" + radius + "-" + stroke;
        TextureRegion region = assets.get(ATLAS, TextureAtlas.class).findRegion(key);
        if (region == null) throw new IllegalArgumentException("image " + key + " not found");
        return region;
    }

    public TextureRegion getCornerFill(int radius) {
        String key = "cornerfill-" + radius;
        TextureRegion region = assets.get(ATLAS, TextureAtlas.class).findRegion(key);
        if (region == null) throw new IllegalArgumentException("image " + key + " not found");
        return region;
    }

    public TextureRegion getSide(int stroke) {
        String key = "sidestroke-" + stroke;
        TextureRegion region = assets.get(ATLAS, TextureAtlas.class).findRegion(key);
        if (region == null) throw new IllegalArgumentException("image " + key + " not found");
        return region;
    }

    public TextureRegion getSideFill(int stroke) {
        String key = "sidefill-" + stroke;
        TextureRegion region = assets.get(ATLAS, TextureAtlas.class).findRegion(key);
        if (region == null) throw new IllegalArgumentException("image " + key + " not found");
        return region;
    }

    public TextureRegion getPixel() {
        return getImage("pixel");
    }

    public BitmapFont getSmallLabelFont() {
        return smallLabelFont;
    }

    public BitmapFont getLabelFont() {
        return labelFont;
    }

    public BitmapFont getUIFont() {
        return uiFont;
    }

    public BitmapFont getHeaderFont() {
        return headerFont;
    }

    public BitmapFont getUiValueFont() {
        return uiValueFont;
    }

    public BitmapFont getUiLargeValueFont() {
        return uiLargeValueFont;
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

    public Chapter getChapter(int chapter) {
        return chapters[chapter - 1];
    }

    public LogEntry[] getEntries(int chapter) {
        return chapters[chapter - 1].entries;
    }

    public LogEntry getEntry(String id) {
        for (Chapter chapter : chapters) {
            for (LogEntry entry : chapter.entries) {
                if (Objects.equals(entry.id, id)) return entry;
            }
        }
        return null;
    }

    public ChapterResult getChapterResult(int chapter) {
        int numTrials = 0;
        int numCompleted = 0;
        int numCertified = 0;
        LogEntry[] entries = getEntries(chapter);
        for (LogEntry entry : entries) {
            if (entry.type == EntryType.TRIAL) {
                if (entry.trialType == TrialType.EXPERIMENTAL) continue;
                numTrials++;
                if (manager.isCompleted(entry.id)) numCompleted++;
                if (manager.isCertified(entry.id)) numCertified++;
            }
        }
        return new ChapterResult(numTrials, numCompleted, numCertified);
    }

    public ProgressionManager getManager() {
        return manager;
    }

    public void dispose() {
        sb.dispose();
        audio.dispose();
        assets.dispose();
    }

    private void configureFont(BitmapFont font) {
        for (TextureRegion region : font.getRegions()) {
            region.getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        font.setUseIntegerPositions(false);
    }

    private void initialize(TrialData data) {
        if (data.initialDeg == 0) return;
        data.arms[0].deg += data.initialDeg;
        float cos = MathUtils.cosDeg(data.initialDeg);
        float sin = MathUtils.sinDeg(data.initialDeg);
        // Rotate all nodes around the origin.
        for (TrialData.NodeData node : data.nodes) {
            float x = node.x;
            float y = node.y;
            node.x = x * cos - y * sin;
            node.y = x * sin + y * cos;
        }
    }

}
