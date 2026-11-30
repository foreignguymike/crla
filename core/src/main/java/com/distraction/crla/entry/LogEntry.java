package com.distraction.crla.entry;

public class LogEntry {
    public String id;
    public EntryType type;
    public String title;
    public String subtitle;
    public Requirement[] requirements;

    // notice
    public String from;
    public String to;
    public String date;
    public String message;
    public String signature;
    public String footer;

    // correspondence
    public String playerName;
    public Message[] messages;

    public static class Message {
        public String speaker;
        public String text;

        // conditional
        public Condition condition;
        public Message[] onTrue;
        public Message[] onFalse;

        public static class Condition {
            public RequirementType type;
            public String id;
        }
    }
}
