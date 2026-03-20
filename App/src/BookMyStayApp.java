import java.util.ArrayList;
import java.util.List;

public class BookMyStayApp {

    public static void main(String[] args) {

        System.out.println("===== BookMyStayApp v1.0 =====");

        // Create Room Objects
        Room single = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suite = new SuiteRoom();

        // Store rooms in list (polymorphism)
        List<Room> rooms = new ArrayList<>();
        rooms.add(single);
        rooms.add(doubleRoom);
        rooms.add(suite);

        // Initialize inventory (UC3)
        RoomInventory inventory = new RoomInventory();

        // Initialize search service (UC4)
        SearchService searchService = new SearchService(inventory);

        // Perform search (READ ONLY)
        searchService.searchAvailableRooms(rooms);

        // Verify inventory unchanged
        System.out.println("\n=== Inventory After Search (unchanged) ===");
        inventory.displayInventory();
    }
}