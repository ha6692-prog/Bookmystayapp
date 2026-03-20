import java.util.LinkedList;
import java.util.Queue;

public class BookingRequestQueue {
    private final Queue<Reservation> queue;

    public BookingRequestQueue() {
        this.queue = new LinkedList<>();
    }

    public synchronized void addRequest(Reservation reservation) {
        if (reservation == null) {
            throw new InvalidBookingInputException("Cannot enqueue a null reservation.");
        }
        queue.add(reservation);
    }

    public synchronized Reservation pollRequest() {
        return queue.poll();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }

    public synchronized int size() {
        return queue.size();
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
