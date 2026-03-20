import java.util.LinkedList;
import java.util.Queue;

public class BookingRequestQueue {
    private Queue<Reservation> queue;

    public BookingRequestQueue() {
        this.queue = new LinkedList<>();
    }

    public void addRequest(Reservation reservation) {
        if (reservation == null) {
            throw new InvalidBookingInputException("Cannot enqueue a null reservation.");
        }
        queue.add(reservation);
    }

    public Queue<Reservation> getQueue() {
        return queue;
    }

    public void displayQueue() {
        System.out.println("\n=== Booking Request Queue ===");
        for (Reservation r : queue) {
            System.out.println(r);
        }
    }
}
