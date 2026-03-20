import java.util.UUID;

/**
 * Reservation represents a guest's intent to book a room.
 */
public class Reservation {
    private String guestName;
    private String roomType;
    private UUID reservationId;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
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
