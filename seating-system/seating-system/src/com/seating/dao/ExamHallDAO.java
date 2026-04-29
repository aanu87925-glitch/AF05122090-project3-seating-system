package com.seating.dao;

import com.seating.db.DBConnection;
import com.seating.model.ExamHall;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExamHallDAO {

    public int addHall(ExamHall h) throws SQLException {
        String sql = "INSERT INTO exam_hall (hall_name, location, capacity) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, h.getHallName());
            ps.setString(2, h.getLocation());
            ps.setInt(3, h.getCapacity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean deleteHall(int hallId) throws SQLException {
        String sql = "DELETE FROM exam_hall WHERE hall_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, hallId);
            return ps.executeUpdate() > 0;
        }
    }

    public ExamHall findById(int hallId) throws SQLException {
        String sql = "SELECT * FROM exam_hall WHERE hall_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, hallId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<ExamHall> findAll() throws SQLException {
        List<ExamHall> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st   = con.createStatement();
             ResultSet rs   = st.executeQuery("SELECT * FROM exam_hall ORDER BY hall_name")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private ExamHall mapRow(ResultSet rs) throws SQLException {
        ExamHall h = new ExamHall();
        h.setHallId(rs.getInt("hall_id"));
        h.setHallName(rs.getString("hall_name"));
        h.setLocation(rs.getString("location"));
        h.setCapacity(rs.getInt("capacity"));
        return h;
    }
}
