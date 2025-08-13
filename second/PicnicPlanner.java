package oops.assignment.second;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class PicnicPlanner {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java PicnicPlanner <word> [maxPrefixLen]");
            return;
        }
        String word = args[0];
        int maxPrefix = 1;
        if (args.length >= 2) {
            try {
                maxPrefix = Math.max(1, Integer.parseInt(args[1]));
            } catch (NumberFormatException ignored) {
                // fallback to 1
            }
        }

        PicnicItemStore fruitStore = new PicnicItemStore();
        CheeseStore cheeseStore = new CheeseStore();
        DrinkStore drinkStore = new DrinkStore();

        try {
            loadFoods("foods.txt", maxPrefix, fruitStore, cheeseStore, drinkStore);
        } catch (IOException e) {
            System.err.println("Error loading foods: " + e.getMessage());
            return;
        }

        List<String> plan = generatePlan(word, maxPrefix, fruitStore, cheeseStore, drinkStore);

        for (String line : plan) {
            System.out.println(line);
        }
    }

    private static void loadFoods(String fileName, int maxPrefix,
                                  PicnicItemStore fruitStore,
                                  CheeseStore cheeseStore,
                                  DrinkStore drinkStore) throws IOException {
        try (FoodItemInputStream fin =
                     new FoodItemInputStream(new FileInputStream(fileName))) {
            FoodItem item;
            while ((item = fin.readItem()) != null) {
                String name = item.getFoodName();
                String lettersOnlyLower = extractFirstKLetters(name, Integer.MAX_VALUE)
                        .toLowerCase(Locale.ROOT);
                int maxK = Math.min(maxPrefix, lettersOnlyLower.length());
                for (int k = 1; k <= maxK; k++) {
                    String key = lettersOnlyLower.substring(0, k);
                    if (item.getFoodType() == FoodType.FRUIT) {
                        fruitStore.put(key, name);
                    } else if (item.getFoodType() == FoodType.CHEESE) {
                        cheeseStore.put(key, name);
                    } else if (item.getFoodType() == FoodType.DRINK) {
                        drinkStore.put(key, name);
                    }
                }
            }
        }
    }

    private static List<String> generatePlan(String word, int maxPrefix,
                                             PicnicItemStore fruitStore,
                                             CheeseStore cheeseStore,
                                             DrinkStore drinkStore) {
        List<String> out = new ArrayList<>();
        Random rnd = new Random();

        int fruits = 0, cheeses = 0, drinks = 0;

        String norm = normalizeLetters(word);
        int i = 0;
        while (i < norm.length()) {
            int startLen = 1 + rnd.nextInt(Math.max(1, maxPrefix));
            String picked = null;
            FoodType pickedType = null;

            boolean placed = false;
            for (int tryLen = Math.min(startLen, maxPrefix); tryLen >= 1 && !placed; tryLen--) {
                if (i + tryLen > norm.length()) continue;
                String key = norm.substring(i, i + tryLen).toLowerCase(Locale.ROOT);

                List<FoodType> preference = choosePreference(fruits, cheeses, drinks, norm.length() - i);

                for (FoodType ft : preference) {
                    String candidate = null;
                    if (ft == FoodType.FRUIT) {
                        candidate = fruitStore.getRandomItem(key);
                    } else if (ft == FoodType.CHEESE) {
                        candidate = cheeseStore.getRandomItem(key);
                    } else if (ft == FoodType.DRINK) {
                        candidate = drinkStore.getRandomItem(key);
                    }
                    if (candidate != null) {
                        picked = candidate;
                        pickedType = ft;
                        i += tryLen;
                        placed = true;
                        break;
                    }
                }
            }

            if (!placed) {
                i += 1;
                continue;
            }

            if (pickedType == FoodType.FRUIT) {
                fruits++;
            } else if (pickedType == FoodType.CHEESE) {
                cheeses++;
            } else if (pickedType == FoodType.DRINK) {
                drinks++;
            }
            out.add(picked);
        }

        return out;
    }

    private static List<FoodType> choosePreference(int fruits, int cheeses, int drinks, int remainingLetters) {
        List<FoodType> order = new ArrayList<>();

        int itemsSoFar = fruits + cheeses + drinks;
        if (itemsSoFar >= 0 && fruits == 0) order.add(FoodType.FRUIT);
        if (itemsSoFar >= 1 && cheeses == 0) order.add(FoodType.CHEESE);
        if (itemsSoFar >= 2 && drinks == 0) order.add(FoodType.DRINK);
        if (drinks > cheeses) order.add(FoodType.CHEESE);

        if (!order.contains(FoodType.FRUIT)) order.add(FoodType.FRUIT);
        if (!order.contains(FoodType.CHEESE)) order.add(FoodType.CHEESE);
        if (!order.contains(FoodType.DRINK)) order.add(FoodType.DRINK);

        return order;
    }

    private static String normalizeLetters(String s) {
        StringBuilder sb = new StringBuilder();
        for (char ch : s.toCharArray()) {
            if (Character.isLetter(ch)) sb.append(Character.toLowerCase(ch));
        }
        return sb.toString();
    }

    private static String extractFirstKLetters(String s, int k) {
        StringBuilder sb = new StringBuilder();
        for (char ch : s.toCharArray()) {
            if (Character.isLetter(ch)) {
                sb.append(ch);
                if (sb.length() == k) break;
            }
        }
        return sb.toString();
    }
}
