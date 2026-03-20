public class BreakfastService implements AddOnService {
    @Override
    public String getName() {
        return "Breakfast";
    }

    @Override
    public double getCost() {
        return 25.0; // Fixed cost for breakfast
    }
}
