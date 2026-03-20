import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class BookingService {
    private RoomInventory inventory;
    private Map<String, Set<String>> allocatedRooms;
    private BookingHistory bookingHistory;
    private InvalidBookingValidator validator;

    public BookingService(RoomInventory inventory, BookingHistory bookingHistory) {
        this.inventory = inventory;
        this.bookingHistory = bookingHistory;
        this.allocatedRooms = new HashMap<>();
        this.validator = new InvalidBookingValidator(inventory);
    }

    public void confirmBookings(Queue<Reservation> bookingQueue) {
        System.out.println("\n=== Booking Confirmation ===");
        while (!bookingQueue.isEmpty()) {
            Reservation reservation = bookingQueue.poll();
            try {
                validator.validateReservation(reservation);
                String roomType = reservation.getRoomType();
                int available = inventory.getAvailability(roomType);
                if (available <= 0) {
                    throw new NoAvailabilityException("No availability for " + roomType + ".");
                }

                String roomId = generateUniqueRoomId(roomType);
                int nextAvailable = available - 1;
                validator.validateInventoryTransition(roomType, available, nextAvailable);
                allocatedRooms.computeIfAbsent(roomType, k -> new HashSet<>()).add(roomId);
                inventory.updateAvailability(roomType, nextAvailable);
                bookingHistory.addConfirmedReservation(reservation); // Add to history
                System.out.println("Confirmed: " + reservation + " | Room ID: " + roomId);
            } catch (BookingValidationException e) {
                System.out.println("Failed: " + reservation + " | Reason: " + e.getMessage());
            } catch (Exception e) {
                // Keep the system stable even for unexpected runtime errors.
                System.out.println("Failed due to unexpected error for reservation " + reservation + ".");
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
