package com.wisdomjournal.main;

import com.wisdomjournal.model.Habit;
import com.wisdomjournal.service.HabitService;
import com.wisdomjournal.util.DatabaseUtil;
import java.time.LocalDate;
import java.util.*;

public class WisdomJournalApp {
    private static Scanner scanner = new Scanner(System.in);
    private static HabitService habitService = new HabitService();
    private static int currentUserId = 1; // Demo user

    public static void main(String[] args) {
        // Initialize database
        DatabaseUtil.initializeDatabase();

        System.out.println("╔════════════════════════════════════════════════╗");
        System.out.println("║     WISDOM JOURNAL & HABIT TRACKER             ║");
        System.out.println("║   Build Better Habits. Live Better Life.       ║");
        System.out.println("╚════════════════════════════════════════════════╝\n");

        showDailyQuote();

        boolean running = true;

        while (running) {
            displayMainMenu();
            int choice = getIntInput("👉 Enter your choice: ");

            switch (choice) {
                case 1:
                    viewDashboard();
                    break;
                case 2:
                    completeHabit();
                    break;
                case 3:
                    viewHabitStreaks();
                    break;
                case 4:
                    addNewHabit();
                    break;
                case 5:
                    viewTodaysPending();
                    break;
                case 0:
                    running = false;
                    System.out.println("\n✨ Keep building! See you tomorrow! 🌟\n");
                    DatabaseUtil.closeConnection();
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
        }
    }

    private static void displayMainMenu() {
        System.out.println("\n┌────────────── MAIN MENU ──────────────┐");
        System.out.println("│                                        │");
        System.out.println("│  1. 📊 Dashboard                       │");
        System.out.println("│  2. ✅ Complete Habit                  │");
        System.out.println("│  3. 🔥 View Habit Streaks              │");
        System.out.println("│  4. ➕ Add New Habit                   │");
        System.out.println("│  5. 📋 Today's Pending Habits          │");
        System.out.println("│  0. 🚪 Exit                            │");
        System.out.println("│                                        │");
        System.out.println("└────────────────────────────────────────┘");
    }

    private static void viewDashboard() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║              YOUR DASHBOARD                      ║");
        System.out.println("║          " + LocalDate.now() + "                      ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        // Habit score
        double habitScore = habitService.calculateHabitScore(currentUserId);

        System.out.println("\n🎯 YOUR HABIT SCORE");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        displayProgressBar(habitScore);
        System.out.printf("   %.1f / 100\n", habitScore);

        if (habitScore >= 80) {
            System.out.println("   Status: 🚀 EXCELLENT! You're crushing it!");
        } else if (habitScore >= 60) {
            System.out.println("   Status: 💪 GOOD! Keep pushing!");
        } else if (habitScore >= 40) {
            System.out.println("   Status: 📚 BUILDING... Stay consistent!");
        } else {
            System.out.println("   Status: 🌱 STARTING... Let's go!");
        }

        // Pending habits
        List<Habit> pending = habitService.getTodaysPendingHabits(currentUserId);

        System.out.println("\n📋 PENDING TODAY");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        if (pending.isEmpty()) {
            System.out.println("   ✓ All habits completed! Great job! 🎉");
        } else {
            System.out.println("   ⚠️  " + pending.size() + " habit(s) pending");
            for (Habit h : pending) {
                System.out.println("   • " + h.getHabitName());
            }
        }
    }

    private static void completeHabit() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║              COMPLETE HABIT                      ║");
        System.out.println("╚══════════════════════════════════════════════════╝\n");

        // Show pending habits
        List<Habit> pending = habitService.getTodaysPendingHabits(currentUserId);

        if (pending.isEmpty()) {
            System.out.println("✓ All habits completed for today! 🎉\n");
            return;
        }

        System.out.println("Pending habits:");
        for (int i = 0; i < pending.size(); i++) {
            Habit h = pending.get(i);
            System.out.printf("%d. %s - %s\n", i + 1, h.getHabitName(), h.getDescription());
        }

        int choice = getIntInput("\nSelect habit (1-" + pending.size() + "): ");

        if (choice < 1 || choice > pending.size()) {
            System.out.println("❌ Invalid choice!");
            return;
        }

        Habit selectedHabit = pending.get(choice - 1);

        System.out.print("Add notes (optional, press Enter to skip): ");
        scanner.nextLine(); // consume newline
        String notes = scanner.nextLine();

        habitService.completeHabit(selectedHabit.getHabitId(), notes);
    }

    private static void viewHabitStreaks() {
        List<Habit> habits = habitService.getHabitsWithStreaks(currentUserId);

        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║              HABIT STREAKS                       ║");
        System.out.println("╚══════════════════════════════════════════════════╝\n");

        if (habits.isEmpty()) {
            System.out.println("   No habits found. Add some habits to get started!\n");
            return;
        }

        System.out.println("┌────────────────────────────┬──────────┬──────────┐");
        System.out.println("│ Habit                      │ Streak   │ Rate     │");
        System.out.println("├────────────────────────────┼──────────┼──────────┤");

        for (Habit habit : habits) {
            String streakIcon = habit.getCurrentStreak() >= 7 ? "🔥" : "  ";

            System.out.printf("│ %-26s │ %s%-6d │ %6.1f%% │\n",
                    truncate(habit.getHabitName(), 26),
                    streakIcon,
                    habit.getCurrentStreak(),
                    habit.getCompletionRate());
        }

        System.out.println("└────────────────────────────┴──────────┴──────────┘");
    }

    private static void addNewHabit() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║              ADD NEW HABIT                       ║");
        System.out.println("╚══════════════════════════════════════════════════╝\n");

        scanner.nextLine(); // consume newline

        System.out.print("Habit name: ");
        String name = scanner.nextLine();

        System.out.print("Description: ");
        String description = scanner.nextLine();

        System.out.print("Category (Health/Productivity/Learning/Other): ");
        String category = scanner.nextLine();

        System.out.println("\nFrequency options:");
        System.out.println("1. Daily");
        System.out.println("2. Weekdays");
        System.out.println("3. Weekends");

        int freqChoice = getIntInput("Choose frequency (1-3): ");
        String frequency = switch (freqChoice) {
            case 1 -> "Daily";
            case 2 -> "Weekdays";
            case 3 -> "Weekends";
            default -> "Daily";
        };

        boolean success = habitService.addNewHabit(name, description, category, frequency);

        if (success) {
            System.out.println("\n✓ Habit added successfully! 🎉");
        } else {
            System.out.println("\n❌ Failed to add habit.");
        }
    }

    private static void viewTodaysPending() {
        List<Habit> pending = habitService.getTodaysPendingHabits(currentUserId);

        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║          TODAY'S PENDING HABITS                  ║");
        System.out.println("╚══════════════════════════════════════════════════╝\n");

        if (pending.isEmpty()) {
            System.out.println("   ✓ All habits completed! Take a break! 😊\n");
            return;
        }

        System.out.println("You have " + pending.size() + " habit(s) to complete:\n");

        for (int i = 0; i < pending.size(); i++) {
            Habit h = pending.get(i);
            System.out.printf("%d. [ ] %s\n", i + 1, h.getHabitName());
            System.out.printf("    %s (%s)\n", h.getDescription(), h.getCategory());
        }

        System.out.println("\n💡 Tip: Complete them one by one for best results!");
    }

    private static void displayProgressBar(double percentage) {
        int filled = (int) (percentage / 5); // 20 bars for 100%
        int empty = 20 - filled;

        System.out.print("   [");
        System.out.print("█".repeat(Math.max(0, filled)));
        System.out.print("░".repeat(Math.max(0, empty)));
        System.out.print("]");
    }

    private static void showDailyQuote() {
        String[] quotes = {
                "\"You do not rise to the level of your goals. You fall to the level of your systems.\" - James Clear",
                "\"All big things come from small beginnings.\" - James Clear",
                "\"Own your morning. Elevate your life.\" - Robin Sharma",
                "\"Consistency beats intensity.\"",
                "\"The secret of getting ahead is getting started.\""
        };

        Random random = new Random();
        System.out.println("💡 " + quotes[random.nextInt(quotes.length)] + "\n");
    }

    private static String truncate(String str, int length) {
        if (str == null) return "";
        return str.length() > length ? str.substring(0, length - 2) + ".." : str;
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("❌ Invalid input. " + prompt);
            scanner.next();
        }
        return scanner.nextInt();
    }
}