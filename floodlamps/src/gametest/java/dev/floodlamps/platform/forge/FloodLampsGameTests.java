package dev.floodlamps.platform.forge;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.gametest.FloodLampsTests;
import net.minecraft.gametest.framework.GameTest;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Runs the shared fixture checks on this loader. */
@GameTestHolder(FloodLamps.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FloodLampsGameTests {
    private FloodLampsGameTests() {
    }

    @GameTest(template = FloodLampsTests.SITE, timeoutTicks = FloodLampsTests.MAX_TICKS)
    public static void all(GameTestHelper helper) {
        FloodLampsTests.all(helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }
}
