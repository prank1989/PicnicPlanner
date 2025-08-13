package oops.assignment.second;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class FoodItemInputStream extends InputStream {
    private final InputStream underlying;
    private final BufferedReader reader;

    public FoodItemInputStream(InputStream input) {
        this.underlying = input;
        this.reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
    }

    /** Read one FoodItem per line: "FRUIT name", "DRINK name", "CHEESE name". Returns null on EOF. */
    public FoodItem readItem() throws IOException {
        String line = reader.readLine();
        if (line == null) return null;
        line = line.trim();
        if (line.isEmpty()) return null; // ignore blank lines
        int sp = line.indexOf(' ');
        if (sp <= 0 || sp == line.length() - 1) {
            throw new IOException("Invalid line format: " + line);
        }
        String typeStr = line.substring(0, sp).trim();
        String name = line.substring(sp + 1).trim();
        FoodType type;
        try {
            type = FoodType.valueOf(typeStr.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IOException("Unknown food type: " + typeStr);
        }
        return new FoodItem(type, name);
    }

    /** Ensure underlying resources are closed. */
    @Override
    public void close() throws IOException {
        try {
            reader.close();
        } finally {
            underlying.close();
        }
    }

    /** InputStream abstract method – delegate to underlying stream. */
    @Override
    public int read() throws IOException {
        return underlying.read();
    }
}

