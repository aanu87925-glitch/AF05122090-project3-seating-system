package com.seating.dao;

import com.seating.db.DBConnection;
import com.seating.model.SeatingAllocation;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SeatingDAO {

    public int allocate(SeatingAllocation a) throws SQLException {
        String sql = "INSERT INTO seating_allocation (student_id, hall_id, seat_number, exam_date) " +
                     "VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getStudentId());
            ps.setInt(2, a.getHallId());
            ps.setInt(3, a.getSeatNumber());
            ps.setDate(4, Date.valueOf(a.getExamDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean deleteAllocation(int seatId) throws SQLException {
        String sql = "DELETE FROM seating_allocation WHERE seat_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, seatId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateAllocation(int seatId, int newHallId, int newSeatNumber) throws SQLException {
        String sql = "UPDATE seating_allocation SET hall_id = ?, seat_number = ? WHERE seat_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, newHallId);
            ps.setInt(2, newSeatNumber);
            ps.setInt(3, seatId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Number of seats already taken in a given hall on a given date. */
    public int countAllocatedInHall(int hallId, LocalDate date) throws SQLException {
        String sql = "SELECT COUNT(*) FROM seating_allocation WHERE hall_id = ? AND exam_date = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, hallId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Get the next available seat number in a hall (1..capacity). Returns -1 if full. */
    public int nextAvailableSeat(int hallId, int capacity, LocalDate date) throws SQLException {
        String sql = "SELECT seat_number FROM seating_allocation " +
                     "WHERE hall_id = ? AND exam_date = ? ORDER BY seat_number";
        boolean[] taken = new boolean[capacity + 1];   // 1-based
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, hallId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int n = rs.getInt(1);
                    if (n >= 1 && n <= capacity) taken[n] = true;
                }
            }
        }
        for (int i = 1; i <= capacity; i++) if (!taken[i]) return i;
        return -1;
    }

    public SeatingAllocation findByStudentAndDate(int studentId, LocalDate date) throws SQLException {
        String sql = baseSelect() + " WHERE sa.student_id = ? AND sa.exam_date = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<SeatingAllocation> findByHall(int hallId, LocalDate date) throws SQLException {
        return queryList(baseSelect() + " WHERE sa.hall_id = ? AND sa.exam_date = ? ORDER BY sa.seat_number",
                         hallId, date);
    }

    public List<SeatingAllocation> findByDate(LocalDate date) throws SQLException {
        List<SeatingAllocation> list = new ArrayList<>();
        String sql = baseSelect() + " WHERE sa.exam_date = ? ORDER BY h.hall_name, sa.seat_number";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** True if a student is already allocated for that exam date. */
    public boolean isStudentAllocated(int studentId, LocalDate date) throws SQLException {
        String sql = "SELECT 1 FROM seating_allocation WHERE student_id = ? AND exam_date = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Atomically swap the (hall, seat) of two allocations. Uses a transaction
     * and a temporary seat to avoid violating the UNIQUE(hall, seat, date) key.
     */
    public boolean swapSeats(int seatIdA, int seatIdB) throws SQLException {
        String fetch  = "SELECT seat_id, hall_id, seat_number, exam_date FROM seating_allocation WHERE seat_id = ?";
        String update = "UPDATE seating_allocation SET hall_id = ?, seat_number = ? WHERE seat_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement fetchPs = con.prepareStatement(fetch);
                 PreparedStatement updPs   = con.prepareStatement(update)) {

                int hallA = -1, seatA = -1, hallB = -1, seatB = -1;
                LocalDate dateA = null, dateB = null;

                fetchPs.setInt(1, seatIdA);
                try (ResultSet rs = fetchPs.executeQuery()) {
                    if (!rs.next()) { con.rollback(); return false; }
                    hallA = rs.getInt("hall_id");
                    seatA = rs.getInt("seat_number");
                    dateA = rs.getDate("exam_date").toLocalDate();
                }
                fetchPs.setInt(1, seatIdB);
                try (ResultSet rs = fetchPs.executeQuery()) {
                    if (!rs.next()) { con.rollback(); return false; }
                    hallB = rs.getInt("hall_id");
                    seatB = rs.getInt("seat_number");
                    dateB = rs.getDate("exam_date").toLocalDate();
                }

                if (!dateA.equals(dateB)) { con.rollback(); return false; }

                // Park A on a temporary seat number to free its slot, then swap.
                int tempSeat = -seatIdA;   // negative number guaranteed unique
                updPs.setInt(1, hallA);  updPs.setInt(2, tempSeat); updPs.setInt(3, seatIdA); updPs.executeUpdate();
                updPs.setInt(1, hallA);  updPs.setInt(2, seatA);    updPs.setInt(3, seatIdB); updPs.executeUpdate();
                updPs.setInt(1, hallB);  updPs.setInt(2, seatB);    updPs.setInt(3, seatIdA); updPs.executeUpdate();

                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // ---- helpers --------------------------------------------------------

    private String baseSelect() {
        return "SELECT sa.seat_id, sa.student_id, sa.hall_id, sa.seat_number, sa.exam_date, " +
               "       s.roll_no, s.name AS student_name, s.department, h.hall_name " +
               "FROM seating_allocation sa " +
               "JOIN student   s ON sa.student_id = s.student_id " +
               "JOIN exam_hall h ON sa.hall_id    = h.hall_id";
    }

    private List<SeatingAllocation> queryList(String sql, int hallId, LocalDate date) throws SQLException {
        List<SeatingAllocation> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, hallId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private SeatingAllocation mapRow(ResultSet rs) throws SQLException {
        SeatingAllocation a = new SeatingAllocation();
        a.setSeatId(rs.getInt("seat_id"));
        a.setStudentId(rs.getInt("student_id"));
        a.setHallId(rs.getInt("hall_id"));
        a.setSeatNumber(rs.getInt("seat_number"));
        Date d = rs.getDate("exam_date");
        if (d != null) a.setExamDate(d.toLocalDate());
        a.setRollNo(rs.getString("roll_no"));
        a.setStudentName(rs.getString("student_name"));
        a.setDepartment(rs.getString("department"));
        a.setHallName(rs.getString("hall_name"));
        return a;
    }
}
