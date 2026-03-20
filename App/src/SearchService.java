import java.util.List;

public class SearchService {
    private RoomInventory inventory;

    public SearchService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public void searchAvailableRooms(List<Room> rooms) {
        System.out.println("\n=== Available Rooms ===");
        for (Room room : rooms) {
            int available = inventory.getAvailability(room.roomType);
            if (available > 0) {
                room.displayRoomDetails();
                System.out.println("Available: " + available);
                System.out.println("----------------------");
            }
        }
    }
}
