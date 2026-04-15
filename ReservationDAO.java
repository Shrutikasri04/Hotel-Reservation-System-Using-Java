package com.hotel.dao;

import com.hotel.model.Reservation;
import com.hotel.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ReservationDAO.java
 * Data Access Object for Reservation operations using JDBC.
 * Uses transactions for booking to prevent double-booking.
 */
public class ReservationDAO {

    // ── CREATE (with transaction) ─────────────────────────────────────────────

    public boolean createReservation(Reservation res) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // BEGIN TRANSACTION

            // 1. Lock & verify room is still available for these dates
            String checkSql = """
                SELECT COUNT(*) FROM reservations
                WHERE room_id = ?
                  AND status NOT IN ('CANCELLED','CHECKED_OUT')
                  AND check_in_date < ?
                  AND check_out_date > ?
                """;
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setInt(1, res.getRoomId());
                checkPs.setDate(2, Date.valueOf(res.getCheckOutDate()));
                checkPs.setDate(3, Date.valueOf(res.getCheckInDate()));
                ResultSet checkRs = checkPs.executeQuery();
                checkRs.next();
                if (checkRs.getInt(1) > 0) {
                    conn.rollback();
                    throw new SQLException("❌ Room is already booked for selected dates!");
                }
            }

            // 2. Insert reservation
            String insertSql = """
                INSERT INTO reservations
                    (guest_id, room_id, check_in_date, check_out_date, num_guests,
                     total_amount, status, special_requests)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, res.getGuestId());
                ps.setInt(2, res.getRoomId());
                ps.setDate(3, Date.valueOf(res.getCheckInDate()));
                ps.setDate(4, Date.valueOf(res.getCheckOutDate()));
                ps.setInt(5, res.getNumGuests());
                ps.setBigDecimal(6, res.getTotalAmount());
                ps.setString(7, res.getStatus().name());
                ps.setString(8, res.getSpecialRequests());

                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) res.setReservationId(keys.getInt(1));
            }

            conn.commit(); // COMMIT TRANSACTION
            System.out.println("✅ Reservation created: #" + res.getReservationId());
            return true;

        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.setAutoCommit(true);
        }
    }

    // ── READ ALL ──────────────────────────────────────────────────────────────

    public List<Reservation> getAllReservations() throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = """
            SELECT r.*, CONCAT(g.first_name,' ',g.last_name) AS guest_name,
                   rm.room_number, rm.room_type
            FROM reservations r
            JOIN guests g  ON r.guest_id = g.guest_id
            JOIN rooms rm  ON r.room_id  = rm.room_id
            ORDER BY r.booked_at DESC
            """;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── READ BY ID ────────────────────────────────────────────────────────────

    public Reservation getReservationById(int id) throws SQLException {
        String sql = """
            SELECT r.*, CONCAT(g.first_name,' ',g.last_name) AS guest_name,
                   rm.room_number, rm.room_type
            FROM reservations r
            JOIN guests g  ON r.guest_id = g.guest_id
            JOIN rooms rm  ON r.room_id  = rm.room_id
            WHERE r.reservation_id = ?
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // ── READ BY GUEST ─────────────────────────────────────────────────────────

    public List<Reservation> getReservationsByGuest(int guestId) throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = """
            SELECT r.*, CONCAT(g.first_name,' ',g.last_name) AS guest_name,
                   rm.room_number, rm.room_type
            FROM reservations r
            JOIN guests g  ON r.guest_id = g.guest_id
            JOIN rooms rm  ON r.room_id  = rm.room_id
            WHERE r.guest_id = ?
            ORDER BY r.check_in_date DESC
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── UPDATE STATUS ─────────────────────────────────────────────────────────

    public boolean updateStatus(int reservationId, Reservation.Status status) throws SQLException {
        String sql = "UPDATE reservations SET status = ? WHERE reservation_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, reservationId);
            boolean success = ps.executeUpdate() > 0;
            if (success) System.out.println("✅ Reservation #" + reservationId + " → " + status);
            return success;
        }
    }

    // ── CANCEL ────────────────────────────────────────────────────────────────

    public boolean cancelReservation(int reservationId) throws SQLException {
        return updateStatus(reservationId, Reservation.Status.CANCELLED);
    }

    // ── TODAY'S CHECK-INS ─────────────────────────────────────────────────────

    public List<Reservation> getTodaysCheckIns() throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = """
            SELECT r.*, CONCAT(g.first_name,' ',g.last_name) AS guest_name,
                   rm.room_number, rm.room_type
            FROM reservations r
            JOIN guests g  ON r.guest_id = g.guest_id
            JOIN rooms rm  ON r.room_id  = rm.room_id
            WHERE r.check_in_date = CURDATE()
              AND r.status IN ('PENDING','CONFIRMED')
            """;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── ROW MAPPER ────────────────────────────────────────────────────────────

    private Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setReservationId(rs.getInt("reservation_id"));
        r.setGuestId(rs.getInt("guest_id"));
        r.setRoomId(rs.getInt("room_id"));
        r.setCheckInDate(rs.getDate("check_in_date").toLocalDate());
        r.setCheckOutDate(rs.getDate("check_out_date").toLocalDate());
        r.setNumGuests(rs.getInt("num_guests"));
        r.setTotalAmount(rs.getBigDecimal("total_amount"));
        r.setStatus(Reservation.Status.valueOf(rs.getString("status")));
        r.setSpecialRequests(rs.getString("special_requests"));
        try { r.setGuestName(rs.getString("guest_name")); } catch (SQLException ignored) {}
        try { r.setRoomNumber(rs.getString("room_number")); } catch (SQLException ignored) {}
        try { r.setRoomType(rs.getString("room_type")); }   catch (SQLException ignored) {}
        return r;
    }
}
