import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class BookMyStayApp {

    public static void main(String[] args) {

        System.out.println("===== BookMyStayApp v1.0 =====");

        // Create Room Objects
        Room single = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suite = new SuiteRoom();

        // Store rooms in list (polymorphism)
        List<Room> rooms = new ArrayList<>();
        rooms.add(single);
        rooms.add(doubleRoom);
        rooms.add(suite);

        // Initialize inventory (UC3)
        RoomInventory inventory = new RoomInventory();

        // Initialize search service (UC4)
        SearchService searchService = new SearchService(inventory);

        // Perform search (READ ONLY)
        searchService.searchAvailableRooms(rooms);

        // Verify inventory unchanged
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
            Reservation reservation = new Reservation(guest, roomType);
            bookingQueue.addRequest(reservation);
            System.out.println("Request added: " + reservation);
        }
        scanner.close();
        bookingQueue.displayQueue();
        System.out.println("\nNo inventory mutation occurs at this stage.");

        // --- UC6: Booking Confirmation & Allocation ---
        BookingService bookingService = new BookingService(inventory);
        // Confirm bookings from the queue (FIFO)
        bookingService.confirmBookings(bookingQueue.getQueue());
        // Display allocated rooms
        bookingService.displayAllocatedRooms();
        // Show updated inventory
        System.out.println("\n=== Inventory After Booking ===");
        inventory.displayInventory();
    }
}