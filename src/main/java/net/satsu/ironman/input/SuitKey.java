package net.satsu.ironman.input;

import java.util.Optional;

public enum SuitKey {

    OPEN_EQUIPMENT("satsu_iron_man_addon.open_equipment_pressed", Mode.PULSE),
    REFRESH_HEAT("satsu_iron_man_addon.refresh_heat_pressed", Mode.PULSE),
    TARGET_LOCK("satsu_iron_man_addon.targetLockKey_pressed", Mode.PULSE),
    WEAPONS_SYSTEM("satsu_iron_man_addon.weaponsSystemKey_pressed", Mode.PULSE),
    SHIELD_ENABLING("satsu_iron_man_addon.shield_enabling_pressed", Mode.TOGGLE),
    MODULAR("satsu_iron_man_addon.modularkey_pressed", Mode.HOLD);

    private final String dataKey;
    private final Mode mode;

    SuitKey(String dataKey, Mode mode) {
        this.dataKey = dataKey;
        this.mode = mode;
    }

    public String dataKey() {
        return this.dataKey;
    }

    public Mode mode() {
        return this.mode;
    }

    public static Optional<SuitKey> byDataKey(String dataKey) {
        for (SuitKey key : values()) {
            if (key.dataKey.equals(dataKey)) {
                return Optional.of(key);
            }
        }
        return Optional.empty();
    }

    public enum Mode {
        PULSE,
        TOGGLE,
        HOLD
    }
}
