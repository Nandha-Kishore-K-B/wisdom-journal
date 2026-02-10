package com.wisdomjournal.model;

import java.time.LocalDate;

public class HabitCompletion {
    private int completionId;
    private int habitId;
    private LocalDate completionDate;
    private String completionTime;
    private String notes;

    public HabitCompletion(int completionId, int habitId, LocalDate completionDate,
                           String completionTime, String notes) {
        this.completionId = completionId;
        this.habitId = habitId;
        this.completionDate = completionDate;
        this.completionTime = completionTime;
        this.notes = notes;
    }

    // Getters
    public int getCompletionId() { return completionId; }
    public int getHabitId() { return habitId; }
    public LocalDate getCompletionDate() { return completionDate; }
    public String getCompletionTime() { return completionTime; }
    public String getNotes() { return notes; }
}