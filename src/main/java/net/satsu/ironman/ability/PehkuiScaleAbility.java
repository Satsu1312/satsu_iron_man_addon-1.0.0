package net.satsu.ironman.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.satsu.ironman.util.JsValues;
import net.satsu.ironman.util.PropertyAccess;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.FloatProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;
import virtuoel.pehkui.api.ScaleData;
import virtuoel.pehkui.api.ScaleType;

import java.util.OptionalDouble;

public class PehkuiScaleAbility extends ServerAbility {

    public static final PalladiumProperty<String> PROPERTY_VALUE = new StringProperty("property_value").configurable("Name of the Palladium property to use for value");
    public static final PalladiumProperty<Float> DIVISION_AMOUNT = new FloatProperty("Division_Amount").configurable("The amount the property value will be divided by");

    private final ScaleType scaleType;

    public PehkuiScaleAbility(ScaleType scaleType, String defaultProperty) {
        super(Items.GOLDEN_SWORD);
        this.scaleType = scaleType;
        this.withProperty(PROPERTY_VALUE, defaultProperty);
        this.withProperty(DIVISION_AMOUNT, 1.0F);
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        float division = entry.getProperty(DIVISION_AMOUNT);
        if (!enabled || !(entity instanceof Player) || division == 0) {
            return;
        }

        OptionalDouble value = JsValues.toNumber(PropertyAccess.get(entity, entry.getProperty(PROPERTY_VALUE)));
        if (value.isPresent()) {
            setTarget(this.scaleType.getScaleData(entity), (float) (value.getAsDouble() / division));
        }
    }

    @Override
    protected void onLastTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (entity instanceof Player) {
            setTarget(this.scaleType.getScaleData(entity), 1.0F);
        }
    }

    private static void setTarget(ScaleData data, float scale) {
        if (data != null && data.getTargetScale() != scale) {
            data.setTargetScale(scale);
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Sets a Pehkui scale from a property divided by a number while enabled.";
    }
}
