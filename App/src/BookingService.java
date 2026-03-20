import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * BookingService processes booking requests and allocates rooms safely.
 * Ensures inventory consistency and prevents double-booking.
 */
public class BookingService {
    private RoomInventory inventory;
    private Map<String, Set<String>> allocatedRooms;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
        this.allocatedRooms = new HashMap<>();
    }

    // Confirm bookings from the queue
    public void confirmBookings(Queue<Reservation> bookingQueue) {
        System.out.println("\n=== Booking Confirmation ===");
        while (!bookingQueue.isEmpty()) {
            Reservation reservation = bookingQueue.poll();
            String roomType = reservation.getRoomType();
            int available = inventory.getAvailability(roomType);
            if (available > 0) {
                // Generate unique room ID
                String roomId = generateUniqueRoomId(roomType);
                // Record room ID
                allocatedRooms.computeIfAbsent(roomType, k -> new HashSet<>()).add(roomId);
                // Update inventory
                inventory.updateAvailability(roomType, available - 1);
                System.out.println("Confirmed: " + reservation + " | Room ID: " + roomId);
            } else {
                System.out.println("Rejected (No availability): " + reservation);
            }
        }
    }

    // Generate unique room ID for a room type
    private String generateUniqueRoomId(String roomType) {
        Set<String> ids = allocatedRooms.getOrDefault(roomType, new HashSet<>());
        int nextId = ids.size() + 1;
        String roomId;
        do {
            roomId = roomType.replace(" ", "_") + "_" + nextId;
            nextId++;
        } while (ids.contains(roomId));
        return roomId;
    }

    // Display allocated rooms
    public void displayAllocatedRooms() {
        System.out.println("\n=== Allocated Rooms ===");
        for (String roomType : allocatedRooms.keySet()) {
            System.out.println(roomType + ": " + allocatedRooms.get(roomType));
        }
    }
}
