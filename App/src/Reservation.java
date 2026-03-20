import java.util.UUID;

public class Reservation {
    private String guestName;
    private String roomType;
    private UUID reservationId;

    public Reservation(String guestName, String roomType) {
        if (guestName == null || guestName.trim().isEmpty()) {
            throw new InvalidBookingInputException("Guest name is required.");
        }
        if (roomType == null || roomType.trim().isEmpty()) {
            throw new InvalidBookingInputException("Room type is required.");
        }
        this.guestName = guestName.trim();
        this.roomType = roomType.trim();
        this.reservationId = UUID.randomUUID();
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public UUID getReservationId() {
        return reservationId;
    }

    @Override
    public String toString() {
        return "Reservation[ID=" + reservationId + ", Guest=" + guestName + ", RoomType=" + roomType + "]";
    }
}
