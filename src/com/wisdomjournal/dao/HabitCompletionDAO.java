package com.wisdomjournal.dao;

import com.wisdomjournal.model.HabitCompletion;
import com.wisdomjournal.util.DatabaseUtil;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class HabitCompletionDAO {

    public boolean markComplete(int habitId, LocalDate date, String notes) {
        String query = "INSERT OR REPLACE INTO habit_completions " +
                "(habit_id, completion_date, completion_time, notes) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, habitId);
            pstmt.setString(2, date.toString());
            pstmt.setString(3, LocalDate.now().toString());
            pstmt.setString(4, notes);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<LocalDate> getCompletionDates(int habitId) {
        List<LocalDate> dates = new ArrayList<>();
        String query = "SELECT completion_date FROM habit_completions " +
                "WHERE habit_id = ? ORDER BY completion_date DESC";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, habitId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                dates.add(LocalDate.parse(rs.getString("completion_date")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dates;
    }

    public boolean isCompletedToday(int habitId) {
        String query = "SELECT COUNT(*) FROM habit_completions " +
                "WHERE habit_id = ? AND completion_date = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, habitId);
            pstmt.setString(2, LocalDate.now().toString());
            ResultSet rs = pstmt.executeQuery();

            return rs.next() && rs.getInt(1) > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}