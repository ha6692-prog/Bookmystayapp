public class SpaService implements AddOnService {
    @Override
    public String getName() {
        return "Spa Access";
    }

    @Override
    public double getCost() {
        return 75.0; // Fixed cost for spa access
    }
}
