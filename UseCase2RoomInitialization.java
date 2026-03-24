public class UseCase2RoomInitialization {
    public abstract class Room {

        protected int numberOfBeds;
        protected int squareFeet;
        protected double pricePerNight;

        public Room(int numberOfBeds, int squareFeet, double pricePerNight) {
            this.numberOfBeds = numberOfBeds;
            this.squareFeet = squareFeet;
            this.pricePerNight = pricePerNight;
        }

        // Common behavior
        public void displayDetails() {
            System.out.println("Beds: " + numberOfBeds);
            System.out.println("Size: " + squareFeet + " sq.ft");
            System.out.println("Price: $" + pricePerNight + " per night");
        }

        // Abstract method (forces specialization)
        public abstract String getRoomType();
    }

    public class SingleRoom extends Room {

        public SingleRoom() {
            super(1, 200, 1500.0);
        }

        @Override
        public String getRoomType() {
            return "Single Room";
        }
    }

    public class DoubleRoom extends Room {

        public DoubleRoom() {
            super(2, 400, 2500.0);
        }

        @Override
        public String getRoomType() {
            return "Double Room";
        }
    }

    public class SuiteRoom extends Room {

        public SuiteRoom() {
            super(3, 750, 5000.0);
        }

        @Override
        public String getRoomType() {
            return "Suite Room";
        }
    }


    public void main(String[] args) {

        // Create room objects
        Room singleRoom = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suiteRoom = new SuiteRoom();

        // Static availability (simple variables)
        int singleAvailable = 5;
        int doubleAvailable = 3;
        int suiteAvailable = 2;

        // Display details
        System.out.println("=== Room Details ===\n");

        displayRoom(singleRoom, singleAvailable);
        displayRoom(doubleRoom, doubleAvailable);
        displayRoom(suiteRoom, suiteAvailable);
    }

    private static void displayRoom(Room room, int availability) {
        System.out.println(room.getRoomType());
        room.displayDetails();
        System.out.println("Available: " + availability);
        System.out.println("------------------------");
    }
}