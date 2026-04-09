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

// ---------------- Thread-Safe Queue ----------------
class BookingRequestQueue {

    private final Queue<Reservation> queue = new LinkedList<>();

    public synchronized void addRequest(Reservation r) {
        queue.offer(r);
        System.out.println(Thread.currentThread().getName() +
                " added " + r.getReservationId());
    }

    public synchronized Reservation getNextRequest() {
        return queue.poll();
    }

    public synchronized boolean hasPendingRequests() {
        return !queue.isEmpty();
    }
}

// ---------------- Thread-Safe Inventory ----------------
class RoomInventory {
    private final Map<String, Integer> rooms = new HashMap<>();

    public RoomInventory() {
        rooms.put("Single", 2);
        rooms.put("Double", 2);
        rooms.put("Suite", 1);
    }

    public synchronized boolean book(String type) {
        int available = rooms.getOrDefault(type, 0);
        if (available <= 0) return false;
        rooms.put(type, available - 1);
        return true;
    }

    public synchronized void release(String type) {
        rooms.put(type, rooms.getOrDefault(type, 0) + 1);
    }

    public synchronized void display() {
        System.out.println("\nInventory:");
        for (String t : rooms.keySet()) {
            System.out.println(t + " : " + rooms.get(t));
        }
    }
}

// ---------------- Booking History ----------------
class BookingHistory {
    private final Map<String, Reservation> history = new HashMap<>();

    public synchronized void add(Reservation r) {
        history.put(r.getReservationId(), r);
    }

    public synchronized Reservation get(String id) {
        return history.get(id);
    }

    public synchronized Collection<Reservation> getAll() {
        return history.values();
    }
}

// ---------------- Validator ----------------
class BookingValidator {
    private static final List<String> VALID = Arrays.asList("Single","Double","Suite");

    public static void validate(String name, String type, int available) throws Exception {
        if (name == null || name.trim().isEmpty())
            throw new Exception("Invalid guest name.");
        if (!VALID.contains(type))
            throw new Exception("Invalid room type.");
        if (available <= 0)
            throw new Exception("Room not available.");
    }
}

// ---------------- Cancellation Service ----------------
class CancellationService {
    private final Stack<String> rollbackStack = new Stack<>();

    public synchronized void cancel(String id, BookingHistory history, RoomInventory inventory) throws Exception {
        Reservation r = history.get(id);
        if (r == null) throw new Exception("Reservation not found.");
        if (r.isCancelled()) throw new Exception("Already cancelled.");

        rollbackStack.push(id);
        inventory.release(r.getRoomType());
        r.cancel();

        System.out.println("Cancelled: " + id);
    }

    public synchronized void showStack() {
        System.out.println("Rollback Stack: " + rollbackStack);
    }
}

// ---------------- Booking Processor Thread ----------------
class BookingProcessor extends Thread {

    private final BookingRequestQueue queue;
    private final RoomInventory inventory;
    private final BookingHistory history;

    public BookingProcessor(String name, BookingRequestQueue queue,
                            RoomInventory inventory, BookingHistory history) {
        super(name);
        this.queue = queue;
        this.inventory = inventory;
        this.history = history;
    }

    @Override
    public void run() {
        while (true) {
            Reservation req;
            synchronized (queue) {
                if (!queue.hasPendingRequests()) break;
                req = queue.getNextRequest();
            }
            if (req != null) {
                try {
                    // Validate
                    BookingValidator.validate(
                            req.getGuestName(),
                            req.getRoomType(),
                            inventory.book(req.getRoomType()) ? 1 : 0
                    );

                    // If booking successful
                    history.add(req);
                    System.out.println(getName() + " booked " + req.getReservationId());

                } catch (Exception e) {
                    System.out.println(getName() + " FAILED " + req.getReservationId() +
                            " (" + e.getMessage() + ")");
                }
            }
        }
    }
}

// ---------------- MAIN ----------------
public class UseCase11ConcurrentBookingSimulation {

    public static void main(String[] args) throws InterruptedException {

        Scanner sc = new Scanner(System.in);

        BookingRequestQueue queue = new BookingRequestQueue();
        RoomInventory inventory = new RoomInventory();
        BookingHistory history = new BookingHistory();
        CancellationService cancelService = new CancellationService();

        // --- User input to add multiple requests ---
        System.out.println("Add 5 booking requests:");
        for (int i=0; i<5; i++) {
            inventory.display();
            System.out.print("Guest Name: ");
            String name = sc.nextLine();
            System.out.print("Room Type: ");
            String type = sc.nextLine();
            Reservation r = new Reservation(name, type);

            System.out.print("Add-on services (comma separated, leave blank for none): ");
            String services = sc.nextLine();
            if (!services.trim().isEmpty()) {
                for (String s : services.split(",")) r.getAddOnServices().add(s.trim());
            }

            queue.addRequest(r);
        }

        // --- Start multiple threads to process requests concurrently ---
        BookingProcessor t1 = new BookingProcessor("Thread-1", queue, inventory, history);
        BookingProcessor t2 = new BookingProcessor("Thread-2", queue, inventory, history);
        BookingProcessor t3 = new BookingProcessor("Thread-3", queue, inventory, history);

        t1.start(); t2.start(); t3.start();
        t1.join(); t2.join(); t3.join();

        // --- Show final inventory ---
        inventory.display();

        // --- View booking history ---
        System.out.println("\nBooking History:");
        for (Reservation r : history.getAll()) {
            System.out.println(
                    r.getReservationId() + " | " +
                    r.getGuestName() + " | " +
                    r.getRoomType() + " | " +
                    "Add-ons: " + (r.getAddOnServices().isEmpty() ? "None" : String.join(", ", r.getAddOnServices()))
            );
        }

        sc.close();
    }
}