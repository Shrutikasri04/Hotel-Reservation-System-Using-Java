package com.hotel.dao;

import com.hotel.model.Room;
import com.hotel.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * RoomDAO.java
 * Data Access Object for Room operations using JDBC
 */
public class RoomDAO {

    // ── CREATE ────────────────────────────────────────────────────────────────

    public boolean addRoom(Room room) throws SQLException {
        String sql = "INSERT INTO rooms (room_number, room_type, price_per_night, capacity, amenities) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, room.getRoomNumber());
            ps.setString(2, room.getRoomType().name());
            ps.setBigDecimal(3, room.getPricePerNight());
            ps.setInt(4, room.getCapacity());
            ps.setString(5, room.getAmenities());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) room.setRoomId(keys.getInt(1));
                System.out.println("✅ Room added: " + room);
                return true;
            }
        }
        return false;
    }

    // ── READ ALL ──────────────────────────────────────────────────────────────

    public List<Room> getAllRooms() throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms ORDER BY room_number";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) rooms.add(mapRow(rs));
        }
        return rooms;
    }

    // ── READ AVAILABLE (with date check) ──────────────────────────────────────

    public List<Room> getAvailableRooms(LocalDate checkIn, LocalDate checkOut) throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = """
            SELECT r.* FROM rooms r
            WHERE r.is_available = TRUE
              AND r.room_id NOT IN (
                  SELECT res.room_id FROM reservations res
                  WHERE res.status NOT IN ('CANCELLED', 'CHECKED_OUT')
                    AND res.check_in_date  < ?
                    AND res.check_out_date > ?
              )
            ORDER BY r.price_per_night
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(checkOut));
            ps.setDate(2, Date.valueOf(checkIn));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rooms.add(mapRow(rs));
            }
        }
        return rooms;
    }

    // ── READ BY ID ────────────────────────────────────────────────────────────

    public Room getRoomById(int roomId) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    public boolean updateRoom(Room room) throws SQLException {
        String sql = "UPDATE rooms SET room_type=?, price_per_night=?, capacity=?, amenities=?, is_available=? " +
                     "WHERE room_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getRoomType().name());
            ps.setBigDecimal(2, room.getPricePerNight());
            ps.setInt(3, room.getCapacity());
            ps.setString(4, room.getAmenities());
            ps.setBoolean(5, room.isAvailable());
            ps.setInt(6, room.getRoomId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── UPDATE AVAILABILITY ───────────────────────────────────────────────────

    public boolean updateAvailability(int roomId, boolean available) throws SQLException {
        String sql = "UPDATE rooms SET is_available = ? WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setInt(2, roomId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    public boolean deleteRoom(int roomId) throws SQLException {
        String sql = "DELETE FROM rooms WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── ROW MAPPER ────────────────────────────────────────────────────────────

    private Room mapRow(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setRoomId(rs.getInt("room_id"));
        room.setRoomNumber(rs.getString("room_number"));
        room.setRoomType(Room.RoomType.valueOf(rs.getString("room_type")));
        room.setPricePerNight(rs.getBigDecimal("price_per_night"));
        room.setCapacity(rs.getInt("capacity"));
        room.setAmenities(rs.getString("amenities"));
        room.setAvailable(rs.getBoolean("is_available"));
        return room;
    }
}
