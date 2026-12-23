package dev.floodlamps.platform.neoforge;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.gametest.FloodLampsTests;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.minecraft.gametest.framework.GameTestHelper;
//? if <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?} else {
/*import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?}

/** Runs the shared fixture checks on this loader. */
//? if <1.21.5 {
@GameTestHolder(FloodLamps.MOD_ID)
@PrefixGameTestTemplate(false)
//?} else
/*@EventBusSubscriber(modid = FloodLamps.MOD_ID)*/
public final class FloodLampsGameTests {
    private FloodLampsGameTests() {
    }

    //? if <1.21.5 {
    @GameTest(template = FloodLampsTests.SITE, timeoutTicks = FloodLampsTests.MAX_TICKS)
    public static void all(GameTestHelper helper) {
        FloodLampsTests.all(helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }
    //?} else {
    /*/^* The test's name, and its function's. ^/
    private static final ResourceLocation ALL_NAME = ResourceLocation.fromNamespaceAndPath(FloodLamps.MOD_ID, "all");
    private static final ResourceKey<Consumer<GameTestHelper>> ALL =
        ResourceKey.create(Registries.TEST_FUNCTION, ALL_NAME);

    /^* Registers the test functions. ^/
    @SubscribeEvent
    static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, functions -> functions.register(ALL_NAME, FloodLampsGameTests::all));
    }

    /^* Runs the fixture checks. ^/
    private static void all(GameTestHelper helper) {
        FloodLampsTests.all(helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /^* Registers a test for each function, in an environment that changes nothing, on the empty site. ^/
    @SubscribeEvent
    static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(
            ResourceLocation.fromNamespaceAndPath(FloodLamps.MOD_ID, "plain"));
        var site = ResourceLocation.fromNamespaceAndPath(FloodLamps.MOD_ID, FloodLampsTests.SITE);
        event.registerTest(ALL_NAME, data -> new FunctionGameTestInstance(ALL, data),
            new TestData<>(environment, site, FloodLampsTests.MAX_TICKS, 0, true));
    }
    *///?}
}
