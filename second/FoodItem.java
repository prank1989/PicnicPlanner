package oops.assignment.second;

public class FoodItem {
    private final FoodType type;
    private final String name;

    public FoodItem(FoodType type, String name) {
        this.type = type;
        this.name = name;
    }

    public FoodType getFoodType() {
        return type;
    }

    public String getFoodName() {
        return name;
    }
}

