public class InvalidBookingValidator {
    private final RoomInventory inventory;

    public InvalidBookingValidator(RoomInventory inventory) {
        if (inventory == null) {
            throw new InvalidInventoryStateException("Inventory cannot be null.");
        }
        this.inventory = inventory;
    }

    public void validateReservationInput(String guestName, String roomType) {
        if (guestName == null || guestName.trim().isEmpty()) {
            throw new InvalidBookingInputException("Guest name is required.");
        }
        if (roomType == null || roomType.trim().isEmpty()) {
            throw new InvalidBookingInputException("Room type is required.");
        }
        String normalizedRoomType = roomType.trim();
        if (!inventory.isSupportedRoomType(normalizedRoomType)) {
            throw new InvalidBookingInputException(
                    "Unsupported room type '" + normalizedRoomType + "'. Supported types: "
                            + inventory.getSupportedRoomTypes());
        }
    }

    public void validateReservation(Reservation reservation) {
        if (reservation == null) {
            throw new InvalidBookingInputException("Reservation cannot be null.");
        }
        validateReservationInput(reservation.getGuestName(), reservation.getRoomType());
    }

    public void validateInventoryTransition(String roomType, int currentCount, int nextCount) {
        if (!inventory.isSupportedRoomType(roomType)) {
            throw new InvalidInventoryStateException("Cannot update inventory for unsupported room type: " + roomType);
        }
        if (currentCount < 0) {
            throw new InvalidInventoryStateException(
                    "Inventory is already invalid for " + roomType + ": current count is negative.");
        }
        if (nextCount < 0) {
            throw new InvalidInventoryStateException(
                    "Inventory update would make count negative for " + roomType + ".");
        }
    }
}