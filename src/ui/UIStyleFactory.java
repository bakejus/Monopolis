package ui;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;
import java.util.Map;

public class UIStyleFactory {
    private static final Map<String, UIStyleFlyweight> cache = new HashMap<>();

    public static UIStyleFlyweight getFont(String name, int style, int size) {
        String key = "FONT_" + name + "_" + style + "_" + size;
        if (!cache.containsKey(key)) {
            cache.put(key, new UIStyleFlyweight(new Font(name, style, size), null));
            System.out.println("[Flyweight] Created font: " + key + " (Total cached: " + cache.size() + ")");
        }
        return cache.get(key);
    }

    public static UIStyleFlyweight getColor(int r, int g, int b) {
        int rgb = (0xFF << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
        return getColor(rgb);
    }

    public static UIStyleFlyweight getColor(int rgb) {
        String key = "COLOR_" + rgb;
        if (!cache.containsKey(key)) {
            cache.put(key, new UIStyleFlyweight(null, new Color(rgb)));
            System.out.println("[Flyweight] Created color: " + key + " (Total cached: " + cache.size() + ")");
        }
        return cache.get(key);
    }

    public static int getCacheSize() {
        return cache.size();
    }
}