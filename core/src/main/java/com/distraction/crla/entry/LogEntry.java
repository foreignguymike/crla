package com.distraction.crla.entry;

public class LogEntry {
    public String id;
    public EntryType type;
    public String title;
    public String subtitle;
    public Requirement[] requirements;

    // trial
    public TrialType trialType = TrialType.STANDARD;

    // notice
    public String from;
    public String to;
    public String date;
    public String message;
    public String footer;
    public int chapterUnlock;

    // correspondence
    public boolean live = true;
    public String playerName;
    public Message[] messages;

    public static class Message {
        public String speaker;
        public String text;

        // conditional
        public Requirement condition;
        public Message[] onTrue;
        public Message[] onFalse;

        // live
        public float[] bubbleTimer = null;
    }
}
