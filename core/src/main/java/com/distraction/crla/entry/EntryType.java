package com.distraction.crla.entry;

public enum EntryType {
    TRIAL("icontrial"),
    NOTICE("iconnotice"),
    CORRESPONDENCE("iconcorrespondence"),
    NEWS("iconnews")
    ;
    public final String fileName;
    EntryType(String fileName) {
        this.fileName = fileName;
    }
}
