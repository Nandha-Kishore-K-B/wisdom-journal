package com.wisdomjournal.util;

import java.sql.*;

public class DatabaseUtil {
    private static final String DB_URL = "jdbc:sqlite:wisdom_journal.db";
    private static Connection connection = null;

    /**
     * Get database connection
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(DB_URL);

                Statement stmt = connection.createStatement();
                stmt.execute("PRAGMA foreign_keys = ON");
                stmt.close();
            }
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Database connection error:");
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Initialize database - create tables and sample data
     */
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("Initializing database...");

            // Create Users table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "username TEXT UNIQUE NOT NULL, " +
                            "full_name TEXT, " +
                            "email TEXT, " +
                            "created_date TEXT DEFAULT CURRENT_TIMESTAMP)"
            );

            // Create Habits table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS habits (" +
                            "habit_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "user_id INTEGER NOT NULL, " +
                            "habit_name TEXT NOT NULL, " +
                            "habit_description TEXT, " +
                            "category TEXT, " +
                            "frequency TEXT DEFAULT 'Daily', " +
                            "created_date TEXT DEFAULT CURRENT_TIMESTAMP, " +
                            "is_active INTEGER DEFAULT 1, " +
                            "FOREIGN KEY (user_id) REFERENCES users(user_id))"
            );

            // Create Habit Completions table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS habit_completions (" +
                            "completion_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "habit_id INTEGER NOT NULL, " +
                            "completion_date TEXT NOT NULL, " +
                            "completion_time TEXT, " +
                            "notes TEXT, " +
                            "FOREIGN KEY (habit_id) REFERENCES habits(habit_id), " +
                            "UNIQUE(habit_id, completion_date))"
            );

            // Create Journal Entries table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS journal_entries (" +
                            "entry_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "user_id INTEGER NOT NULL, " +
                            "entry_date TEXT NOT NULL, " +
                            "entry_type TEXT, " +
                            "morning_gratitude TEXT, " +
                            "morning_intentions TEXT, " +
                            "daily_wins TEXT, " +
                            "lessons_learned TEXT, " +
                            "tomorrow_priorities TEXT, " +
                            "mood_rating INTEGER, " +
                            "created_time TEXT DEFAULT CURRENT_TIMESTAMP, " +
                            "FOREIGN KEY (user_id) REFERENCES users(user_id), " +
                            "UNIQUE(user_id, entry_date, entry_type))"
            );

            // Create indexes
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_completions_habit " +
                    "ON habit_completions(habit_id, completion_date)");

            // Insert default user
            insertDefaultUser(conn);

            // Insert sample habits
            insertSampleHabits(conn);

            System.out.println("✓ Database initialized successfully!\n");

        } catch (SQLException e) {
            System.err.println("Database initialization error:");
            e.printStackTrace();
        }
    }

    private static void insertDefaultUser(Connection conn) throws SQLException {
        String checkUser = "SELECT COUNT(*) FROM users WHERE username = 'demo'";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(checkUser);

        if (rs.next() && rs.getInt(1) == 0) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO users (username, full_name, email) VALUES (?, ?, ?)");
            pstmt.setString(1, "demo");
            pstmt.setString(2, "Demo User");
            pstmt.setString(3, "demo@wisdomjournal.com");
            pstmt.executeUpdate();
            System.out.println("✓ Default user created (username: demo)");
        }
    }

    private static void insertSampleHabits(Connection conn) throws SQLException {
        String checkHabits = "SELECT COUNT(*) FROM habits";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(checkHabits);

        if (rs.next() && rs.getInt(1) == 0) {
            String[][] sampleHabits = {
                    {"Morning Meditation", "5 minutes of mindfulness", "Health", "Daily"},
                    {"Reading", "Read 10 pages daily", "Learning", "Daily"},
                    {"Exercise", "30 minutes workout", "Health", "Weekdays"},
                    {"Journaling", "Write morning journal", "Productivity", "Daily"},
                    {"Water Intake", "Drink 8 glasses", "Health", "Daily"}
            };

            PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO habits (user_id, habit_name, habit_description, category, frequency) " +
                            "VALUES (1, ?, ?, ?, ?)");

            for (String[] habit : sampleHabits) {
                pstmt.setString(1, habit[0]);
                pstmt.setString(2, habit[1]);
                pstmt.setString(3, habit[2]);
                pstmt.setString(4, habit[3]);
                pstmt.executeUpdate();
            }

            System.out.println("✓ Sample habits created (5 habits)");
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}