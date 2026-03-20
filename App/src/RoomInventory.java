import java.util.HashMap;
import java.util.Map;

/**
 * RoomInventory manages centralized availability of rooms
 * using HashMap as a single source of truth.
 */
public class RoomInventory {

    private Map<String, Integer> availability;

    // Constructor → initialize inventory
    public RoomInventory() {
        availability = new HashMap<>();

        // Initial room availability
        availability.put("Single Room", 5);
        availability.put("Double Room", 3);
        availability.put("Suite Room", 2);
    }

    // Get availability of a specific room
    public int getAvailability(String roomType) {
        return availability.getOrDefault(roomType, 0);
    }

    // Update availability (controlled update)
    public void updateAvailability(String roomType, int count) {
        if (availability.containsKey(roomType)) {
            availability.put(roomType, count);
        } else {
            System.out.println("Room type not found!");
        }
    }

    // Display all inventory
    public void displayInventory() {
        System.out.println("\n=== Room Inventory ===");

        for (Map.Entry<String, Integer> entry : availability.entrySet()) {
            System.out.println(entry.getKey() + " → Available: " + entry.getValue());
        }
    }
}