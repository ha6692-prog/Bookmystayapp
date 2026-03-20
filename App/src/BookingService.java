import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

public class BookingService {
    public static class AllocationRecord {
        private String roomType;
        private String roomId;

        public AllocationRecord(String roomType, String roomId) {
            this.roomType = roomType;
            this.roomId = roomId;
        }

        public String getRoomType() {
            return roomType;
        }

        public String getRoomId() {
            return roomId;
        }
    }

    private RoomInventory inventory;
    private Map<String, Set<String>> allocatedRooms;
    private Map<UUID, AllocationRecord> allocationsByReservationId;
    private BookingHistory bookingHistory;
    private InvalidBookingValidator validator;
    private CancellationService cancellationService;

    public BookingService(RoomInventory inventory, BookingHistory bookingHistory) {
        this.inventory = inventory;
        this.bookingHistory = bookingHistory;
        this.allocatedRooms = new HashMap<>();
        this.allocationsByReservationId = new HashMap<>();
        this.validator = new InvalidBookingValidator(inventory);
        this.cancellationService = new CancellationService(
                inventory,
                bookingHistory,
                validator,
                allocationsByReservationId,
                allocatedRooms);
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
                allocationsByReservationId.put(
                        reservation.getReservationId(),
                        new AllocationRecord(roomType, roomId));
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

    public void cancelBooking(UUID reservationId) {
        try {
            String releasedRoomId = cancellationService.cancelReservation(reservationId);
            System.out.println("Cancelled reservation: " + reservationId + " | Released Room ID: " + releasedRoomId);
        } catch (BookingCancellationException e) {
            System.out.println("Cancellation failed for " + reservationId + " | Reason: " + e.getMessage());
        } catch (BookingValidationException e) {
            System.out.println("Cancellation failed for " + reservationId + " | Reason: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Cancellation failed due to unexpected error for " + reservationId + ".");
        }
    }
}
