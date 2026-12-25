# Scripting Flood Lamps

Both models accept the same settings. Install either integration, both or neither. Flood Lamps detects them at startup. Manual aiming, dye and redstone work on their own.

## From a computer

Place a computer next to a lamp, or connect it with a wired modem. Both shapes use the peripheral type `flood_lamp`. Use `peripheral.wrap("right")` for a specific neighbor, or find the first attached lamp as shown below.

```lua
local lamp = assert(peripheral.find("flood_lamp"), "Connect a lamp first")
local before = lamp.getState()
lamp.set({power = true, color = "cyan", aperture = 35, tilt = -12})
for pan = -45, 45, 1.5 do
    lamp.set({pan = pan})
    sleep(0.1)
end
lamp.set({
    pan = before.pan, tilt = before.tilt, aperture = before.aperture,
    power = before.power, color = before.tint
})
```

`getState()` and `set(table)` both return a table of saved values. Each computer can control lamps it can access as peripherals. Lua cannot target arbitrary coordinates. An invalid edit raises a Lua error. Use `pcall(lamp.set, settings)` to handle it in a running show.

## From Blockpilot

Run these commands in a local world with cheats enabled. They operate on a loaded lamp in the host's current dimension. Both commands run on the integrated server and require the normal `agentCommands=all` mode. Play-only mode blocks both, even if `allowedExtensions` lists `floodlamps`. Neither command reaches remote servers.

```text
floodlamps:get 0,64,0
floodlamps:set 0,64,0 pan=15 tilt=-8 aperture=35 color=cyan power=true
wait floodlamps:get 0,64,0 until lit==true timeout=3s
floodlamps:set 0,64,0 color=default power=false
```

For relative coordinates, `~0,1,0` means one block above the host's feet. Use `help floodlamps:set` for available options. Both commands return the same fields as Lua. An unloaded position returns `no_lamp` without loading the chunk.

## Settings

Each edit must include at least one setting. All supplied values are checked before anything changes. Omitted values stay as they were. Angles accept fractional degrees.

| Setting | Accepted values | Effect |
| --- | --- | --- |
| `pan` | −78 to 78 on walls, −180 to 180 on floors and ceilings | Turn relative to the mount |
| `tilt` | −78 to 78 | Tilt relative to the mount |
| `aperture` | 12 to 110 | Full angle in degrees. Smaller angles concentrate the light and can extend its reach |
| `color` | Any of the 16 dye names, such as `light_blue`, or `default` | Tint the lens and beam, or restore the underlying dye |
| `power` | `true` or `false` | Supply power or release the lamp to redstone |

Reads also include `lit` (effective power), `tint` (script filter or `default`), `dye` (physical color) and `facing` (mount direction). The returned `color` is the effective color. Use `tint` to restore the previous filter.

Either power source can light the lamp. Setting `power=false` leaves it lit if redstone still supplies power. Applying a dye clears the filter. Reapplying the original dye clears it for free.

**Settings survive world reloads and disconnected computers.** Release script power and clear the tint before removing the last controller. If it is already gone, breaking and placing the lamp again resets all settings. A script that changes aim while someone is aiming takes precedence over that unfinished manual edit.
