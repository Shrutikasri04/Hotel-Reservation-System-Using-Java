package com.hotel.dao;

import com.hotel.model.Guest;
import com.hotel.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * GuestDAO.java
 * Data Access Object for Guest operations using JDBC
 */
public class GuestDAO {

    // ── CREATE ────────────────────────────────────────────────────────────────

    public boolean addGuest(Guest guest) throws SQLException {
        String sql = "INSERT INTO guests (first_name, last_name, email, phone, id_proof_type, id_proof_number, address) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, guest.getFirstName());
            ps.setString(2, guest.getLastName());
            ps.setString(3, guest.getEmail());
            ps.setString(4, guest.getPhone());
            ps.setString(5, guest.getIdProofType().name());
            ps.setString(6, guest.getIdProofNumber());
            ps.setString(7, guest.getAddress());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) guest.setGuestId(keys.getInt(1));
                System.out.println("✅ Guest registered: " + guest);
                return true;
            }
        }
        return false;
    }

    // ── READ ALL ──────────────────────────────────────────────────────────────

    public List<Guest> getAllGuests() throws SQLException {
        List<Guest> guests = new ArrayList<>();
        String sql = "SELECT * FROM guests ORDER BY last_name, first_name";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) guests.add(mapRow(rs));
        }
        return guests;
    }

    // ── READ BY ID ────────────────────────────────────────────────────────────

    public Guest getGuestById(int guestId) throws SQLException {
        String sql = "SELECT * FROM guests WHERE guest_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // ── READ BY EMAIL ─────────────────────────────────────────────────────────

    public Guest getGuestByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM guests WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // ── SEARCH ────────────────────────────────────────────────────────────────

    public List<Guest> searchGuests(String keyword) throws SQLException {
        List<Guest> guests = new ArrayList<>();
        String sql = "SELECT * FROM guests WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ? OR phone LIKE ?";
        String pattern = "%" + keyword + "%";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) guests.add(mapRow(rs));
            }
        }
        return guests;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    public boolean updateGuest(Guest guest) throws SQLException {
        String sql = "UPDATE guests SET first_name=?, last_name=?, email=?, phone=?, address=? WHERE guest_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, guest.getFirstName());
            ps.setString(2, guest.getLastName());
            ps.setString(3, guest.getEmail());
            ps.setString(4, guest.getPhone());
            ps.setString(5, guest.getAddress());
            ps.setInt(6, guest.getGuestId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    public boolean deleteGuest(int guestId) throws SQLException {
        String sql = "DELETE FROM guests WHERE guest_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── ROW MAPPER ────────────────────────────────────────────────────────────

    private Guest mapRow(ResultSet rs) throws SQLException {
        Guest g = new Guest();
        g.setGuestId(rs.getInt("guest_id"));
        g.setFirstName(rs.getString("first_name"));
        g.setLastName(rs.getString("last_name"));
        g.setEmail(rs.getString("email"));
        g.setPhone(rs.getString("phone"));
        g.setIdProofType(Guest.IdProofType.valueOf(rs.getString("id_proof_type")));
        g.setIdProofNumber(rs.getString("id_proof_number"));
        g.setAddress(rs.getString("address"));
        return g;
    }
}
