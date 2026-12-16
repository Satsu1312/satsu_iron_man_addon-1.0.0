package net.satsu.ironman.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.ScoreboardUtil;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class ScoreboardAbility extends ServerAbility {

    public static final PalladiumProperty<String> SCORE = new StringProperty("score").configurable("Name of the scoreboard objective to modify");
    public static final PalladiumProperty<String> ADJUSTMENT_TYPE = new StringProperty("adjustment_type").configurable("add, subtract or set");
    public static final PalladiumProperty<Integer> ADJUSTMENT_AMOUNT = new IntegerProperty("adjustment_amount").configurable("The amount you want to adjust the score by");

    public ScoreboardAbility() {
        super(Items.BLAZE_ROD);
        this.withProperty(SCORE, "example_score");
        this.withProperty(ADJUSTMENT_TYPE, "add");
        this.withProperty(ADJUSTMENT_AMOUNT, 1);
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled || !(entity instanceof Player)) {
            return;
        }

        String score = entry.getProperty(SCORE);
        int amount = entry.getProperty(ADJUSTMENT_AMOUNT);
        switch (entry.getProperty(ADJUSTMENT_TYPE)) {
            case "add" -> ScoreboardUtil.addScore(entity, score, amount);
            case "subtract" -> ScoreboardUtil.subtractScore(entity, score, amount);
            case "set" -> ScoreboardUtil.setScore(entity, score, amount);
            default -> {
            }
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Adds to, subtracts from or sets a scoreboard score every tick while enabled.";
    }
}
