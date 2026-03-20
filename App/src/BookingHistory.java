import java.util.ArrayList;
import java.util.List;

public class BookingHistory {
    private List<Reservation> confirmedReservations;

    public BookingHistory() {
        this.confirmedReservations = new ArrayList<>();
    }

    public void addConfirmedReservation(Reservation reservation) {
        this.confirmedReservations.add(reservation);
    }

    public List<Reservation> getConfirmedReservations() {
        return new ArrayList<>(this.confirmedReservations); // Return copy to prevent modification
    }
}
