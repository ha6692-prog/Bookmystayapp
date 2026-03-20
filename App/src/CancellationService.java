import java.util.Map;
import java.util.Set;
import java.util.Stack;
import java.util.UUID;

public class CancellationService {
    private RoomInventory inventory;
    private BookingHistory bookingHistory;
    private InvalidBookingValidator validator;
    private Map<UUID, BookingService.AllocationRecord> allocationsByReservationId;
    private Map<String, Set<String>> allocatedRooms;
    private Stack<String> releasedRoomIdStack;

    public CancellationService(
            RoomInventory inventory,
            BookingHistory bookingHistory,
            InvalidBookingValidator validator,
            Map<UUID, BookingService.AllocationRecord> allocationsByReservationId,
            Map<String, Set<String>> allocatedRooms) {
        this.inventory = inventory;
        this.bookingHistory = bookingHistory;
        this.validator = validator;
        this.allocationsByReservationId = allocationsByReservationId;
        this.allocatedRooms = allocatedRooms;
        this.releasedRoomIdStack = new Stack<>();
    }

    public String cancelReservation(UUID reservationId) {
        if (reservationId == null) {
            throw new BookingCancellationException("Reservation ID is required for cancellation.");
        }
        if (!bookingHistory.exists(reservationId)) {
            throw new ReservationNotFoundException("No reservation found for ID: " + reservationId);
        }
        if (bookingHistory.isCancelled(reservationId)) {
            throw new ReservationAlreadyCancelledException("Reservation is already cancelled: " + reservationId);
        }

        Reservation reservation = bookingHistory.getReservationById(reservationId);
        BookingService.AllocationRecord allocation = allocationsByReservationId.get(reservationId);
        if (allocation == null) {
            throw new InvalidInventoryStateException("No allocated room found for reservation: " + reservationId);
        }

        Set<String> idsForType = allocatedRooms.get(allocation.getRoomType());
        if (idsForType == null || !idsForType.contains(allocation.getRoomId())) {
            throw new InvalidInventoryStateException(
                    "Allocated room ID missing for rollback: " + allocation.getRoomId());
        }

        // Strict rollback sequence: record release, restore inventory, then mark
        // cancellation.
        releasedRoomIdStack.push(allocation.getRoomId());

        int currentAvailability = inventory.getAvailability(allocation.getRoomType());
        int nextAvailability = currentAvailability + 1;
        validator.validateInventoryTransition(allocation.getRoomType(), currentAvailability, nextAvailability);
        inventory.updateAvailability(allocation.getRoomType(), nextAvailability);

        bookingHistory.markCancelled(reservationId);

        idsForType.remove(allocation.getRoomId());
        if (idsForType.isEmpty()) {
            allocatedRooms.remove(allocation.getRoomType());
        }
        allocationsByReservationId.remove(reservationId);
        return allocation.getRoomId();
    }

    public Stack<String> getReleasedRoomIdStackSnapshot() {
        Stack<String> copy = new Stack<>();
        copy.addAll(releasedRoomIdStack);
        return copy;
    }
}