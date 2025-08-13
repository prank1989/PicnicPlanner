package oops.assignment.second;

import java.util.*;

public class PicnicItemStore {
    private final Map<String, List<String>> map = new HashMap<>();
    private final Random rnd = new Random();

    public PicnicItemStore() { }

    /** Add (case-insensitive) mapping from key -> item without overwriting existing entries. */
    public void put(String key, String item) {
        if (key == null || item == null) return;
        String k = key.toLowerCase(Locale.ROOT);
        map.computeIfAbsent(k, kk -> new ArrayList<>()).add(item);
    }

    /** Return random item for key with the matched key letters capitalized and the rest lower-cased. */
    public String getRandomItem(String key) {
        if (key == null) return null;
        String k = key.toLowerCase(Locale.ROOT);
        List<String> items = map.get(k);
        if (items == null || items.isEmpty()) return null;
        String chosen = items.get(rnd.nextInt(items.size()));
        int lettersToCap = countLetters(k);
        return capitalizeFirstNLetters(chosen, lettersToCap);
    }

    /** Utility: count alphabetic characters in s. */
    protected static int countLetters(String s) {
        int c = 0;
        for (char ch : s.toCharArray()) if (Character.isLetter(ch)) c++;
        return c;
    }

    /**
     * Capitalize first N alphabetic characters of the string; all other letters become lower-case.
     * Non-letters are preserved as-is.
     */
    protected static String capitalizeFirstNLetters(String s, int n) {
        StringBuilder sb = new StringBuilder(s.length());
        int taken = 0;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (Character.isLetter(ch)) {
                if (taken < n) {
                    sb.append(Character.toUpperCase(ch));
                    taken++;
                } else {
                    sb.append(Character.toLowerCase(ch));
                }
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }
}
