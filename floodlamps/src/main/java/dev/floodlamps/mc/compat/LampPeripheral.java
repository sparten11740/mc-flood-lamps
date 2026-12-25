package dev.floodlamps.mc.compat;

import dan200.computercraft.api.ComputerCraftAPI;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.GenericPeripheral;
import dan200.computercraft.api.peripheral.PeripheralType;
import dev.floodlamps.FloodLamps;
import dev.floodlamps.mc.LampControls;
import dev.floodlamps.mc.LampEntity;
import java.util.Map;

/** The computer supplies an attached block entity. No position or world can be supplied from Lua. */
public final class LampPeripheral implements GenericPeripheral {
    public static void register() {
        ComputerCraftAPI.registerGenericSource(new LampPeripheral());
    }

    @Override
    public String id() {
        return FloodLamps.MOD_ID + ":" + FloodLamps.LAMP;
    }

    @Override
    public PeripheralType getType() {
        return PeripheralType.ofType(FloodLamps.LAMP);
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Object> getState(LampEntity lamp) throws LuaException {
        try {
            return LampControls.get(lamp);
        } catch (IllegalArgumentException error) {
            throw new LuaException(error.getMessage());
        }
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Object> set(LampEntity lamp, Map<?, ?> fields) throws LuaException {
        try {
            return LampControls.set(lamp, fields);
        } catch (IllegalArgumentException error) {
            throw new LuaException(error.getMessage());
        }
    }
}
