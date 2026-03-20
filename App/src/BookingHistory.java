import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BookingHistory {
    private final Map<UUID, Reservation> reservationsById;
    private final Set<UUID> cancelledReservationIds;

    public BookingHistory() {
        this.reservationsById = new HashMap<>();
        this.cancelledReservationIds = new HashSet<>();
    }

    public synchronized void addConfirmedReservation(Reservation reservation) {
        this.reservationsById.put(reservation.getReservationId(), reservation);
    }

    public synchronized boolean exists(UUID reservationId) {
        return this.reservationsById.containsKey(reservationId);
    }

    public synchronized boolean isCancelled(UUID reservationId) {
        return this.cancelledReservationIds.contains(reservationId);
    }

    public synchronized boolean isCancellable(UUID reservationId) {
        return exists(reservationId) && !isCancelled(reservationId);
    }

    public synchronized Reservation getReservationById(UUID reservationId) {
        return this.reservationsById.get(reservationId);
    }

    public synchronized void markCancelled(UUID reservationId) {
        if (!exists(reservationId)) {
            throw new ReservationNotFoundException("Cannot cancel. Reservation not found: " + reservationId);
        }
        if (isCancelled(reservationId)) {
            throw new ReservationAlreadyCancelledException("Reservation already cancelled: " + reservationId);
        }
        this.cancelledReservationIds.add(reservationId);
    }

    public synchronized List<Reservation> getConfirmedReservations() {
        List<Reservation> active = new ArrayList<>();
        for (Map.Entry<UUID, Reservation> entry : reservationsById.entrySet()) {
            if (!cancelledReservationIds.contains(entry.getKey())) {
                active.add(entry.getValue());
            }
        }
        return active;
    }

    public synchronized List<Reservation> getCancelledReservations() {
        List<Reservation> cancelled = new ArrayList<>();
        for (UUID id : cancelledReservationIds) {
            Reservation reservation = reservationsById.get(id);
            if (reservation != null) {
                cancelled.add(reservation);
            }
        }
        return cancelled;
    }

    public synchronized int getActiveConfirmedCount() {
        return getConfirmedReservations().size();
    }
}
