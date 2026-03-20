import java.util.List;

public class BookingReportService {
    private BookingHistory bookingHistory;

    public BookingReportService(BookingHistory bookingHistory) {
        this.bookingHistory = bookingHistory;
    }

    public void generateSummaryReport() {
        System.out.println("\n=== Booking Summary Report ===");
        List<Reservation> confirmed = bookingHistory.getConfirmedReservations();
        List<Reservation> cancelled = bookingHistory.getCancelledReservations();

        if (confirmed.isEmpty() && cancelled.isEmpty()) {
            System.out.println("No booking records found.");
            return;
        }

        System.out.println("Total Active Confirmed Bookings: " + confirmed.size());
        for (int i = 0; i < confirmed.size(); i++) {
            System.out.println((i + 1) + ". " + confirmed.get(i).toString());
        }

        System.out.println("Total Cancelled Bookings: " + cancelled.size());
        for (int i = 0; i < cancelled.size(); i++) {
            System.out.println((i + 1) + ". " + cancelled.get(i).toString());
        }
    }
}
