import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class BookingService {
    private RoomInventory inventory;
    private Map<String, Set<String>> allocatedRooms;
    private BookingHistory bookingHistory;

    public BookingService(RoomInventory inventory, BookingHistory bookingHistory) {
        this.inventory = inventory;
        this.bookingHistory = bookingHistory;
        this.allocatedRooms = new HashMap<>();
    }

    public void confirmBookings(Queue<Reservation> bookingQueue) {
        System.out.println("\n=== Booking Confirmation ===");
        while (!bookingQueue.isEmpty()) {
            Reservation reservation = bookingQueue.poll();
            String roomType = reservation.getRoomType();
            int available = inventory.getAvailability(roomType);
            if (available > 0) {
                String roomId = generateUniqueRoomId(roomType);
                allocatedRooms.computeIfAbsent(roomType, k -> new HashSet<>()).add(roomId);
                inventory.updateAvailability(roomType, available - 1);
                bookingHistory.addConfirmedReservation(reservation); // Add to history
                System.out.println("Confirmed: " + reservation + " | Room ID: " + roomId);
            } else {
                System.out.println("Rejected (No availability): " + reservation);
            }
        }
    }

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

    public void displayAllocatedRooms() {
        System.out.println("\n=== Allocated Rooms ===");
        for (String roomType : allocatedRooms.keySet()) {
            System.out.println(roomType + ": " + allocatedRooms.get(roomType));
        }
    }
}
