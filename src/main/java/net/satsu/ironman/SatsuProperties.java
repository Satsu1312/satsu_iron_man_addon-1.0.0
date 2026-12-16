package net.satsu.ironman;

import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.entity.CustomProjectile;
import net.threetag.palladium.util.property.EntityPropertyHandler;
import net.threetag.palladium.util.property.FloatProperty;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.ArrayList;
import java.util.List;

public final class SatsuProperties {

    private static final List<Entry<?>> ENTRIES = new ArrayList<>();

    public static final PalladiumProperty<Integer> SATSU_NANO_TYPE_OF_SHOOT = integer("satsu_nano_type_of_shoot", 0);
    public static final PalladiumProperty<Integer> SATSU_NANO_TYPE_WEAPON = integer("satsu_nano_type_weapon", 0);
    public static final PalladiumProperty<Integer> SATSU_MASK_VALUE = integer("satsu_mask_value", 1);
    public static final PalladiumProperty<String> SATSU_ARMOR_WEAPON_SYSTEM = string("satsu_armor_weapon_system", "on");
    public static final PalladiumProperty<Integer> SATSU_ARMOR_WEAPON = integer("satsu_armor_weapon", 1);
    public static final PalladiumProperty<String> SATSU_LEFT_ARM = string("satsu_left_arm", "true");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ARMOR_HUD_ENABLED = string("satsu_iron_man_armor_hud_enabled", "false");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ARMOR_HUD_PERSPECTIVE = string("satsu_iron_man_armor_hud_perspective", "first_person");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_NANO_STABILIZER = string("satsu_iron_man_addon_nano_stabilizer", "false");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_REPULSER = string("satsu_iron_man_addon_repulser", "repulser");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_REROUTE_FLIGHT = string("satsu_iron_man_addon_reroute_flight", "false");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_ENABLE_NIGHT_VISION = string("satsu_iron_man_addon_enable_night_vision", "false");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_ENABLE_SCAN = string("satsu_iron_man_addon_enable_scan", "false");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_TRAIL = string("satsu_iron_man_addon_trail", "true");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_WATCH = string("satsu_iron_man_addon_watch", "off");
    public static final PalladiumProperty<String> SATSU_NANO_HEALTH_SPRAY = string("satsu.nano.health.spray", "off");
    public static final PalladiumProperty<String> SATSU_MODEL_50_COLOR = string("satsu.model_50.color", "acf4fd");
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ARMOR_ARC_ENERGY = integer("satsu_iron_man_armor_arc_energy", 10000);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ARMOR_ARC_ENERGY_MAX = integer("satsu_iron_man_armor_arc_energy_max", 10000);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_FLIGHT_SPEED_CHOOSE_MAX = integer("satsu_iron_man_flight_speed_choose_max", 252);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_FLIGHT_SPEED_CHOOSE = integer("satsu_iron_man_flight_speed_choose", 0);
    public static final PalladiumProperty<String> SATSU_IRON_MAN_WAR_MACHINE_TOURRET = string("satsu_iron_man_war_machine_tourret", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_IA_COLOR = string("satsu_iron_man_ia_color", "00a3e9");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_IA_COLOR_BACKGROUND = string("satsu_iron_man_ia_color_background", "00bfff");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_IA_HUD_ADDITIONAL_OPTIONS = string("satsu_iron_man_ia_hud_additional_options", "on");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_IA_NAME = string("satsu_iron_man_ia_name", "none");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_HUD_HORIZON_LOCK = string("satsu_iron_man_hud_horizon_lock", "on");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_MARK_80_DRONE = string("satsu_iron_man_mark_80_drone", "off");
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_MARK_80_DRONE_QUANTITY = integer("satsu_iron_man_mark_80_drone_quantity", 1);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_TECH_KNOWLEDGE_POINTS = integer("satsu_iron_man_tech_knowledge_points", 0);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_TECH_KNOWLEDGE_POINTS_NEXT_POWER = integer("satsu_iron_man_tech_knowledge_points_next_power", 500);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_TECH_KNOWLEDGE_POINTS_NEXT_POWER_REQUIER = integer("satsu_iron_man_tech_knowledge_points_next_power_requier", 1000);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_MARK_86 = integer("satsu_iron_man_mark_86", 1);
    public static final PalladiumProperty<String> SATSU_IRON_MAN_NANO_WEAPONS_SECOND = string("satsu_iron_man_nano_weapons_second", "none");
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_NANO_COUNTS = integer("satsu_iron_man_nano_counts", 10000);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_NANO_COUNTS_MAX = integer("satsu_iron_man_nano_counts_max", 10000);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_MARK_86_PYM_PARTICLE = integer("satsu_iron_man_mark_86_pym_particle", 100);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_MARK_86_PYM_PARTICLE_MAX = integer("satsu_iron_man_mark_86_pym_particle_max", 100);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_QUANTUM_SUIT_PYM_PARTICLE = integer("satsu_iron_man_quantum_suit_pym_particle", 100);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_QUANTUM_SUIT_PYM_PARTICLE_MAX = integer("satsu_iron_man_quantum_suit_pym_particle_max", 100);
    public static final PalladiumProperty<String> SATSU_IRON_MAN_IA_PICKAXE_VELOCITY = string("satsu_iron_man_ia.pickaxe_velocity", "low");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_WAR_MACHINE_OR_IRON_PATRIOT = string("satsu_iron_man_war_machine_or_iron_patriot", "war_machine");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_QUANTUM_SUIT = string("satsu_iron_man_quantum_suit", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_MARK_49_ENERGY_DEPLOY = string("satsu_iron_man_mark_49_energy_deploy", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_BREAK_BLOCK_ATTACK = string("satsu_iron_man_addon_break_block_attack", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_NANO_WATER_MOVEMENT = string("satsu_iron_man_addon_nano_water_movement", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_NANO_FLIGHT_BOOST = string("satsu_iron_man_addon_nano_flight_boost", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_DRAGON_WINGS_FLIGHT_BOOST = string("satsu_iron_man_addon_dragon_wings_flight_boost", "off");
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_IRON_HEART_ENERGY = integer("satsu_iron_man_iron_heart_energy", 10000);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_IRON_HEART_ENERGY_MAX = integer("satsu_iron_man_iron_heart_energy_max", 10000);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_IRON_MAN_ENERGY = integer("satsu_iron_man_iron_man_energy", 10000);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_IRON_MAN_ENERGY_MAX = integer("satsu_iron_man_iron_man_energy_max", 10000);
    public static final PalladiumProperty<String> SATSU_IRON_MAN_IA_ENABLED = string("satsu_iron_man.ia_enabled", "off");
    public static final PalladiumProperty<String> SATSU_WAR_MACHINE_BULLETS_GRENADES = string("satsu_war_machine_bullets_grenades", "off");
    public static final PalladiumProperty<Integer> SATSU_ANIMATION_ARMOR = integer("satsu_animation_armor", 0);
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_HEAD = string("satsu_iron_man_addon.head", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_CHEST = string("satsu_iron_man_addon.chest", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_RIGHT_ARM = string("satsu_iron_man_addon.right_arm", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_LEFT_ARM = string("satsu_iron_man_addon.left_arm", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_RIGHT_SHOULDER = string("satsu_iron_man_addon.right_shoulder", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_LEFT_SHOULDER = string("satsu_iron_man_addon.left_shoulder", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_RIGHT_LEG = string("satsu_iron_man_addon.right_leg", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_LEFT_LEG = string("satsu_iron_man_addon.left_leg", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_ALL = string("satsu_iron_man_addon.all", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_ARMOR_ACTIVATED = string("satsu_iron_man_addon_armor_activated", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_ARMOR_RECHARGE_MODE = string("satsu_iron_man_addon_armor_recharge_mode", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_MARK_PROPERTY = string("satsu_iron_man_addon_mark_property", "mark_1");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_REPULSER_STRENGHT = string("satsu_iron_man_addon_repulser_strenght", "normal");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_DEVICE_REPULSER = string("satsu_iron_man_addon_device_repulser", "on");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_EXTREMIS_3_0 = string("satsu_iron_man_addon_extremis_3_0", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_MODULAR_ARMOR_TOUGHNESS = string("satsu_iron_man_addon_modular_armor.toughness", "none");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_MODULAR_ARMOR_FLIGHT_SPEED = string("satsu_iron_man_addon_modular_armor.flight_speed", "none");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_MODULAR_ARMOR_STRENGHT = string("satsu_iron_man_addon_modular_armor.strenght", "none");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_MODULAR_ARMOR_DURABILITY = string("satsu_iron_man_addon_modular_armor.durability", "none");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_MODULAR_ARMOR_BLAST = string("satsu_iron_man_addon_modular_armor.blast", "none");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_MODULAR_ARMOR_WEAPONS_ROCKETS = string("satsu_iron_man_addon_modular_armor.weapons.rockets", "none");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_MODULAR_ARMOR_WEAPONS_FLARES = string("satsu_iron_man_addon_modular_armor.weapons.flares", "none");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_MODULAR_ARMOR_WEAPONS = string("satsu_iron_man_addon_modular_armor.weapons", "none");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_STRENGHT_POWER = string("satsu_iron_man_addon_strenght_power", "normal");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_SHIELD_ENABLED = string("satsu_iron_man_addon_shield_enabled", "on");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_FLAME_COLOR = string("satsu_iron_man_addon_flame_color", "f0a430");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_PLAYER_USERNAME = string("satsu_iron_man_addon_player_username", "LimboKid");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_IA_MENU = string("satsu_iron_man_addon_ia_menu", "off");
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ADDON_MANA = integer("satsu_iron_man_addon_mana", 1000);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ADDON_MANA_MAX = integer("satsu_iron_man_addon_mana_max", 1000);
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_MANA_ABILITY = string("satsu_iron_man_addon_mana_ability", "magic_energy_aoe");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_CAPE = string("satsu_iron_man_addon_cape", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_MANA_WHIP = string("satsu_iron_man_addon_mana_whip", "off");
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ADDON_HEAT_REPULSOR_RIGHT = integer("satsu_iron_man_addon_heat_repulsor_right", 0);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ADDON_HEAT_REPULSOR_LEFT = integer("satsu_iron_man_addon_heat_repulsor_left", 0);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ADDON_BODY_HEAT = integer("satsu_iron_man_addon_body_heat", 0);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ADDON_HEAT_REPULSOR_WATCH = integer("satsu_iron_man_addon_heat_repulsor_watch", 0);
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_TRANSFORM_HULKBUSTERS = string("satsu_iron_man_addon_transform_hulkbusters", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_TARGET_LOCKING = string("satsu_iron_man_addon_target_locking", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_HULKBUSTER_ENABLE = string("satsu_iron_man_addon_hulkbuster_enable", "off");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_SILK_TOUCH = string("satsu_iron_man_addon_silk_touch", "false");
    public static final PalladiumProperty<String> SATSU_IRON_MAN_ADDON_IA_UUID_LOCK = string("satsu_iron_man_addon_ia_uuid_lock", "off");
    public static final PalladiumProperty<Float> SATSU_IRON_MAN_ADDON_SCALE_DAMAGE = decimal("satsu_iron_man_addon_scale_damage", 1.0F);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ADDON_PRIMARY_COLOUR = integer("satsu_iron_man_addon.PrimaryColour", 0xffffff);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ADDON_SECONDARY_COLOUR = integer("satsu_iron_man_addon.SecondaryColour", 0xffffff);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ADDON_TERTIARY_COLOUR = integer("satsu_iron_man_addon.TertiaryColour", 0xffffff);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ADDON_BEAM_CORE_COLOR = integer("satsu_iron_man_addon_beam_core_color", 0xd9f1ff);
    public static final PalladiumProperty<Integer> SATSU_IRON_MAN_ADDON_BEAM_GLOW_COLOR = integer("satsu_iron_man_addon_beam_glow_color", 0x3ab2d7);
    public static final PalladiumProperty<String> SATSU_IA_WHEEL_NIGHT_VISION = string("satsu_ia_wheel.night_vision", "true");
    public static final PalladiumProperty<String> SATSU_IA_WHEEL_SCAN = string("satsu_ia_wheel.scan", "false");
    public static final PalladiumProperty<String> SATSU_IA_WHEEL_COOK = string("satsu_ia_wheel.cook", "false");
    public static final PalladiumProperty<String> SATSU_IA_WHEEL_RECHARGE_MODE = string("satsu_ia_wheel.recharge_mode", "false");
    public static final PalladiumProperty<String> SATSU_IA_WHEEL_STUFF = string("satsu_ia_wheel.stuff", "none");
    public static final PalladiumProperty<Integer> POSTHUMAN_TIMER = integer("posthuman.timer", 0);
    public static final PalladiumProperty<Integer> POSTHUMAN_FLAME_COLOUR = integer("posthuman.flameColour", 0);
    public static final PalladiumProperty<Integer> POSTHUMAN_FLAME_LEVEL = integer("posthuman.flameLevel", 0);
    public static final PalladiumProperty<Float> POSTHUMAN_FLAME_MASTERY = decimal("posthuman.flameMastery", 0.0F);
    public static final PalladiumProperty<Float> POSTHUMAN_FLAME_MAX = decimal("posthuman.flameMax", 500.0F);

    private SatsuProperties() {
    }

    // Armor stands and mobs can wear the suits, and their render layers check these properties,
    // so they stay on every living entity. Items, arrows and other entities no longer get them.
    public static void register(EntityPropertyHandler handler) {
        var entity = handler.getEntity();

        if (entity instanceof LivingEntity || entity instanceof CustomProjectile) {
            for (Entry<?> entry : ENTRIES) {
                entry.registerOn(handler);
            }
        }
    }

    private static PalladiumProperty<String> string(String key, String defaultValue) {
        return add(new StringProperty(key), defaultValue);
    }

    private static PalladiumProperty<Integer> integer(String key, int defaultValue) {
        return add(new IntegerProperty(key), defaultValue);
    }

    private static PalladiumProperty<Float> decimal(String key, float defaultValue) {
        return add(new FloatProperty(key), defaultValue);
    }

    private static <T> PalladiumProperty<T> add(PalladiumProperty<T> property, T defaultValue) {
        ENTRIES.add(new Entry<>(property, defaultValue));
        return property;
    }

    private record Entry<T>(PalladiumProperty<T> property, T defaultValue) {

        void registerOn(EntityPropertyHandler handler) {
            handler.register(this.property, this.defaultValue);
        }
    }
}
