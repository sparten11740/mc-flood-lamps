package dev.floodlamps.platform.neoforge;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.platform.forgelike.ForgeRegistration;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/** NeoForge supplies the mod bus and distribution. */
@Mod(FloodLamps.MOD_ID)
public final class NeoForgeEntrypoint {
    public NeoForgeEntrypoint(IEventBus bus, Dist dist) {
        ForgeRegistration.init("NeoForge", bus);
    }
}
