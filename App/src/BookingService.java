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
    private final Object bookingLock;

    public BookingService(RoomInventory inventory, BookingHistory bookingHistory) {
        this.inventory = inventory;
        this.bookingHistory = bookingHistory;
        this.allocatedRooms = new HashMap<>();
        this.allocationsByReservationId = new HashMap<>();
        this.validator = new InvalidBookingValidator(inventory);
        this.bookingLock = new Object();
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
            processSingleBooking(reservation, "main");
        }
    }

    public void processBookingsConcurrently(BookingRequestQueue bookingQueue, int workerCount) {
        if (workerCount <= 0) {
            throw new InvalidBookingInputException("Worker count must be greater than zero.");
        }
        System.out.println("\n=== Concurrent Booking Processing ===");
        Thread[] workers = new Thread[workerCount];
        for (int i = 0; i < workerCount; i++) {
            workers[i] = new Thread(() -> {
                while (true) {
                    Reservation reservation = bookingQueue.pollRequest();
                    if (reservation == null) {
                        return;
                    }
                    processSingleBooking(reservation, Thread.currentThread().getName());
                }
            }, "BookingWorker-" + (i + 1));
            workers[i].start();
        }

        for (Thread worker : workers) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new BookingValidationException("Concurrent processing interrupted.");
            }
        }
    }

    private void processSingleBooking(Reservation reservation, String actorThreadName) {
        try {
            validator.validateReservation(reservation);
            synchronized (bookingLock) {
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
                bookingHistory.addConfirmedReservation(reservation);
                allocationsByReservationId.put(
                        reservation.getReservationId(),
                        new AllocationRecord(roomType, roomId));
                System.out.println(
                        "Confirmed (" + actorThreadName + "): " + reservation + " | Room ID: " + roomId);
            }
        } catch (BookingValidationException e) {
            System.out.println("Failed (" + actorThreadName + "): " + reservation + " | Reason: " + e.getMessage());
        } catch (Exception e) {
            System.out.println(
                    "Failed due to unexpected error (" + actorThreadName + ") for reservation " + reservation + ".");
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
            synchronized (bookingLock) {
                String releasedRoomId = cancellationService.cancelReservation(reservationId);
                System.out.println("Cancelled reservation: " + reservationId + " | Released Room ID: " + releasedRoomId);
            }
        } catch (BookingCancellationException e) {
            System.out.println("Cancellation failed for " + reservationId + " | Reason: " + e.getMessage());
        } catch (BookingValidationException e) {
            System.out.println("Cancellation failed for " + reservationId + " | Reason: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Cancellation failed due to unexpected error for " + reservationId + ".");
        }
    }

    public int getAllocatedRoomCount() {
        synchronized (bookingLock) {
            int total = 0;
            for (Set<String> ids : allocatedRooms.values()) {
                total += ids.size();
            }
            return total;
        }
    }
}
