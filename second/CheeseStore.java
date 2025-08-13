package oops.assignment.second;

public class CheeseStore extends PicnicItemStore {
    @Override
    public String getRandomItem(String key) {
        String base = super.getRandomItem(key);
        return base == null ? null : base + " (cheese)";
    }
}
