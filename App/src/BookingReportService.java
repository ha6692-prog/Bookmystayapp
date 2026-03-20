import java.util.List;

public class BookingReportService {
    private BookingHistory bookingHistory;

    public BookingReportService(BookingHistory bookingHistory) {
        this.bookingHistory = bookingHistory;
    }

    public void generateSummaryReport() {
        System.out.println("\n=== Booking Summary Report ===");
        List<Reservation> history = bookingHistory.getConfirmedReservations();
        
        if (history.isEmpty()) {
            System.out.println("No confirmed bookings found.");
            return;
        }

        System.out.println("Total Confirmed Bookings: " + history.size());
        for (int i = 0; i < history.size(); i++) {
            System.out.println((i + 1) + ". " + history.get(i).toString());
        }
    }
}
