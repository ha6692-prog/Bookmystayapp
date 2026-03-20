import java.util.LinkedList;
import java.util.Queue;

/**
 * BookingRequestQueue manages and orders incoming booking requests.
 * Implements FIFO for fairness.
 */
public class BookingRequestQueue {
    private Queue<Reservation> queue;

    public BookingRequestQueue() {
        this.queue = new LinkedList<>();
    }

    // Add a booking request to the queue
    public void addRequest(Reservation reservation) {
        queue.add(reservation);
    }

    // Peek at the next request (does not remove)
    public Reservation peekNext() {
        return queue.peek();
    }

    // Get the number of requests in the queue
    public int size() {
        return queue.size();
    }

    // Display all queued requests in order
    public void displayQueue() {
        System.out.println("\n=== Booking Request Queue ===");
        for (Reservation r : queue) {
            System.out.println(r);
        }
    }
}
