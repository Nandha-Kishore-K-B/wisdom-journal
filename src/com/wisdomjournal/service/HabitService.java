package com.wisdomjournal.service;

import com.wisdomjournal.dao.HabitDAO;
import com.wisdomjournal.dao.HabitCompletionDAO;
import com.wisdomjournal.model.Habit;
import java.time.LocalDate;
import java.util.*;

public class HabitService {
    private HabitDAO habitDAO;
    private HabitCompletionDAO completionDAO;

    public HabitService() {
        this.habitDAO = new HabitDAO();
        this.completionDAO = new HabitCompletionDAO();
    }

    /**
     * Get today's pending habits
     */
    public List<Habit> getTodaysPendingHabits(int userId) {
        List<Habit> allHabits = habitDAO.getAllActiveHabits(userId);
        List<Habit> pending = new ArrayList<>();

        for (Habit habit : allHabits) {
            if (habit.isScheduledForToday() &&
                    !completionDAO.isCompletedToday(habit.getHabitId())) {
                pending.add(habit);
            }
        }

        return pending;
    }

    /**
     * Get all habits with calculated streaks
     */
    public List<Habit> getHabitsWithStreaks(int userId) {
        List<Habit> habits = habitDAO.getAllActiveHabits(userId);

        for (Habit habit : habits) {
            // Get completion dates
            List<LocalDate> completions = completionDAO.getCompletionDates(habit.getHabitId());

            // Calculate streak
            int currentStreak = habit.calculateStreak(completions);
            habit.setCurrentStreak(currentStreak);

            // Calculate completion rate (last 30 days)
            double rate = calculateCompletionRate(completions, 30);
            habit.setCompletionRate(rate);
        }

        // Sort by streak (highest first)
        habits.sort((h1, h2) -> Integer.compare(h2.getCurrentStreak(), h1.getCurrentStreak()));

        return habits;
    }

    /**
     * Complete a habit
     */
    public boolean completeHabit(int habitId, String notes) {
        if (completionDAO.isCompletedToday(habitId)) {
            System.out.println("❌ Habit already completed today!");
            return false;
        }

        boolean success = completionDAO.markComplete(habitId, LocalDate.now(), notes);

        if (success) {
            // Check for milestone
            Habit habit = habitDAO.getHabitById(habitId);
            List<LocalDate> completions = completionDAO.getCompletionDates(habitId);
            int streak = habit.calculateStreak(completions);

            System.out.println("✓ Habit completed!");
            checkMilestone(streak, habit.getHabitName());
        }

        return success;
    }

    /**
     * Calculate overall habit score
     */
    public double calculateHabitScore(int userId) {
        List<Habit> habits = getHabitsWithStreaks(userId);

        if (habits.isEmpty()) return 0;

        double totalRate = habits.stream()
                .mapToDouble(Habit::getCompletionRate)
                .sum();

        return totalRate / habits.size();
    }

    /**
     * Add new habit
     */
    public boolean addNewHabit(String name, String description, String category, String frequency) {
        Habit newHabit = new Habit(0, 1, name, description, category, frequency);
        return habitDAO.addHabit(newHabit);
    }

    private double calculateCompletionRate(List<LocalDate> completions, int days) {
        LocalDate startDate = LocalDate.now().minusDays(days);
        LocalDate endDate = LocalDate.now();

        int totalDays = days;
        int completedDays = 0;

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            if (completions.contains(date)) {
                completedDays++;
            }
        }

        return (completedDays * 100.0) / totalDays;
    }

    private void checkMilestone(int streak, String habitName) {
        if (streak == 7) {
            System.out.println("🎉 1 WEEK STREAK for " + habitName + "!");
        } else if (streak == 21) {
            System.out.println("🏆 21 DAYS! Habit forming in progress!");
        } else if (streak == 30) {
            System.out.println("⭐ 30 DAY STREAK! Incredible consistency!");
        } else if (streak == 66) {
            System.out.println("💎 66 DAYS! Scientifically proven habit formed!");
        }
    }
}