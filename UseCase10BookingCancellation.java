import java.util.*;

// ---------------- Reservation ----------------
class Reservation {

    private static int counter = 1;

    private final String reservationId;
    private final String guestName;
    private final String roomType;
    private final List<String> addOnServices = new ArrayList<>();
    private boolean isCancelled = false;

    public Reservation(String guestName, String roomType) {
        this.reservationId = "RES" + counter++;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public List<String> getAddOnServices() { return addOnServices; }

    public boolean isCancelled() { return isCancelled; }
    public void cancel() { isCancelled = true; }
}

// ---------------- Queue (UC5) ----------------
class BookingRequestQueue {

    private final Queue<Reservation> queue = new LinkedList<>();

    public void addRequest(Reservation r) {
        queue.offer(r);
    }

    public Reservation getNextRequest() {
        return queue.poll();
    }

    public boolean hasPendingRequests() {
        return !queue.isEmpty();
    }
}

// ---------------- Inventory (UC6) ----------------
class RoomInventory {
    private final Map<String, Integer> rooms = new HashMap<>();

    public RoomInventory() {
        rooms.put("Single", 2);
        rooms.put("Double", 2);
        rooms.put("Suite", 1);
    }

    public int getAvailable(String type) {
        return rooms.getOrDefault(type, 0);
    }

    public void book(String type) throws Exception {
        if (getAvailable(type) <= 0) {
            throw new Exception("No rooms available.");
        }
        rooms.put(type, getAvailable(type) - 1);
    }

    public void release(String type) {
        rooms.put(type, getAvailable(type) + 1);
    }

    public void display() {
        System.out.println("\nInventory:");
        for (String t : rooms.keySet()) {
            System.out.println(t + " : " + rooms.get(t));
        }
    }
}

// ---------------- History (UC8) ----------------
class BookingHistory {
    private final Map<String, Reservation> history = new HashMap<>();

    public void add(Reservation r) {
        history.put(r.getReservationId(), r);
    }

    public Reservation get(String id) {
        return history.get(id);
    }

    public Collection<Reservation> getAll() {
        return history.values();
    }
}

// ---------------- Validator (UC9) ----------------
class BookingValidator {

    private static final List<String> VALID =
            Arrays.asList("Single", "Double", "Suite");

    public static void validate(String name, String type, int available)
            throws Exception {

        if (name == null || name.trim().isEmpty()) {
            throw new Exception("Invalid guest name.");
        }

        if (!VALID.contains(type)) {
            throw new Exception("Invalid room type.");
        }

        if (available <= 0) {
            throw new Exception("Room not available.");
        }
    }
}

// ---------------- Cancellation (UC10) ----------------
class CancellationService {

    private final Stack<String> rollbackStack = new Stack<>();

    public void cancel(String id, BookingHistory history, RoomInventory inventory)
            throws Exception {

        Reservation r = history.get(id);

        if (r == null) {
            throw new Exception("Reservation not found.");
        }

        if (r.isCancelled()) {
            throw new Exception("Already cancelled.");
        }

        // Push for rollback tracking
        rollbackStack.push(id);

        // Restore inventory
        inventory.release(r.getRoomType());

        // Mark cancelled
        r.cancel();

        System.out.println("Cancelled: " + id);
    }

    public void showStack() {
        System.out.println("Rollback Stack: " + rollbackStack);
    }
}

// ---------------- MAIN ----------------
public class UseCase10BookingCancellation {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        BookingRequestQueue queue = new BookingRequestQueue();
        RoomInventory inventory = new RoomInventory();
        BookingHistory history = new BookingHistory();
        CancellationService cancelService = new CancellationService();

        while (true) {

            System.out.println("\n1. Add Booking Request");
            System.out.println("2. Process Requests");
            System.out.println("3. Cancel Booking");
            System.out.println("4. View History");
            System.out.println("5. Exit");

            System.out.print("Choose: ");
            int choice = Integer.parseInt(sc.nextLine());

            try {
                switch (choice) {

                    // -------- Add request (UC5) --------
                    case 1:
                        inventory.display();
                        System.out.print("Guest Name: ");
                        String name = sc.nextLine();

                        System.out.print("Room Type: ");
                        String type = sc.nextLine();

                        Reservation r = new Reservation(name, type);

                        System.out.print("Add-on services (Breakfast,Spa leave empty for none): ");
                        String services = sc.nextLine();
                        if (!services.trim().isEmpty()) {
                            String[] parts = services.split(",");
                            for (String s : parts) {
                                r.getAddOnServices().add(s.trim());
                            }
                        }

                        queue.addRequest(r);

                        System.out.println("Request Added: " + r.getReservationId());
                        break;

                    // -------- Process queue (UC5 → UC6 → UC9 → UC8) --------
                    case 2:
                        while (queue.hasPendingRequests()) {

                            Reservation req = queue.getNextRequest();

                            try {
                                BookingValidator.validate(
                                        req.getGuestName(),
                                        req.getRoomType(),
                                        inventory.getAvailable(req.getRoomType())
                                );

                                inventory.book(req.getRoomType());
                                history.add(req);

                                System.out.println("Booked: " + req.getReservationId());

                            } catch (Exception e) {
                                System.out.println("Failed for "
                                        + req.getReservationId() + ": " + e.getMessage());
                            }
                        }
                        break;

                    // -------- Cancellation (UC10) --------
                    case 3:
                        System.out.print("Enter Reservation ID: ");
                        String id = sc.nextLine();

                        cancelService.cancel(id, history, inventory);
                        cancelService.showStack();
                        break;

                    // -------- View history --------
                    case 4:
                        System.out.println("\n--- History ---");
                        Collection<Reservation> allReservations = history.getAll();
                        if (allReservations.isEmpty()) {
                            System.out.println("No bookings in history.");
                        } else {
                            for (Reservation res : allReservations) {
                                System.out.println(
                                        res.getReservationId() + " | " +
                                        res.getGuestName() + " | " +
                                        res.getRoomType() + " | " +
                                        (res.isCancelled() ? "Cancelled" : "Active") + " | " +
                                        "Add-ons: " + (res.getAddOnServices().isEmpty() ? "None" : String.join(", ", res.getAddOnServices()))
                                );
                            }
                        }
                        break;

                    case 5:
                        System.out.println("Exiting...");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}