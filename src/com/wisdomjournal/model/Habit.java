package com.wisdomjournal.model;

import java.time.LocalDate;
import java.util.*;

public class Habit {
    private int habitId;
    private int userId;
    private String habitName;
    private String description;
    private String category;
    private String frequency; // Daily, Weekly, Weekdays
    private boolean isActive;
    private LocalDate createdDate;

    // Calculated fields
    private int currentStreak;
    private int longestStreak;
    private double completionRate;

    public Habit(int habitId, int userId, String habitName, String description,
                 String category, String frequency) {
        this.habitId = habitId;
        this.userId = userId;
        this.habitName = habitName;
        this.description = description;
        this.category = category;
        this.frequency = frequency;
        this.isActive = true;
        this.createdDate = LocalDate.now();
    }

    /**
     * Check if habit should be done today
     */
    public boolean isScheduledForToday() {
        LocalDate today = LocalDate.now();

        switch (frequency) {
            case "Daily":
                return true;
            case "Weekdays":
                return today.getDayOfWeek().getValue() <= 5;
            case "Weekends":
                return today.getDayOfWeek().getValue() > 5;
            default:
                return false;
        }
    }

    /**
     * Calculate streak based on completion dates
     */
    public int calculateStreak(List<LocalDate> completionDates) {
        if (completionDates.isEmpty()) return 0;

        completionDates.sort(Comparator.reverseOrder());

        int streak = 0;
        LocalDate checkDate = LocalDate.now();

        // Allow today or yesterday
        if (!completionDates.contains(checkDate)) {
            checkDate = checkDate.minusDays(1);
            if (!completionDates.contains(checkDate)) {
                return 0;
            }
        }

        // Count consecutive days
        while (completionDates.contains(checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);

            if (checkDate.isBefore(createdDate)) break;
        }

        return streak;
    }

    // Getters and Setters
    public int getHabitId() { return habitId; }
    public String getHabitName() { return habitName; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getFrequency() { return frequency; }
    public boolean isActive() { return isActive; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int streak) { this.currentStreak = streak; }

    public int getLongestStreak() { return longestStreak; }
    public void setLongestStreak(int streak) { this.longestStreak = streak; }

    public double getCompletionRate() { return completionRate; }
    public void setCompletionRate(double rate) { this.completionRate = rate; }

    @Override
    public String toString() {
        return String.format("%s (Streak: %d days, Rate: %.1f%%)",
                habitName, currentStreak, completionRate);
    }
}