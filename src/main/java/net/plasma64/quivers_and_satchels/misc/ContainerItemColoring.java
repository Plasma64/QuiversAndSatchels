package net.plasma64.quivers_and_satchels.misc;

import static net.minecraft.util.FastColor.ARGB32.color;

public class ContainerItemColoring {
    public static int colorFromFloat(float alpha, float red, float green, float blue) {
        return color(
                (int) (alpha * 255),
                (int) (red * 255),
                (int) (green * 255),
                (int) (blue * 255)
        );
    }
}
