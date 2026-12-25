package dev.floodlamps;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Prevent imports that would tie a common class to one loader or break servers without Luminel. */
final class BoundariesTest {
    private static final Pattern LOADER = Pattern.compile("net\\.(fabricmc|minecraftforge|neoforged)\\.");
    private static final Pattern CLIENT = Pattern.compile(
        "(net\\.minecraft\\.client|dev\\.luminel|dev\\.floodlamps\\.client)\\.");

    @Test
    void keepPlatformCodeInAdapters() throws IOException {
        Path src = Path.of(System.getProperty("floodlamps.project"), "src");
        try (var files = Files.walk(src)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                String path = src.relativize(file).toString().replace('\\', '/');
                if (path.startsWith("test/")) {
                    continue;
                }
                check(path, Files.readString(file));
            }
        }
    }

    private void check(String path, String code) {
        boolean beam = path.endsWith("/client/Beam.java") || path.endsWith("/client/SpotStencil.java")
            || path.endsWith("/client/LensFace.java") || path.endsWith("/client/FarSpot.java")
            || path.endsWith("/client/AirBeam.java");
        assertFalse(!beam && code.contains("dev.luminel."), path);
        assertFalse(!path.endsWith("/mc/compat/LampPeripheral.java") && code.contains("dan200.computercraft."), path);
        assertFalse(!path.endsWith("/client/LampCommands.java") && code.contains("dev.blockpilot."), path);
        if (path.contains("/platform/")) {
            return;
        }
        assertFalse(LOADER.matcher(code).find(), path);
        boolean shared = !path.contains("/client/");
        boolean pure = shared && !path.contains("/mc/") && !path.startsWith("gametest/");
        boolean gameDependency = code.contains("net.minecraft.") || code.contains("dev.floodlamps.mc.");
        assertFalse((pure || beam) && gameDependency, path);
        assertFalse(shared && CLIENT.matcher(code).find(), path);
    }
}
