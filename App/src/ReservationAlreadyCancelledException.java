public class ReservationAlreadyCancelledException extends BookingCancellationException {
    public ReservationAlreadyCancelledException(String message) {
        super(message);
    }
}