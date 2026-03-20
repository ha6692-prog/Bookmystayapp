public class ReservationNotFoundException extends BookingCancellationException {
    public ReservationNotFoundException(String message) {
        super(message);
    }
}