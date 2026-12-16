package net.satsu.ironman.paint;

import net.satsu.ironman.SatsuProperties;
import net.threetag.palladium.util.property.PalladiumProperty;

public enum SuitColor {
    PRIMARY("Primary", SatsuProperties.SATSU_IRON_MAN_ADDON_PRIMARY_COLOUR, "main_color"),
    SECONDARY("Secondary", SatsuProperties.SATSU_IRON_MAN_ADDON_SECONDARY_COLOUR, "secondary_color"),
    TERTIARY("Tertiary", SatsuProperties.SATSU_IRON_MAN_ADDON_TERTIARY_COLOUR, "thirty_color"),
    CORE("Core", SatsuProperties.SATSU_IRON_MAN_ADDON_BEAM_CORE_COLOR, "beam_core_color"),
    REPULSOR("Repulsor", SatsuProperties.SATSU_IRON_MAN_ADDON_BEAM_GLOW_COLOR, "beam_glow_color");

    private final String label;
    private final PalladiumProperty<Integer> property;
    private final String nbtKey;

    SuitColor(String label, PalladiumProperty<Integer> property, String nbtKey) {
        this.label = label;
        this.property = property;
        this.nbtKey = nbtKey;
    }

    public String label() {
        return this.label;
    }

    public PalladiumProperty<Integer> property() {
        return this.property;
    }

    public String nbtKey() {
        return this.nbtKey;
    }

    public SuitColor next() {
        return values()[(this.ordinal() + 1) % values().length];
    }
}
