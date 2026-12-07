package com.distraction.crla.utils;

import com.distraction.crla.entry.Chapter;
import com.distraction.crla.entry.EntryType;
import com.distraction.crla.entry.LogEntry;
import com.distraction.crla.entry.TrialData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ContentValidator {

    private static final Map<String, Month> MONTHS;

    private static class Month {
        int index;
        int days;
        public Month(int index, int days) {
            this.index = index;
            this.days = days;
        }
    }

    static {
        MONTHS = new HashMap<>();
        MONTHS.put("January", new Month(1, 31));
        MONTHS.put("February", new Month(2, 28));
        MONTHS.put("March", new Month(3, 31));
        MONTHS.put("April", new Month(4, 30));
        MONTHS.put("May", new Month(5, 31));
        MONTHS.put("June", new Month(6, 30));
        MONTHS.put("July", new Month(7, 31));
        MONTHS.put("August", new Month(8, 31));
        MONTHS.put("September", new Month(9, 30));
        MONTHS.put("October", new Month(10, 31));
        MONTHS.put("November", new Month(11, 30));
        MONTHS.put("December", new Month(12, 31));
    }

    private static class ParsedDate implements Comparable<ParsedDate> {
        private final int year;
        private final int month;
        private final int day;

        public ParsedDate(int year, int month, int day) {
            this.year = year;
            this.month = month;
            this.day = day;
        }

        static ParsedDate from(String dateStr) {
            String[] parts = dateStr.trim().split("\\s+");
            if (parts.length != 3) throw new IllegalArgumentException("Invalid date format: " + dateStr);
            int day = Integer.parseInt(parts[0]);
            Month month = MONTHS.get(parts[1]);
            if (month == null) throw new IllegalArgumentException("Unknown month: " + parts[1]);
            if (day > month.days) throw new IllegalArgumentException("Invalid day: " + day + " for month " + parts[1]);
            int year = Integer.parseInt(parts[2]);
            return new ParsedDate(year, month.index - 1, day);
        }

        @Override
        public int compareTo(ParsedDate other) {
            if (this.year != other.year) {
                return Integer.compare(this.year, other.year);
            }
            if (this.month != other.month) {
                return Integer.compare(this.month, other.month);
            }
            return Integer.compare(this.day, other.day);
        }
    }

    public static void validate(Chapter[] chapters, TrialData[] trialData) {
        validateUnique(chapters);
        validateDates(chapters);
        validateReachability(chapters);
    }

    private static void validateUnique(Chapter[] chapters) {
        boolean error = false;
        Set<String> ids = new HashSet<>();
        Set<String> titles = new HashSet<>();
        for (Chapter chapter : chapters) {
            for (LogEntry entry : chapter.entries) {
                if (ids.contains(entry.id)) {
                    error = true;
                    System.out.println("ERROR: Duplicate entry [" + entry.id + "]");
                }
                if (titles.contains(entry.title)) {
                    error = true;
                    System.out.println("ERROR: Duplicate title [" + entry.title + "]");
                }
                ids.add(entry.id);
                titles.add(entry.title);
            }
        }
        if (!error) System.out.println("Unique: PASSED");
    }

    private static void validateDates(Chapter[] chapters) {
        boolean error = false;
        ParsedDate previousDate;
        for (Chapter chapter : chapters) {
            if (chapter.date == null) {
                error = true;
                System.out.println("ERROR: No date given for chapter " + chapter.number);
            }
            previousDate = ParsedDate.from("1 " + chapter.date);
            for (LogEntry entry : chapter.entries) {
                if (entry.type == EntryType.TRIAL) continue;
                if (entry.date == null) {
                    error = true;
                    System.out.println("ERROR: No date given for entry " + entry.id);
                }
                if (entry.date != null) {
                    ParsedDate nextDate = ParsedDate.from(entry.date);
                    if (previousDate.compareTo(nextDate) > 0) {
                        error = true;
                        System.out.println("ERROR: Date out of order for " + entry.id);
                    }
                }
            }
        }
        if (!error) System.out.println("Dates: PASSED");
    }

    private static void validateReachability(Chapter[] chapters) {
        for (Chapter chapter : chapters) {
            for (int i = chapter.entries.length - 1; i >= 0; i--) {

            }
        }
    }

}
