package com.hotel.service;

import com.hotel.dao.GuestDAO;
import com.hotel.dao.ReservationDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Guest;
import com.hotel.model.Reservation;
import com.hotel.model.Room;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * ReservationService.java
 * Business logic layer for the Hotel Reservation System.
 * Coordinates RoomDAO, GuestDAO, and ReservationDAO.
 */
public class ReservationService {

    private final RoomDAO        roomDAO        = new RoomDAO();
    private final GuestDAO       guestDAO       = new GuestDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();

    // ── ROOM OPERATIONS ───────────────────────────────────────────────────────

    public List<Room> getAvailableRooms(LocalDate checkIn, LocalDate checkOut) throws SQLException {
        validateDates(checkIn, checkOut);
        return roomDAO.getAvailableRooms(checkIn, checkOut);
    }

    public List<Room> getAllRooms() throws SQLException {
        return roomDAO.getAllRooms();
    }

    public boolean addRoom(Room room) throws SQLException {
        validateRoom(room);
        return roomDAO.addRoom(room);
    }

    // ── GUEST OPERATIONS ──────────────────────────────────────────────────────

    public Guest registerGuest(Guest guest) throws SQLException {
        if (guest.getEmail() == null || guest.getEmail().isBlank())
            throw new IllegalArgumentException("Guest email is required.");
        if (guestDAO.getGuestByEmail(guest.getEmail()) != null)
            throw new IllegalArgumentException("A guest with this email already exists.");
        guestDAO.addGuest(guest);
        return guest;
    }

    public Guest findOrRegisterGuest(Guest guest) throws SQLException {
        Guest existing = guestDAO.getGuestByEmail(guest.getEmail());
        if (existing != null) return existing;
        guestDAO.addGuest(guest);
        return guest;
    }

    public List<Guest> searchGuests(String keyword) throws SQLException {
        return guestDAO.searchGuests(keyword);
    }

    public List<Guest> getAllGuests() throws SQLException {
        return guestDAO.getAllGuests();
    }

    // ── RESERVATION OPERATIONS ────────────────────────────────────────────────

    /**
     * Main booking method — validates all inputs and creates reservation.
     */
    public Reservation bookRoom(int guestId, int roomId,
                                LocalDate checkIn, LocalDate checkOut,
                                int numGuests, String specialRequests) throws SQLException {
        validateDates(checkIn, checkOut);

        Room room = roomDAO.getRoomById(roomId);
        if (room == null)          throw new IllegalArgumentException("Room not found: #" + roomId);
        if (!room.isAvailable())   throw new IllegalArgumentException("Room is not available.");
        if (numGuests > room.getCapacity())
            throw new IllegalArgumentException("Room capacity exceeded. Max guests: " + room.getCapacity());

        Guest guest = guestDAO.getGuestById(guestId);
        if (guest == null)         throw new IllegalArgumentException("Guest not found: #" + guestId);

        Reservation res = new Reservation(guestId, roomId, checkIn, checkOut,
                                          numGuests, room.getPricePerNight(), specialRequests);
        reservationDAO.createReservation(res);
        res.setGuestName(guest.getFullName());
        res.setRoomNumber(room.getRoomNumber());
        res.setRoomType(room.getRoomType().name());
        return res;
    }

    public List<Reservation> getAllReservations() throws SQLException {
        return reservationDAO.getAllReservations();
    }

    public List<Reservation> getGuestHistory(int guestId) throws SQLException {
        return reservationDAO.getReservationsByGuest(guestId);
    }

    public List<Reservation> getTodaysCheckIns() throws SQLException {
        return reservationDAO.getTodaysCheckIns();
    }

    public boolean checkIn(int reservationId) throws SQLException {
        Reservation res = reservationDAO.getReservationById(reservationId);
        if (res == null) throw new IllegalArgumentException("Reservation not found.");
        if (res.getStatus() == Reservation.Status.CHECKED_IN)
            throw new IllegalArgumentException("Guest is already checked in.");
        return reservationDAO.updateStatus(reservationId, Reservation.Status.CHECKED_IN);
    }

    public boolean checkOut(int reservationId) throws SQLException {
        Reservation res = reservationDAO.getReservationById(reservationId);
        if (res == null) throw new IllegalArgumentException("Reservation not found.");
        boolean updated = reservationDAO.updateStatus(reservationId, Reservation.Status.CHECKED_OUT);
        if (updated) roomDAO.updateAvailability(res.getRoomId(), true);
        return updated;
    }

    public boolean cancelReservation(int reservationId) throws SQLException {
        Reservation res = reservationDAO.getReservationById(reservationId);
        if (res == null) throw new IllegalArgumentException("Reservation not found.");
        if (res.getStatus() == Reservation.Status.CHECKED_IN)
            throw new IllegalArgumentException("Cannot cancel a checked-in reservation. Please check out instead.");
        boolean cancelled = reservationDAO.cancelReservation(reservationId);
        if (cancelled) roomDAO.updateAvailability(res.getRoomId(), true);
        return cancelled;
    }

    // ── REVENUE REPORT ────────────────────────────────────────────────────────

    public BigDecimal getTotalRevenue() throws SQLException {
        return reservationDAO.getAllReservations().stream()
                .filter(r -> r.getStatus() != Reservation.Status.CANCELLED)
                .map(Reservation::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ── VALIDATION HELPERS ────────────────────────────────────────────────────

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null)
            throw new IllegalArgumentException("Check-in and check-out dates are required.");
        if (!checkIn.isBefore(checkOut))
            throw new IllegalArgumentException("Check-out must be after check-in.");
        if (checkIn.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Check-in date cannot be in the past.");
    }

    private void validateRoom(Room room) {
        if (room.getRoomNumber() == null || room.getRoomNumber().isBlank())
            throw new IllegalArgumentException("Room number is required.");
        if (room.getPricePerNight() == null || room.getPricePerNight().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Price must be greater than zero.");
    }
}
