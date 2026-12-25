package dev.floodlamps.client;

import dev.blockpilot.api.ArgType;
import dev.blockpilot.api.Args;
import dev.blockpilot.api.BlockpilotApi;
import dev.blockpilot.api.CommandException;
import dev.blockpilot.api.CommandSpec;
import dev.blockpilot.api.Fields;
import dev.blockpilot.api.Result;
import dev.floodlamps.FloodLamps;
import dev.floodlamps.LampSettings;
import dev.floodlamps.Optics;
import dev.floodlamps.mc.LampControls;
import dev.floodlamps.mc.LampEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/** Both commands run on the integrated server, subject to the host's cheats and extension permissions. */
final class LampCommands {
    private LampCommands() {
    }

    static void register() {
        var colors = new ArrayList<>(Optics.colors().stream().sorted().toList());
        colors.add(LampSettings.DEFAULT);
        var get = describe(CommandSpec.query("get", (context, args) -> execute(args, null))
            .help("Read a loaded flood lamp in the host's dimension")
            .example("floodlamps:get 0,64,0"));
        var set = describe(CommandSpec.action("set", (context, args) -> () -> execute(args, edit(args)))
            .option("pan", "turn in degrees", ArgType.NUMBER)
            .option("tilt", "tilt in degrees", ArgType.NUMBER)
            .option("aperture", "full beam width in degrees", ArgType.NUMBER)
            .option("color", "tint or default to use the physical dye", colors)
            .option("power", "supply power or release to redstone", List.of("true", "false"))
            .help("Update one or more flood lamp settings together")
            .example("floodlamps:set 0,64,0 pan=15 tilt=-8 aperture=35 color=cyan power=true"));
        BlockpilotApi.register(FloodLamps.MOD_ID, get);
        BlockpilotApi.register(FloodLamps.MOD_ID, set);
    }

    private static CommandSpec describe(CommandSpec command) {
        return command.onServer().arg("at", ArgType.POSITION)
            .field("pan", "turn relative to the mount, in degrees")
            .field("tilt", "tilt relative to the mount, in degrees")
            .field("aperture", "full beam width in degrees")
            .field("power", "script power input")
            .field("lit", "effective state including redstone")
            .field("color", "effective color")
            .field("tint", "script color or default")
            .field("dye", "underlying physical dye")
            .field("facing", "mount direction");
    }

    private static Map<String, Object> edit(Args args) throws CommandException {
        var fields = new HashMap<String, Object>();
        for (String key : List.of("pan", "tilt", "aperture")) {
            if (args.hasOption(key)) {
                fields.put(key, args.numberOption(key, 0));
            }
        }
        if (args.hasOption("color")) {
            fields.put("color", args.option("color"));
        }
        if (args.hasOption("power")) {
            fields.put("power", Boolean.valueOf(args.option("power")));
        }
        return fields;
    }

    private static Result execute(Args args, Map<String, Object> fields) {
        var server = Minecraft.getInstance().getSingleplayerServer();
        if (server == null || !server.isSameThread() || server.getSingleplayerProfile() == null) {
            return Result.error("no_server");
        }
        //? if >=1.21.11 {
        /*var id = server.getSingleplayerProfile().id();
        *///?} else
        var id = server.getSingleplayerProfile().getId();
        var host = server.getPlayerList().getPlayer(id);
        if (host == null) {
            return Result.error("not_in_world");
        }
        var base = host.blockPosition();
        var at = args.position("at").resolve(base.getX(), base.getY(), base.getZ());
        LampEntity lamp;
        try {
            lamp = LampControls.at(host.level(), new BlockPos(at.blockX(), at.blockY(), at.blockZ()));
        } catch (IllegalArgumentException error) {
            return Result.error("no_lamp", error.getMessage());
        }
        try {
            var result = fields == null ? LampControls.get(lamp) : LampControls.set(lamp, fields);
            var reply = new Fields();
            result.forEach(reply::put);
            return Result.ok(reply);
        } catch (IllegalArgumentException error) {
            return Result.error("bad_argument", error.getMessage());
        }
    }
}
