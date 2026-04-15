package com.hotel;

import com.hotel.model.*;
import com.hotel.service.ReservationService;
import com.hotel.util.DBConnection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * HotelApp.java
 * Console-based demo for the Hotel Reservation System.
 * Run this to test all JDBC operations interactively.
 */
public class HotelApp {

    private static final ReservationService service = new ReservationService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("""
                ╔══════════════════════════════════════╗
                ║     🏨 GRAND VISTA HOTEL             ║
                ║     Reservation Management System    ║
                ╚══════════════════════════════════════╝
                """);

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1  -> listAllRooms();
                    case 2  -> searchAvailableRooms();
                    case 3  -> makeReservation();
                    case 4  -> viewAllReservations();
                    case 5  -> viewGuestReservations();
                    case 6  -> doCheckIn();
                    case 7  -> doCheckOut();
                    case 8  -> cancelBooking();
                    case 9  -> todaysCheckIns();
                    case 10 -> registerGuest();
                    case 11 -> showRevenue();
                    case 0  -> { running = false; System.out.println("👋 Goodbye!"); }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("⚠️  Error: " + e.getMessage());
            }
        }
        DBConnection.closeConnection();
        scanner.close();
    }

    // ── MENU ──────────────────────────────────────────────────────────────────

    private static void printMenu() {
        System.out.println("""
                \n─────────────────────────────────────────
                 1. List All Rooms
                 2. Search Available Rooms
                 3. Make a Reservation
                 4. View All Reservations
                 5. View Guest Reservations
                 6. Check In
                 7. Check Out
                 8. Cancel Reservation
                 9. Today's Check-ins
                10. Register New Guest
                11. Revenue Report
                 0. Exit
                ─────────────────────────────────────────""");
    }

    // ── ACTIONS ───────────────────────────────────────────────────────────────

    private static void listAllRooms() throws Exception {
        List<Room> rooms = service.getAllRooms();
        System.out.println("\n📋 All Rooms:");
        rooms.forEach(r -> System.out.println("  " + r));
    }

    private static void searchAvailableRooms() throws Exception {
        LocalDate checkIn  = readDate("Check-in date  (YYYY-MM-DD): ");
        LocalDate checkOut = readDate("Check-out date (YYYY-MM-DD): ");
        List<Room> available = service.getAvailableRooms(checkIn, checkOut);
        if (available.isEmpty()) {
            System.out.println("❌ No rooms available for these dates.");
        } else {
            System.out.println("\n✅ Available Rooms:");
            available.forEach(r -> System.out.printf("  [%d] %s%n", r.getRoomId(), r));
        }
    }

    private static void makeReservation() throws Exception {
        System.out.println("\n── New Reservation ──");
        int guestId     = readInt("Guest ID: ");
        int roomId      = readInt("Room ID: ");
        LocalDate in    = readDate("Check-in  (YYYY-MM-DD): ");
        LocalDate out   = readDate("Check-out (YYYY-MM-DD): ");
        int numGuests   = readInt("Number of guests: ");
        System.out.print("Special requests (or press Enter): ");
        String special  = scanner.nextLine().trim();

        Reservation res = service.bookRoom(guestId, roomId, in, out, numGuests, special);
        System.out.printf("%n🎉 Reservation Confirmed!%n" +
                "   Booking ID : #%d%n" +
                "   Guest      : %s%n" +
                "   Room       : %s (%s)%n" +
                "   Dates      : %s → %s (%d nights)%n" +
                "   Total      : ₹%.2f%n",
                res.getReservationId(), res.getGuestName(),
                res.getRoomNumber(), res.getRoomType(),
                res.getCheckInDate(), res.getCheckOutDate(), res.getNights(),
                res.getTotalAmount());
    }

    private static void viewAllReservations() throws Exception {
        List<Reservation> list = service.getAllReservations();
        System.out.println("\n📋 All Reservations:");
        list.forEach(r -> System.out.println("  " + r));
    }

    private static void viewGuestReservations() throws Exception {
        int guestId = readInt("Guest ID: ");
        List<Reservation> list = service.getGuestHistory(guestId);
        if (list.isEmpty()) System.out.println("No reservations found.");
        else list.forEach(r -> System.out.println("  " + r));
    }

    private static void doCheckIn() throws Exception {
        int id = readInt("Reservation ID to check in: ");
        if (service.checkIn(id)) System.out.println("✅ Guest checked in successfully.");
    }

    private static void doCheckOut() throws Exception {
        int id = readInt("Reservation ID to check out: ");
        if (service.checkOut(id)) System.out.println("✅ Guest checked out. Room is now available.");
    }

    private static void cancelBooking() throws Exception {
        int id = readInt("Reservation ID to cancel: ");
        if (service.cancelReservation(id)) System.out.println("✅ Reservation cancelled.");
    }

    private static void todaysCheckIns() throws Exception {
        List<Reservation> list = service.getTodaysCheckIns();
        System.out.println("\n📅 Today's Expected Check-ins:");
        if (list.isEmpty()) System.out.println("  None.");
        else list.forEach(r -> System.out.println("  " + r));
    }

    private static void registerGuest() throws Exception {
        System.out.println("\n── Register New Guest ──");
        System.out.print("First name : "); String fn = scanner.nextLine();
        System.out.print("Last name  : "); String ln = scanner.nextLine();
        System.out.print("Email      : "); String email = scanner.nextLine();
        System.out.print("Phone      : "); String phone = scanner.nextLine();
        System.out.print("ID type (PASSPORT/AADHAR/DRIVING_LICENSE/PAN): ");
        Guest.IdProofType type = Guest.IdProofType.valueOf(scanner.nextLine().toUpperCase());
        System.out.print("ID number  : "); String idNum = scanner.nextLine();
        System.out.print("Address    : "); String addr = scanner.nextLine();

        Guest g = new Guest(fn, ln, email, phone, type, idNum, addr);
        service.registerGuest(g);
        System.out.println("✅ Guest registered with ID: #" + g.getGuestId());
    }

    private static void showRevenue() throws Exception {
        BigDecimal revenue = service.getTotalRevenue();
        System.out.printf("%n💰 Total Revenue (excluding cancellations): ₹%.2f%n", revenue);
    }

    // ── INPUT HELPERS ─────────────────────────────────────────────────────────

    private static int readInt(String prompt) {
        System.out.print(prompt);
        int val = Integer.parseInt(scanner.nextLine().trim());
        return val;
    }

    private static LocalDate readDate(String prompt) {
        System.out.print(prompt);
        return LocalDate.parse(scanner.nextLine().trim());
    }
}
