import java.util.HashMap;
import java.util.Map;


class RoomInventory {

    private Map<String, Integer> roomAvailability;

    public RoomInventory() {
        roomAvailability = new HashMap<>();
        initializeInventory();
    }

    private void initializeInventory() {
        roomAvailability.put("Single Room", 5);
        roomAvailability.put("Double Room", 3);
        roomAvailability.put("Suite Room", 2);
    }

    public Map<String, Integer> getRoomAvailability() {
        return roomAvailability;
    }
}


class Room {

    private String type;
    private int beds;
    private int size;
    private double price;

    public Room(String type, int beds, int size, double price) {
        this.type = type;
        this.beds = beds;
        this.size = size;
        this.price = price;
    }

    public String getType() {
        return type;
    }

    public int getBeds() {
        return beds;
    }

    public int getSize() {
        return size;
    }

    public double getPrice() {
        return price;
    }
}


class SearchService {

    private RoomInventory inventory;
    private Map<String, Room> rooms;

    public SearchService(RoomInventory inventory, Map<String, Room> rooms) {
        this.inventory = inventory;
        this.rooms = rooms;
    }


    public void searchAvailableRooms() {

        System.out.println("Available Rooms:\n");

        Map<String, Integer> availability = inventory.getRoomAvailability();

        for (String roomType : rooms.keySet()) {

            int availableCount = availability.get(roomType);

            // Defensive check: show only available rooms
            if (availableCount > 0) {
                Room room = rooms.get(roomType);

                System.out.println(roomType + ":");
                System.out.println("Beds: " + room.getBeds());
                System.out.println("Size: " + room.getSize() + " sqft");
                System.out.println("Price per night: " + room.getPrice());
                System.out.println("Available Rooms: " + availableCount);
                System.out.println();
            }
        }
    }
}

public class UseCase4RoomSearch {

    public static void main(String[] args) {

        // Initialize inventory
        RoomInventory inventory = new RoomInventory();

        // Create room domain objects
        Map<String, Room> rooms = new HashMap<>();

        rooms.put("Single Room", new Room("Single Room", 1, 250, 1500.0));
        rooms.put("Double Room", new Room("Double Room", 2, 400, 2500.0));
        rooms.put("Suite Room", new Room("Suite Room", 3, 750, 5000.0));

        // Search service (read-only access)
        SearchService searchService = new SearchService(inventory, rooms);

        // Perform search
        searchService.searchAvailableRooms();
    }
}