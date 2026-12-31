
import java.util.*;
import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class HotelReservationSystem {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<Booking> bookings = new ArrayList<>();

    static final String FILE = "bookings.txt";
    static int nextId = 1001;

    // Room class
    static class Room {
        int roomNo;
        String category;
        double price;

        Room(int roomNo, String category, double price) {
            this.roomNo = roomNo;
            this.category = category;
            this.price = price;
        }
    }

    // Booking class
    static class Booking {
        int id, roomNo;
        String name;
        LocalDate checkIn, checkOut;
        double amount;
        String status;

        Booking(int id, int roomNo, String name,
                LocalDate checkIn, LocalDate checkOut,
                double amount, String status) {
            this.id = id;
            this.roomNo = roomNo;
            this.name = name;
            this.checkIn = checkIn;
            this.checkOut = checkOut;
            this.amount = amount;
            this.status = status;
        }
    }

    // Add hotel rooms
    static void initializeRooms() {
        for (int i = 1; i <= 5; i++)
            rooms.add(new Room(i, "Standard", 1500));

        for (int i = 6; i <= 10; i++)
            rooms.add(new Room(i, "Deluxe", 2500));

        for (int i = 11; i <= 15; i++)
            rooms.add(new Room(i, "Suite", 4000));
    }

    // Load bookings from file
    static void loadBookings() {
        File file = new File(FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(
                new FileReader(file))) {

            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");

                Booking b = new Booking(
                    Integer.parseInt(p[0]),
                    Integer.parseInt(p[1]),
                    p[2],
                    LocalDate.parse(p[3]),
                    LocalDate.parse(p[4]),
                    Double.parseDouble(p[5]),
                    p[6]
                );

                bookings.add(b);
                nextId = Math.max(nextId, b.id + 1);
            }
        } catch (Exception e) {
            System.out.println("Error loading bookings.");
        }
    }

    // Save bookings to file
    static void saveBookings() {
        try (PrintWriter pw = new PrintWriter(
                new FileWriter(FILE))) {

            for (Booking b : bookings) {
                pw.println(b.id + "|" + b.roomNo + "|" +
                    b.name + "|" + b.checkIn + "|" +
                    b.checkOut + "|" + b.amount + "|" +
                    b.status);
            }
        } catch (IOException e) {
            System.out.println("Error saving bookings.");
        }
    }

    // Check room availability
    static boolean isAvailable(Room room,
            LocalDate in, LocalDate out) {

        for (Booking b : bookings) {
            if (b.roomNo == room.roomNo &&
                b.status.equals("CONFIRMED") &&
                in.isBefore(b.checkOut) &&
                out.isAfter(b.checkIn)) {
                return false;
            }
        }
        return true;
    }

    // Search available rooms
    static void searchRooms() {
        try {
            System.out.println("Enter category (Standard/Deluxe/Suite):");
            String category = sc.nextLine();

            LocalDate in = readDate("Check-in (YYYY-MM-DD):");
            LocalDate out = readDate("Check-out (YYYY-MM-DD):");

            if (!out.isAfter(in)) {
                System.out.println("Invalid date range.");
                return;
            }

            System.out.println("\nAvailable Rooms:");

            for (Room r : rooms) {
                if (r.category.equalsIgnoreCase(category)
                    && isAvailable(r, in, out)) {
                    System.out.println("Room: " + r.roomNo +
                        " | " + r.category +
                        " | Rs." + r.price + "/night");
                }
            }
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    static LocalDate readDate(String message) {
        System.out.println(message);
        return LocalDate.parse(sc.nextLine());
    }

    // Book a room
    static void bookRoom() {
        try {
            System.out.print("Customer Name: ");
            String name = sc.nextLine().trim();

            if (name.isEmpty() || name.contains("|")) {
                System.out.println("Invalid name.");
                return;
            }

            LocalDate in = readDate("Check-in (YYYY-MM-DD):");
            LocalDate out = readDate("Check-out (YYYY-MM-DD):");

            if (!out.isAfter(in) || in.isBefore(LocalDate.now())) {
                System.out.println("Invalid dates.");
                return;
            }

            System.out.print("Enter Room Number: ");
            int roomNo = Integer.parseInt(sc.nextLine());

            Room selected = null;

            for (Room r : rooms) {
                if (r.roomNo == roomNo) {
                    selected = r;
                    break;
                }
            }

            if (selected == null ||
                !isAvailable(selected, in, out)) {
                System.out.println("Room unavailable.");
                return;
            }

            long days = ChronoUnit.DAYS.between(in, out);
            double total = days * selected.price;

            System.out.println("Total Amount: Rs." + total);
            System.out.print("Proceed with payment? (yes/no): ");

            String payment = sc.nextLine();

            if (!payment.equalsIgnoreCase("yes")) {
                System.out.println("Payment cancelled.");
                return;
            }

            Booking b = new Booking(
                nextId++, roomNo, name, in, out,
                total, "CONFIRMED"
            );

            bookings.add(b);
            saveBookings();

            System.out.println("Payment Successful!");
            System.out.println("Booking Confirmed!");
            System.out.println("Booking ID: " + b.id);

        } catch (Exception e) {
            System.out.println("Invalid input. Please try again.");
        }
    }

    // View booking details
    static void viewBooking() {
        System.out.print("Enter Booking ID: ");
        try {
            int id = Integer.parseInt(sc.nextLine());

            for (Booking b : bookings) {
                if (b.id == id) {
                    System.out.println("\nBooking Details");
                    System.out.println("ID: " + b.id);
                    System.out.println("Customer: " + b.name);
                    System.out.println("Room: " + b.roomNo);
                    System.out.println("Check-in: " + b.checkIn);
                    System.out.println("Check-out: " + b.checkOut);
                    System.out.println("Amount: Rs." + b.amount);
                    System.out.println("Status: " + b.status);
                    return;
                }
            }

            System.out.println("Booking not found.");
        } catch (Exception e) {
            System.out.println("Invalid booking ID.");
        }
    }

    // Cancel reservation
    static void cancelBooking() {
        System.out.print("Enter Booking ID to cancel: ");

        try {
            int id = Integer.parseInt(sc.nextLine());

            for (Booking b : bookings) {
                if (b.id == id &&
                    b.status.equals("CONFIRMED")) {

                    b.status = "CANCELLED";
                    saveBookings();

                    System.out.println("Booking cancelled.");
                    System.out.println("Payment refund is not processed in this simulation.");
                    return;
                }
            }

            System.out.println("Active booking not found.");
        } catch (Exception e) {
            System.out.println("Invalid booking ID.");
        }
    }

    // Main menu
    public static void main(String[] args) {

        initializeRooms();
        loadBookings();

        while (true) {
            System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
            System.out.println("1. Search Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. View Booking Details");
            System.out.println("4. Cancel Reservation");
            System.out.println("5. Exit");

            System.out.print("Enter your choice: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    searchRooms();
                    break;

                case "2":
                    bookRoom();
                    break;

                case "3":
                    viewBooking();
                    break;

                case "4":
                    cancelBooking();
                    break;

                case "5":
                    saveBookings();
                    System.out.println("Thank you!");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
