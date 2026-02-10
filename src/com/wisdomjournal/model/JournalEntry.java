package com.wisdomjournal.model;

import java.time.LocalDate;

public class JournalEntry {
    private int entryId;
    private int userId;
    private LocalDate entryDate;
    private String entryType; // Morning, Evening

    // Morning Journal
    private String morningGratitude;
    private String morningIntentions;

    // Evening Journal
    private String dailyWins;
    private String lessonsLearned;
    private String tomorrowPriorities;

    // Common
    private int moodRating; // 1-10

    public JournalEntry(int userId, LocalDate entryDate, String entryType) {
        this.userId = userId;
        this.entryDate = entryDate;
        this.entryType = entryType;
    }

    // Getters and Setters
    public int getEntryId() { return entryId; }
    public void setEntryId(int id) { this.entryId = id; }

    public LocalDate getEntryDate() { return entryDate; }
    public String getEntryType() { return entryType; }

    public String getMorningGratitude() { return morningGratitude; }
    public void setMorningGratitude(String text) { this.morningGratitude = text; }

    public String getMorningIntentions() { return morningIntentions; }
    public void setMorningIntentions(String text) { this.morningIntentions = text; }

    public String getDailyWins() { return dailyWins; }
    public void setDailyWins(String text) { this.dailyWins = text; }

    public String getLessonsLearned() { return lessonsLearned; }
    public void setLessonsLearned(String text) { this.lessonsLearned = text; }

    public String getTomorrowPriorities() { return tomorrowPriorities; }
    public void setTomorrowPriorities(String text) { this.tomorrowPriorities = text; }

    public int getMoodRating() { return moodRating; }
    public void setMoodRating(int rating) { this.moodRating = rating; }
}