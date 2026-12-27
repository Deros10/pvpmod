package pl.pvpmod;

import net.minecraft.util.Identifier;

public class Fonts {
    public static final String[] NAMES = {"Domyślna",
            "Anton",
            "Archivo Black",
            "Poppins",
            "Poppins Bold",
            "Fira Sans",
            "Comic",
            "Hacker",
            "Fantasy",
            "Rycerska",
            "Mono",
            "Serif",
            "Wąska",
            "Carlito",
            "Caladea",
            "Montserrat", "Open Sans", "Roboto", "Source Sans", "DM Sans", "Bitter", "Gelasio", "Lora", "Poppins Light", "Poppins Skos"};

    public static Identifier id(int i) {
        return i == 0 ? Identifier.ofVanilla("default") : Identifier.of("pvpmod", "f" + (i - 1));
    }
    public static Identifier selected() {
        int f = Config.data == null ? 0 : Config.data.font;
        return f > 0 && f < NAMES.length ? id(f) : null;
    }
}
