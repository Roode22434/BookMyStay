import java.util.*;

// Core Reservation class (unchanged)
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

    public String getReservationId() {
        return reservationId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }
}

// Add-On Service class
class AddOnService {
    private String serviceName;
    private double cost;

    public AddOnService(String serviceName, double cost) {
        this.serviceName = serviceName;
        this.cost = cost;
    }

    public String getServiceName() {
        return serviceName;
    }

    public double getCost() {
        return cost;
    }
}

// Manager class for handling add-ons
class AddOnServiceManager {

    // Map<ReservationID, List of Services>
    private Map<String, List<AddOnService>> serviceMap = new HashMap<>();

    // Add service to reservation
    public void addService(String reservationId, AddOnService service) {
        serviceMap.putIfAbsent(reservationId, new ArrayList<>());
        serviceMap.get(reservationId).add(service);
    }

    // Get services for a reservation
    public List<AddOnService> getServices(String reservationId) {
        return serviceMap.getOrDefault(reservationId, new ArrayList<>());
    }

    // Calculate total additional cost
    public double calculateTotalCost(String reservationId) {
        double total = 0.0;
        List<AddOnService> services = getServices(reservationId);

        for (AddOnService service : services) {
            total += service.getCost();
        }
        return total;
    }
}

// Main class
public class UseCase7AddOnServiceSelection {

    public static void main(String[] args) {

        System.out.println("Add-On Service Selection\n");

        // Create reservation
        Reservation res = new Reservation("Abhi", "Deluxe");

        // Create add-on services
        AddOnService breakfast = new AddOnService("Breakfast", 500);
        AddOnService spa = new AddOnService("Spa", 1500);
        AddOnService airportPickup = new AddOnService("Airport Pickup", 800);

        // Manager
        AddOnServiceManager manager = new AddOnServiceManager();

        // Guest selects services
        manager.addService(res.getReservationId(), breakfast);
        manager.addService(res.getReservationId(), spa);
        manager.addService(res.getReservationId(), airportPickup);

        // Display details
        System.out.println("Reservation ID: " + res.getReservationId());
        System.out.println("Guest Name: " + res.getGuestName());
        System.out.println("Room Type: " + res.getRoomType());

        System.out.println("\nSelected Add-On Services:");
        for (AddOnService service : manager.getServices(res.getReservationId())) {
            System.out.println("- " + service.getServiceName() + " : ₹" + service.getCost());
        }

        // Total cost
        double totalCost = manager.calculateTotalCost(res.getReservationId());
        System.out.println("\nTotal Add-On Cost: ₹" + totalCost);
    }
}