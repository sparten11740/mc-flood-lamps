package dev.floodlamps.platform.fabric;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.gametest.FloodLampsTests;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.gametest.framework.GameTestHelper;
//? if <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?} else
/*import net.fabricmc.fabric.api.gametest.v1.GameTest;*/

/** Runs the shared fixture checks on this loader. */
public final class FloodLampsGameTests {
    //? if <1.21.5 {
    @GameTest(template = FloodLamps.MOD_ID + ":" + FloodLampsTests.SITE, timeoutTicks = FloodLampsTests.MAX_TICKS)
    //?} else
    /*@GameTest(structure=FloodLamps.MOD_ID + ":" + FloodLampsTests.SITE, maxTicks = FloodLampsTests.MAX_TICKS)*/
    public void all(GameTestHelper helper) {
        FloodLampsTests.all(helper, FakePlayer.get(helper.getLevel()));
    }
}
