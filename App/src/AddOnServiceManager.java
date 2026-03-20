import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AddOnServiceManager {
    // Maps reservation ID to a list of selected add-on services
    private Map<UUID, List<AddOnService>> reservationServices;

    public AddOnServiceManager() {
        this.reservationServices = new HashMap<>();
    }

    /**
     * Attaches an add-on service to an existing reservation.
     * Core booking state remains unchanged.
     */
    public void addServiceToReservation(UUID reservationId, AddOnService service) {
        reservationServices.computeIfAbsent(reservationId, k -> new ArrayList<>()).add(service);
    }

    /**
     * Retrieves the list of services for a given reservation ID.
     */
    public List<AddOnService> getServicesForReservation(UUID reservationId) {
        return reservationServices.getOrDefault(reservationId, new ArrayList<>());
    }

    /**
     * Calculates the total additional cost for the selected services.
     */
    public double calculateTotalAdditionalCost(UUID reservationId) {
        List<AddOnService> services = getServicesForReservation(reservationId);
        double totalCost = 0.0;
        for (AddOnService service : services) {
            totalCost += service.getCost();
        }
        return totalCost;
    }
}
