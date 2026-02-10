package com.wisdomjournal.dao;

import com.wisdomjournal.model.Habit;
import com.wisdomjournal.util.DatabaseUtil;
import java.sql.*;
import java.util.*;

public class HabitDAO {

    public List<Habit> getAllActiveHabits(int userId) {
        List<Habit> habits = new ArrayList<>();
        String query = "SELECT * FROM habits WHERE user_id = ? AND is_active = 1";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                habits.add(extractHabitFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return habits;
    }

    public Habit getHabitById(int habitId) {
        String query = "SELECT * FROM habits WHERE habit_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, habitId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractHabitFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addHabit(Habit habit) {
        String query = "INSERT INTO habits (user_id, habit_name, habit_description, " +
                "category, frequency) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, 1); // Default user
            pstmt.setString(2, habit.getHabitName());
            pstmt.setString(3, habit.getDescription());
            pstmt.setString(4, habit.getCategory());
            pstmt.setString(5, habit.getFrequency());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Habit extractHabitFromResultSet(ResultSet rs) throws SQLException {
        return new Habit(
                rs.getInt("habit_id"),
                rs.getInt("user_id"),
                rs.getString("habit_name"),
                rs.getString("habit_description"),
                rs.getString("category"),
                rs.getString("frequency")
        );
    }
}