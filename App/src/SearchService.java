import java.util.List;

/**
 * SearchService handles read-only operations for room search.
 * It ensures inventory is not modified during search.
 */
public class SearchService {

    private RoomInventory inventory;

    public SearchService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    // Display only available rooms
    public void searchAvailableRooms(List<Room> rooms) {

        System.out.println("\n=== Available Rooms ===");

        for (Room room : rooms) {

            int available = inventory.getAvailability(room.roomType);

            // Defensive check → only show available rooms
            if (available > 0) {
                room.displayRoomDetails();
                System.out.println("Available: " + available);
                System.out.println("----------------------");
            }
        }
    }
}
