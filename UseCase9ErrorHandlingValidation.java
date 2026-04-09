import java.util.*;

// Custom Exception
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

// Reservation
class Reservation {
    private static int counter = 1;
    private String reservationId;
    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType) {
        this.reservationId = "RES" + counter++;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
}

// Add-On Service
class AddOnService {
    private String name;
    private double cost;

    public AddOnService(String name, double cost) {
        this.name = name;
        this.cost = cost;
    }

    public String getName() { return name; }
    public double getCost() { return cost; }
}

// Add-On Manager (UC7)
class AddOnServiceManager {
    private Map<String, List<AddOnService>> serviceMap = new HashMap<>();

    public void addService(String resId, AddOnService service) {
        serviceMap.putIfAbsent(resId, new ArrayList<>());
        serviceMap.get(resId).add(service);
    }

    public List<AddOnService> getServices(String resId) {
        return serviceMap.getOrDefault(resId, new ArrayList<>());
    }
}

// Booking History (UC8)
class BookingHistory {
    private List<Reservation> history = new ArrayList<>();

    public void addReservation(Reservation r) {
        history.add(r);
    }

    public List<Reservation> getAll() {
        return new ArrayList<>(history);
    }
}

// Inventory (UC6)
class RoomInventory {
    private Map<String, Integer> rooms = new HashMap<>();

    public RoomInventory() {
        rooms.put("Single", 2);
        rooms.put("Double", 2);
        rooms.put("Suite", 1);
    }

    public int getAvailable(String type) {
        return rooms.getOrDefault(type, 0);
    }

    public void bookRoom(String type) throws InvalidBookingException {
        int count = getAvailable(type);
        if (count <= 0) {
            throw new InvalidBookingException("No rooms available.");
        }
        rooms.put(type, count - 1);
    }

    public void display() {
        System.out.println("\nRoom Availability:");
        for (String t : rooms.keySet()) {
            System.out.println(t + " : " + rooms.get(t));
        }
    }
}

// Validator (UC9)
class BookingValidator {
    private static final List<String> VALID_TYPES =
            Arrays.asList("Single", "Double", "Suite");

    public static void validate(String name, String type, int available)
            throws InvalidBookingException {

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidBookingException("Guest name cannot be empty.");
        }

        if (!VALID_TYPES.contains(type)) {
            throw new InvalidBookingException("Invalid room type.");
        }

        if (available <= 0) {
            throw new InvalidBookingException("Room not available.");
        }
    }
}

// Main
public class UseCase9ErrorHandlingValidation {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        RoomInventory inventory = new RoomInventory();
        BookingHistory history = new BookingHistory();
        AddOnServiceManager addOnManager = new AddOnServiceManager();

        while (true) {
            try {
                inventory.display();

                System.out.print("\nGuest Name: ");
                String name = sc.nextLine();

                System.out.print("Room Type: ");
                String type = sc.nextLine();

                BookingValidator.validate(
                        name, type, inventory.getAvailable(type)
                );

                Reservation res = new Reservation(name, type);
                inventory.bookRoom(type);

                System.out.print("Add Breakfast (500)? yes/no: ");
                if (sc.nextLine().equalsIgnoreCase("yes")) {
                    addOnManager.addService(res.getReservationId(),
                            new AddOnService("Breakfast", 500));
                }

                history.addReservation(res);

                System.out.println("Booking Confirmed! ID: " + res.getReservationId());

            } catch (InvalidBookingException e) {
                System.out.println("Error: " + e.getMessage());
            }

            System.out.print("\nContinue? yes/no: ");
            if (!sc.nextLine().equalsIgnoreCase("yes")) break;
        }

        // Show history
        System.out.println("\n--- Booking History ---");
        for (Reservation r : history.getAll()) {
            System.out.println(r.getReservationId() + " - " + r.getGuestName());
        }

        sc.close();
    }
}