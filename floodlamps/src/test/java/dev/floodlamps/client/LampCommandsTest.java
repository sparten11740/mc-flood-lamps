package dev.floodlamps.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.blockpilot.api.BlockpilotApi;
import dev.blockpilot.api.CommandSpec;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Play-only mode gates extensions on where they execute. Requiring a world alone is insufficient. */
final class LampCommandsTest {
    @Test
    void bothCommandsRequireTheIntegratedServerThread() {
        LampCommands.register();
        var commands = BlockpilotApi.freeze(event -> { });
        var names = commands.stream().map(BlockpilotApi.Registration::qualifiedName).toList();
        assertEquals(List.of("floodlamps:get", "floodlamps:set"), names);
        assertEquals(CommandSpec.Kind.QUERY, commands.get(0).spec().kind());
        assertEquals(CommandSpec.Kind.ACTION, commands.get(1).spec().kind());
        for (var entry : commands) {
            assertTrue(entry.spec().runsOnServer());
            assertTrue(entry.spec().needsIntegratedServer());
            assertTrue(entry.spec().needsWorldLoaded());
        }
    }
}
