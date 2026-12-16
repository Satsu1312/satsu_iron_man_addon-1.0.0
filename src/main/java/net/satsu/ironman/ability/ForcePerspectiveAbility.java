package net.satsu.ironman.ability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraftforge.network.PacketDistributor;
import net.satsu.ironman.network.ForcePerspectiveMessage;
import net.satsu.ironman.network.SatsuNetwork;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.icon.ItemIcon;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class ForcePerspectiveAbility extends Ability {

    public static final PalladiumProperty<String> PERSPECTIVE = new StringProperty("perspective").configurable("third_person_back, third_person_front or first_person");

    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();

    public ForcePerspectiveAbility() {
        this.withProperty(ICON, new ItemIcon(Items.ENDER_EYE));
        this.withProperty(PERSPECTIVE, "third_person_back");
    }

    @Override
    public void tick(LivingEntity entity, AbilityInstance entry, IPowerHolder holder, boolean enabled) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }

        State state = STATES.computeIfAbsent(player, p -> new State());
        int index = state.indexOf(entry);

        if (enabled) {
            int code = ForcePerspectiveMessage.codeOf(entry.getProperty(PERSPECTIVE));
            if (index == -1) {
                state.entries.add(new Active(entry, code));
            } else {
                state.entries.set(index, new Active(entry, code));
            }
        } else if (index != -1) {
            state.entries.remove(index);
        }

        if (!state.entries.isEmpty()) {
            state.offTicks = 0;
            int wanted = state.entries.get(0).code;
            if (wanted != state.lastSent) {
                state.lastSent = wanted;
                SatsuNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ForcePerspectiveMessage(wanted));
            }
        } else if (state.lastSent != 0 && ++state.offTicks >= 6) {
            // A few ticks of grace stop the camera from flickering when one forcing ability hands over to another.
            state.lastSent = 0;
            state.offTicks = 0;
            SatsuNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ForcePerspectiveMessage(0));
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Force camera perspective while active";
    }

    private static final class State {
        private final List<Active> entries = new ArrayList<>();
        private int lastSent;
        private int offTicks;

        private int indexOf(AbilityInstance entry) {
            for (int i = 0; i < this.entries.size(); i++) {
                if (this.entries.get(i).entry == entry) {
                    return i;
                }
            }
            return -1;
        }
    }

    private record Active(AbilityInstance entry, int code) {
    }
}
