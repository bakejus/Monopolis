package ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Font;

public class UIStyleFlyweight {
    private final Font font;
    private final Color color;

    public UIStyleFlyweight(Font font, Color color) {
        this.font = font;
        this.color = color;
    }

    public Font getFont() {
        return font;
    }

    public Color getColor() {
        return color;
    }

    public void applyTo(JComponent component) {
        if (font != null) {
            component.setFont(font);
        }
        if (color != null) {
            component.setBackground(color);
        }
    }
}