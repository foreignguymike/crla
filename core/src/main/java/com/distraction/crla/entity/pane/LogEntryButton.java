package com.distraction.crla.entity.pane;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.distraction.crla.Constants;
import com.distraction.crla.Context;
import com.distraction.crla.entry.EntryType;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.ProgressionManager;
import com.distraction.crla.entry.TrialType;
import com.distraction.crla.utils.MouseCallback;
import com.distraction.crla.utils.Utils;

public class LogEntryButton extends Button {

    private static final float ICONX = 20;
    private static final float TITLEX = 50;

    private final LogEntry entry;
    private final ProgressionManager manager;
    private final TextureRegion icon;
    private final TextureRegion lock;
    private final TextureRegion check;
    private final TextureRegion circleCheck;
    private final TextureRegion medal;
    private final BitmapFont font;
    private final BitmapFont descriptionFont;
    private final String text;
    private final String description;

    public LogEntryButton(Context context, MouseCallback callback, ColorData colorData, LogEntry entry, ProgressionManager manager, float x, float y, int w, int h) {
        super(context, callback, colorData, x, y, w, h);
        this.entry = entry;
        this.manager = manager;
        icon = context.getImage(entry.type.fileName);
        lock = context.getImage("iconlock");
        check = context.getImage("iconcheck");
        circleCheck = context.getImage("iconcirclecheck");
        medal = context.getImage("iconmedal");
        text = entry.title;
        if (entry.subtitle != null) description = entry.subtitle;
        else description = entry.type.name();
        font = context.getLabelFont();
        descriptionFont = context.getSmallLabelFont();
        patch.renderBorder = true;
    }

    @Override
    public void render(SpriteBatch sb) {
        super.render(sb);
        if (manager.isUnlocked(entry)) renderEntry(sb);
        else renderLocked(sb);
    }

    private void renderEntry(SpriteBatch sb) {
        if (entry.type == EntryType.TRIAL) {
            if (entry.trialType == TrialType.EXPERIMENTAL) {
                sb.setColor(Constants.RESONANCE);
            } else {
                sb.setColor(Constants.POSITIVE);
            }
        } else {
            sb.setColor(Constants.UI5);
        }
        Utils.drawCentered(sb, icon, x - w / 2f + ICONX, y, 30, 30);
        descriptionFont.setColor(entry.trialType == TrialType.EXPERIMENTAL ? Constants.RESONANCE60 : Constants.UI5);
        descriptionFont.draw(sb, description, x - w / 2f + TITLEX, y + 18);
        font.setColor(entry.trialType == TrialType.EXPERIMENTAL ? Constants.RESONANCE80 : Constants.UI55);
        font.draw(sb, text, x - w / 2f + TITLEX, y - 5);

        if (manager.isCompleted(entry.id)) {
            TextureRegion icon;
            Color color;
            if (manager.hasDistinction(entry.id)) {
                icon = medal;
                color = Constants.RESONANCE;
            }
            else if (manager.isCertified(entry.id)) {
                icon = circleCheck;
                color = Constants.ACCEPT;
            }
            else if (entry.type == EntryType.TRIAL) {
                icon = circleCheck;
                color = Constants.UI5;
            } else {
                icon = check;
                color = Constants.UI5;
            }
            sb.setColor(color);
            Utils.drawCentered(sb, icon, x + w / 2f - ICONX, y, 30, 30);
        }
    }

    private void renderLocked(SpriteBatch sb) {
        sb.setColor(Constants.UI4);
        Utils.drawCentered(sb, lock, x - w / 2f + ICONX, y, 25, 25);
        descriptionFont.setColor(Constants.UI4);
        descriptionFont.draw(sb, "RESTRICTED", x - w / 2f + TITLEX, y + 5);
    }
}
