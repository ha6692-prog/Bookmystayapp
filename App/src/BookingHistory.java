import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BookingHistory {
    private Map<UUID, Reservation> reservationsById;
    private Set<UUID> cancelledReservationIds;

    public BookingHistory() {
        this.reservationsById = new HashMap<>();
        this.cancelledReservationIds = new HashSet<>();
    }

    public void addConfirmedReservation(Reservation reservation) {
        this.reservationsById.put(reservation.getReservationId(), reservation);
    }

    public boolean exists(UUID reservationId) {
        return this.reservationsById.containsKey(reservationId);
    }

    public boolean isCancelled(UUID reservationId) {
        return this.cancelledReservationIds.contains(reservationId);
    }

    public boolean isCancellable(UUID reservationId) {
        return exists(reservationId) && !isCancelled(reservationId);
    }

    public Reservation getReservationById(UUID reservationId) {
        return this.reservationsById.get(reservationId);
    }

    public void markCancelled(UUID reservationId) {
        if (!exists(reservationId)) {
            throw new ReservationNotFoundException("Cannot cancel. Reservation not found: " + reservationId);
        }
        if (isCancelled(reservationId)) {
            throw new ReservationAlreadyCancelledException("Reservation already cancelled: " + reservationId);
        }
        this.cancelledReservationIds.add(reservationId);
    }

    public List<Reservation> getConfirmedReservations() {
        List<Reservation> active = new ArrayList<>();
        for (Map.Entry<UUID, Reservation> entry : reservationsById.entrySet()) {
            if (!cancelledReservationIds.contains(entry.getKey())) {
                active.add(entry.getValue());
            }
        }
        return active;
    }

    public List<Reservation> getCancelledReservations() {
        List<Reservation> cancelled = new ArrayList<>();
        for (UUID id : cancelledReservationIds) {
            Reservation reservation = reservationsById.get(id);
            if (reservation != null) {
                cancelled.add(reservation);
            }
        }
        return cancelled;
    }
}
