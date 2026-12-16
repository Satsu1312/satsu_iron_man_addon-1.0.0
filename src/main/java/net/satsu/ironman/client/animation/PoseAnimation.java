package net.satsu.ironman.client.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.threetag.palladium.client.model.animation.AnimationUtil;
import net.threetag.palladium.client.model.animation.PalladiumAnimation;
import net.threetag.palladium.power.PowerUtil;
import net.threetag.palladium.power.ability.AbilityUtil;
import net.threetag.palladium.util.Easing;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class PoseAnimation extends PalladiumAnimation {

    private final ResourceLocation power;
    private final ResourceLocation timerPower;
    private final String timerAbility;
    private final float[] timerRange;
    private final List<AbilityRef> requiresEnabled;
    private final boolean notSwimming;
    private final Map<PlayerModelPart, List<Op>> firstPerson;
    private final Map<PlayerModelPart, List<Op>> thirdPerson;

    private PoseAnimation(int priority, ResourceLocation power, ResourceLocation timerPower, String timerAbility, float[] timerRange,
                          List<AbilityRef> requiresEnabled, boolean notSwimming,
                          Map<PlayerModelPart, List<Op>> firstPerson, Map<PlayerModelPart, List<Op>> thirdPerson) {
        super(priority);
        this.power = power;
        this.timerPower = timerPower;
        this.timerAbility = timerAbility;
        this.timerRange = timerRange;
        this.requiresEnabled = requiresEnabled;
        this.notSwimming = notSwimming;
        this.firstPerson = firstPerson;
        this.thirdPerson = thirdPerson;
    }

    @Override
    public void animate(Builder builder, AbstractClientPlayer player, HumanoidModel<?> model, FirstPersonContext context, float partialTicks) {
        Map<PlayerModelPart, List<Op>> parts = context.firstPerson() ? this.firstPerson : this.thirdPerson;
        if (parts.isEmpty() || (this.power != null && !PowerUtil.hasPower(player, this.power))) {
            return;
        }

        for (AbilityRef ref : this.requiresEnabled) {
            if (!AbilityUtil.isEnabled(player, ref.power, ref.ability)) {
                return;
            }
        }

        if (this.notSwimming && player.isSwimming()) {
            return;
        }

        float progress = this.timerRange == null
                ? AnimationUtil.getAnimationTimerAbilityValue(player, this.timerPower, this.timerAbility, partialTicks)
                : AnimationUtil.getAnimationTimerAbilityValue(player, this.timerPower, this.timerAbility, partialTicks, this.timerRange[0], this.timerRange[1]);
        if (progress <= 0F) {
            return;
        }

        parts.forEach((part, ops) -> {
            PartAnimationData data = builder.get(part);
            for (Op op : ops) {
                op.type.apply.accept(data, op.value);
            }
            data.animate(Easing.INOUTCUBIC, progress);
        });
    }

    public static PoseAnimation fromJson(JsonObject json) {
        ResourceLocation power = json.has("power") && !json.get("power").isJsonNull()
                ? new ResourceLocation(GsonHelper.getAsString(json, "power")) : null;

        JsonObject timer = GsonHelper.getAsJsonObject(json, "timer");
        ResourceLocation timerPower = timer.has("power") ? new ResourceLocation(GsonHelper.getAsString(timer, "power")) : power;
        float[] range = timer.has("start") ? new float[]{GsonHelper.getAsFloat(timer, "start"), GsonHelper.getAsFloat(timer, "end")} : null;

        List<AbilityRef> required = new ArrayList<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(json, "requires_enabled", new JsonArray())) {
            JsonObject ref = element.getAsJsonObject();
            ResourceLocation refPower = ref.has("power") ? new ResourceLocation(GsonHelper.getAsString(ref, "power")) : power;
            required.add(new AbilityRef(refPower, GsonHelper.getAsString(ref, "ability")));
        }

        return new PoseAnimation(
                GsonHelper.getAsInt(json, "priority", 10),
                power,
                timerPower,
                GsonHelper.getAsString(timer, "ability"),
                range,
                required,
                GsonHelper.getAsBoolean(json, "not_swimming", false),
                parseParts(GsonHelper.getAsJsonObject(json, "first_person", new JsonObject())),
                parseParts(GsonHelper.getAsJsonObject(json, "third_person", new JsonObject()))
        );
    }

    private static Map<PlayerModelPart, List<Op>> parseParts(JsonObject json) {
        Map<PlayerModelPart, List<Op>> parts = new EnumMap<>(PlayerModelPart.class);
        for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
            PlayerModelPart part = PlayerModelPart.fromName(entry.getKey());
            if (part == null) {
                throw new IllegalArgumentException("Unknown model part " + entry.getKey());
            }

            List<Op> ops = new ArrayList<>();
            for (JsonElement element : entry.getValue().getAsJsonArray()) {
                JsonArray pair = element.getAsJsonArray();
                ops.add(new Op(OpType.byName(pair.get(0).getAsString()), pair.get(1).getAsFloat()));
            }
            parts.put(part, ops);
        }
        return parts;
    }

    private record AbilityRef(ResourceLocation power, String ability) {
    }

    private record Op(OpType type, float value) {
    }

    private enum OpType {
        X_ROT("x_rot", PartAnimationData::setXRotDegrees),
        Y_ROT("y_rot", PartAnimationData::setYRotDegrees),
        Z_ROT("z_rot", PartAnimationData::setZRotDegrees),
        MOVE_X("move_x", PartAnimationData::moveX),
        MOVE_Y("move_y", PartAnimationData::moveY),
        MOVE_Z("move_z", PartAnimationData::moveZ),
        X("x", PartAnimationData::setX),
        Y("y", PartAnimationData::setY),
        Z("z", PartAnimationData::setZ),
        SCALE_X("scale_x", PartAnimationData::scaleX),
        SCALE_Y("scale_y", PartAnimationData::scaleY),
        SCALE_Z("scale_z", PartAnimationData::scaleZ);

        private final String name;
        private final BiConsumer<PartAnimationData, Float> apply;

        OpType(String name, BiConsumer<PartAnimationData, Float> apply) {
            this.name = name;
            this.apply = apply;
        }

        private static OpType byName(String name) {
            for (OpType type : values()) {
                if (type.name.equals(name)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Unknown animation operation " + name);
        }
    }
}
