import java.util.*;
import java.io.*;
import java.time.LocalDate;

enum RoomType {
    STANDARD(1500),
    DELUXE(2500),
    SUITE(4000);

    double price;

    RoomType(double price) {
        this.price = price;
    }

    double getPrice() {
        return price;
    }
}

class Room {
    private int roomNumber;
    private RoomType type;

    Room(int roomNumber, RoomType type) {
        this.roomNumber = roomNumber;
        this.type = type;
    }

    int getRoomNumber() {
        return roomNumber;
    }

    RoomType getType() {
        return type;
    }

    double getPrice() {
        return type.getPrice();
    }
}

// Customer Class
class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    String name;
    String phone;

    Customer(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }
}

// Booking Class
class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    int bookingId;
    Customer customer;
    Room room;
    LocalDate checkIn;
    LocalDate checkOut;
    double amount;
    String paymentStatus;
    String status;

    Booking(int bookingId, Customer customer, Room room,
            LocalDate checkIn, LocalDate checkOut,
            double amount) {

        this.bookingId = bookingId;
        this.customer = customer;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.amount = amount;
        this.paymentStatus = "PAID";
        this.status = "CONFIRMED";
    }
}

// Main Hotel Reservation System
public class HotelReservationSystem {

    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<Booking> bookings = new ArrayList<>();

    static Scanner sc = new Scanner(System.in);

    static final String FILE_NAME = "bookings.dat";

    // Initialize hotel rooms
    static void initializeRooms() {

        for (int i = 101; i <= 105; i++)
            rooms.add(new Room(i, RoomType.STANDARD));

        for (int i = 201; i <= 205; i++)
            rooms.add(new Room(i, RoomType.DELUXE));

        for (int i = 301; i <= 303; i++)
            rooms.add(new Room(i, RoomType.SUITE));
    }

    // Load bookings from file
    static void loadBookings() {

        try {
            File file = new File(FILE_NAME);

            if (file.exists()) {
                ObjectInputStream in =
                    new ObjectInputStream(new FileInputStream(file));

                bookings = (ArrayList<Booking>) in.readObject();
                in.close();
            }

        } catch (Exception e) {
            System.out.println("Error loading bookings.");
        }
    }

    // Save bookings to file
    static void saveBookings() {

        try {
            ObjectOutputStream out =
                new ObjectOutputStream(new FileOutputStream(FILE_NAME));

            out.writeObject(bookings);
            out.close();

        } catch (IOException e) {
            System.out.println("Error saving bookings.");
        }
    }

    // Check date overlap
    static boolean isAvailable(Room room,
                               LocalDate in, LocalDate out) {

        for (Booking b : bookings) {

            if (b.room.getRoomNumber() == room.getRoomNumber()
                && b.status.equals("CONFIRMED")) {

                if (in.isBefore(b.checkOut)
                    && out.isAfter(b.checkIn)) {
                    return false;
                }
            }
        }

        return true;
    }

    // Display available rooms
    static ArrayList<Room> searchRooms(
            RoomType type, LocalDate in, LocalDate out) {

        ArrayList<Room> available = new ArrayList<>();

        System.out.println("\nAvailable Rooms:");

        for (Room r : rooms) {

            if (r.getType() == type && isAvailable(r, in, out)) {

                available.add(r);

                System.out.println(
                    "Room: " + r.getRoomNumber()
                    + " | Type: " + r.getType()
                    + " | Price/Night: Rs." + r.getPrice()
                );
            }
        }

        if (available.isEmpty()) {
            System.out.println("No rooms available!");
        }

        return available;
    }

    // Take valid dates
    static LocalDate[] getDates() {

        try {
            System.out.print("Enter Check-in Date (YYYY-MM-DD): ");
            LocalDate in = LocalDate.parse(sc.nextLine());

            System.out.print("Enter Check-out Date (YYYY-MM-DD): ");
            LocalDate out = LocalDate.parse(sc.nextLine());

            if (!out.isAfter(in) || in.isBefore(LocalDate.now())) {
                System.out.println("Invalid dates!");
                return null;
            }

            return new LocalDate[]{in, out};

        } catch (Exception e) {
            System.out.println("Invalid date format!");
            return null;
        }
    }

    // Search rooms
    static void search() {

        System.out.println("\n1. Standard");
        System.out.println("2. Deluxe");
        System.out.println("3. Suite");

        System.out.print("Choose Room Type: ");
        int choice = Integer.parseInt(sc.nextLine());

        if (choice < 1 || choice > 3) {
            System.out.println("Invalid room type!");
            return;
        }

        LocalDate[] dates = getDates();

        if (dates == null)
            return;

        searchRooms(
            RoomType.values()[choice - 1],
            dates[0], dates[1]
        );
    }

    // Make reservation
    static void bookRoom() {

        System.out.println("\n1. Standard - Rs.1500");
        System.out.println("2. Deluxe - Rs.2500");
        System.out.println("3. Suite - Rs.4000");

        System.out.print("Select Room Type: ");
        int choice = Integer.parseInt(sc.nextLine());

        if (choice < 1 || choice > 3) {
            System.out.println("Invalid choice!");
            return;
        }

        RoomType type = RoomType.values()[choice - 1];

        LocalDate[] dates = getDates();

        if (dates == null)
            return;

        ArrayList<Room> available =
            searchRooms(type, dates[0], dates[1]);

        if (available.isEmpty())
            return;

        System.out.print("\nEnter Room Number: ");
        int roomNo = Integer.parseInt(sc.nextLine());

        Room selected = null;

        for (Room r : available) {
            if (r.getRoomNumber() == roomNo) {
                selected = r;
                break;
            }
        }

        if (selected == null) {
            System.out.println("Invalid or unavailable room!");
            return;
        }

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Phone Number: ");
        String phone = sc.nextLine();

        if (name.trim().isEmpty() || phone.trim().isEmpty()) {
            System.out.println("Customer details cannot be empty!");
            return;
        }

        long days = java.time.temporal.ChronoUnit.DAYS
                    .between(dates[0], dates[1]);

        double amount = days * selected.getPrice();

        System.out.println("\n===== BOOKING DETAILS =====");
        System.out.println("Customer: " + name);
        System.out.println("Room Number: " + roomNo);
        System.out.println("Room Type: " + type);
        System.out.println("Total Days: " + days);
        System.out.println("Total Amount: Rs." + amount);

        // Payment Simulation
        System.out.println("\n===== PAYMENT =====");
        System.out.println("1. Pay Now");
        System.out.println("2. Cancel Payment");

        System.out.print("Choose Payment Option: ");
        int payment = Integer.parseInt(sc.nextLine());

        if (payment != 1) {
            System.out.println("Payment cancelled. Booking not created.");
            return;
        }

        int id = bookings.size() + 1001;

        Booking b = new Booking(
            id,
            new Customer(name, phone),
            selected,
            dates[0],
            dates[1],
            amount
        );

        bookings.add(b);
        saveBookings();

        System.out.println("\nPayment Successful!");
        System.out.println("Room Booked Successfully!");
        System.out.println("Your Booking ID: " + id);
    }

    // View booking details
    static void viewBooking() {

        System.out.print("Enter Booking ID: ");
        int id = Integer.parseInt(sc.nextLine());

        for (Booking b : bookings) {

            if (b.bookingId == id) {

                System.out.println("\n===== BOOKING DETAILS =====");
                System.out.println("Booking ID: " + b.bookingId);
                System.out.println("Customer: " + b.customer.name);
                System.out.println("Phone: " + b.customer.phone);
                System.out.println("Room: " + b.room.getRoomNumber());
                System.out.println("Category: " + b.room.getType());
                System.out.println("Check-in: " + b.checkIn);
                System.out.println("Check-out: " + b.checkOut);
                System.out.println("Amount: Rs." + b.amount);
                System.out.println("Payment: " + b.paymentStatus);
                System.out.println("Status: " + b.status);

                return;
            }
        }

        System.out.println("Booking not found!");
    }

    // Cancel reservation
    static void cancelBooking() {

        System.out.print("Enter Booking ID: ");
        int id = Integer.parseInt(sc.nextLine());

        for (Booking b : bookings) {

            if (b.bookingId == id
                && b.status.equals("CONFIRMED")) {

                b.status = "CANCELLED";
                b.paymentStatus = "REFUND SIMULATED";

                saveBookings();

                System.out.println("Booking cancelled successfully!");
                System.out.println("Refund simulation completed.");

                return;
            }
        }

        System.out.println("Active booking not found!");
    }

    // Display all bookings
    static void allBookings() {

        if (bookings.isEmpty()) {
            System.out.println("No bookings available.");
            return;
        }

        System.out.println("\n===== ALL BOOKINGS =====");

        for (Booking b : bookings) {

            System.out.println(
                "ID: " + b.bookingId
                + " | Customer: " + b.customer.name
                + " | Room: " + b.room.getRoomNumber()
                + " | Amount: Rs." + b.amount
                + " | Status: " + b.status
            );
        }
    }

    // Main menu
    public static void main(String[] args) {

        initializeRooms();
        loadBookings();

        int choice = 0;

        do {
            System.out.println("\n================================");
            System.out.println("     HOTEL RESERVATION SYSTEM");
            System.out.println("================================");
            System.out.println("1. Search Available Rooms");
            System.out.println("2. Book a Room");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. View Booking Details");
            System.out.println("5. View All Bookings");
            System.out.println("6. Exit");

            System.out.print("Enter Choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1:
                        search();
                        break;

                    case 2:
                        bookRoom();
                        break;

                    case 3:
                        cancelBooking();
                        break;

                    case 4:
                        viewBooking();
                        break;

                    case 5:
                        allBookings();
                        break;

                    case 6:
                        System.out.println("Thank you for visiting!");
                        break;

                    default:
                        System.out.println("Invalid choice!");
                }

            } catch (Exception e) {
                System.out.println("Invalid input! Please try again.");
            }

        } while (choice != 6);

        sc.close();
    }
}

