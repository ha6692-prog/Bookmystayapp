import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * RoomInventory manages centralized availability of rooms
 * using HashMap as a single source of truth.
 */
public class RoomInventory {
    private final Map<String, Integer> availability;

    public RoomInventory() {
        availability = new HashMap<>();
        availability.put("Single Room", 5);
        availability.put("Double Room", 3);
        availability.put("Suite Room", 2);
    }

    public synchronized int getAvailability(String roomType) {
        if (!isSupportedRoomType(roomType)) {
            throw new InvalidBookingInputException("Room type not found: " + roomType);
        }
        return availability.get(roomType);
    }

    public synchronized void updateAvailability(String roomType, int count) {
        if (!isSupportedRoomType(roomType)) {
            throw new InvalidInventoryStateException("Cannot update unknown room type: " + roomType);
        }
        if (count < 0) {
            throw new InvalidInventoryStateException(
                    "Cannot set negative availability for " + roomType + ": " + count);
        }
        availability.put(roomType, count);
    }

    public synchronized boolean isSupportedRoomType(String roomType) {
        return roomType != null && availability.containsKey(roomType.trim());
    }

    public synchronized Set<String> getSupportedRoomTypes() {
        return new HashSet<>(availability.keySet());
    }

    public synchronized int getTotalAvailability() {
        int total = 0;
        for (Integer count : availability.values()) {
            total += count;
        }
        return total;
    }

    public void displayInventory() {
        System.out.println("\n=== Room Inventory ===");
        for (Map.Entry<String, Integer> entry : availability.entrySet()) {
            System.out.println(entry.getKey() + " → Available: " + entry.getValue());
        }
    }
}
