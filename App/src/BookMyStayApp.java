
/**
 * BookMyStayApp
 * 
 * This class serves as the entry point for the Hotel Booking Management System.
 * It demonstrates how a Java application starts execution using the main()
 * method.
 * 
 * The application prints a welcome message along with version details.
 * 
 * @author Hitesh
 * @version 1.0
 */
import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.UUID;

public class BookMyStayApp {

    private static void runConcurrentBookingSimulation() {
        System.out.println("\n==================================");
        System.out.println(" Concurrent Booking Simulation");
        System.out.println("==================================");

        RoomInventory concurrentInventory = new RoomInventory();
        BookingHistory concurrentHistory = new BookingHistory();
        BookingService concurrentBookingService = new BookingService(concurrentInventory, concurrentHistory);
        BookingRequestQueue sharedQueue = new BookingRequestQueue();

        String[] roomTypes = { "Single Room", "Double Room", "Suite Room" };
        for (int i = 1; i <= 20; i++) {
            String roomType = roomTypes[(i - 1) % roomTypes.length];
            Reservation reservation = new Reservation("ConcurrentGuest" + i, roomType);
            sharedQueue.addRequest(reservation);
        }

        System.out.println("Submitted requests: " + sharedQueue.size());
        concurrentBookingService.processBookingsConcurrently(sharedQueue, 4);
        concurrentBookingService.displayAllocatedRooms();
        concurrentInventory.displayInventory();

        int allocated = concurrentBookingService.getAllocatedRoomCount();
        int remaining = concurrentInventory.getTotalAvailability();
        int totalCapacity = allocated + remaining;
        System.out.println(
                "Consistency Check: allocated(" + allocated + ") + remaining(" + remaining + ") = " + totalCapacity);
    }

    /**
     * Main method - entry point of the application
     * 
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("   Welcome to BookMyStayApp");
        System.out.println("   Hotel Booking System v1.0");
        System.out.println("==================================");

        // --- UC3: Room & Inventory Setup ---
        Room single = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suite = new SuiteRoom();
        List<Room> rooms = new ArrayList<>();
        rooms.add(single);
        rooms.add(doubleRoom);
        rooms.add(suite);
        RoomInventory inventory = new RoomInventory();
        InvalidBookingValidator validator = new InvalidBookingValidator(inventory);

        // --- UC4: Search Service ---
        SearchService searchService = new SearchService(inventory);
        searchService.searchAvailableRooms(rooms);
        System.out.println("\n=== Inventory After Search (unchanged) ===");
        inventory.displayInventory();

        // --- UC5: Booking Request Intake ---
        BookingRequestQueue bookingQueue = new BookingRequestQueue();
        Scanner scanner = new Scanner(System.in);
        System.out.println("\nEnter booking requests (type 'done' to finish):");
        while (true) {
            System.out.print("Guest Name: ");
            String guest = scanner.nextLine();
            if (guest.equalsIgnoreCase("done"))
                break;
            System.out.print("Room Type (Single Room/Double Room/Suite Room): ");
            String roomType = scanner.nextLine();
            if (roomType.equalsIgnoreCase("done"))
                break;
            try {
                validator.validateReservationInput(guest, roomType);
                Reservation reservation = new Reservation(guest, roomType);
                bookingQueue.addRequest(reservation);
                System.out.println("Request added: " + reservation);
            } catch (BookingValidationException e) {
                System.out.println("Request rejected: " + e.getMessage());
            }
        }
        bookingQueue.displayQueue();
        System.out.println("\nNo inventory mutation occurs at this stage.");

        // --- UC6: Booking Confirmation & Allocation ---
        BookingHistory bookingHistory = new BookingHistory();
        BookingService bookingService = new BookingService(inventory, bookingHistory);
        bookingService.confirmBookings(bookingQueue.getQueue());
        bookingService.displayAllocatedRooms();
        System.out.println("\n=== Inventory After Booking ===");
        inventory.displayInventory();

        // --- UC9: Cancellation & Controlled Rollback ---
        System.out.println("\nEnter reservation IDs to cancel (type 'done' to finish):");
        while (true) {
            System.out.print("Reservation ID: ");
            String reservationIdInput = scanner.nextLine();
            if (reservationIdInput.equalsIgnoreCase("done")) {
                break;
            }
            try {
                UUID reservationId = UUID.fromString(reservationIdInput.trim());
                bookingService.cancelBooking(reservationId);
                System.out.println("\n=== Inventory After Cancellation ===");
                inventory.displayInventory();
            } catch (IllegalArgumentException e) {
                System.out.println("Cancellation rejected: invalid reservation ID format.");
            }
        }
        scanner.close();

        // --- UC8: Historical Tracking & Reporting ---
        BookingReportService reportService = new BookingReportService(bookingHistory);
        reportService.generateSummaryReport();

        // --- UC11: Concurrent Booking Processing with Synchronization ---
        runConcurrentBookingSimulation();

        // --- UC2: object modeling, inheritance, abstraction, and static availability
        // using simple variables ---
        System.out.println("\n===== BookMyStayApp v1.0 =====");
        // Create Room Objects (Polymorphism)
        Room singleRoom = new SingleRoom();
        Room doubleRoom2 = new DoubleRoom();
        Room suiteRoom = new SuiteRoom();
        // Static Availability (NO data structures yet)
        int singleAvailable = 5;
        int doubleAvailable = 3;
        int suiteAvailable = 2;
        // Display Details
        System.out.println("\n--- Single Room ---");
        singleRoom.displayRoomDetails();
        System.out.println("Available: " + singleAvailable);
        System.out.println("\n--- Double Room ---");
        doubleRoom2.displayRoomDetails();
        System.out.println("Available: " + doubleAvailable);
        System.out.println("\n--- Suite Room ---");
        suiteRoom.displayRoomDetails();
        System.out.println("Available: " + suiteAvailable);
        System.out.println("\nApplication समाप्त (Terminated)");
    }
}