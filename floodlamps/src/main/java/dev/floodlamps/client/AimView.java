package dev.floodlamps.client;

import dev.floodlamps.Aim;
import dev.floodlamps.mc.LampEntity;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Temporary client camera. Nothing spawns in the level or moves the player on the server. */
final class AimView {
    private final Minecraft game;
    private final Entity original;
    private final CameraType perspective;
    private final ArmorStand eye;
    private final LampEntity lamp;
    private final Direction mount;

    AimView(Minecraft game, LampEntity lamp) {
        this.game = game;
        this.lamp = lamp;
        this.original = game.getCameraEntity();
        this.perspective = game.options.getCameraType();
        this.eye = new ArmorStand(game.level, 0, 0, 0);
        this.mount = lamp.getBlockState().getValue(BlockStateProperties.FACING);
        move(lamp.aim());
        game.options.setCameraType(CameraType.FIRST_PERSON);
        game.setCameraEntity(eye);
    }

    boolean attached() {
        return game.getCameraEntity() == eye;
    }

    void restore() {
        if (attached()) {
            game.setCameraEntity(game.level == lamp.getLevel() ? original : game.player);
        }
        game.options.setCameraType(perspective);
    }

    void move(Aim aim) {
        int vertical = mount.getStepY();
        float yaw = (vertical == 0 ? mount.toYRot() : 180) + aim.pan();
        float pitch = -90 * vertical - aim.tilt();
        Vec3 forward = Vec3.directionFromRotation(pitch, yaw);
        Vec3 up = Vec3.directionFromRotation(pitch - 90, yaw);
        Vec3 center = Vec3.atCenterOf(lamp.getBlockPos());
        // Keep the lens view through vertical. A look-at camera has no stable heading at the pole.
        // On walls taper the shoulder offset at steep angles so even a close target stays ahead.
        Vec3 shoulder = up.scale(.65).add(forward.cross(up).scale(.68));
        Vec3 offset = forward.scale(-1.65).add(shoulder.scale(Math.cos(Math.toRadians(pitch))));
        Vec3 position = center.add(forward.scale(.4));
        if (vertical == 0 && clear(center, offset)) {
            // Converge the reticle on the illuminated surface instead of aiming parallel to the lens.
            position = center.add(offset);
            // Sight to the longest possible throw so changing width never shifts the camera's aim.
            Vec3 end = center.add(forward.scale(LampClient.sightRange() + .25));
            var ray = new ClipContext(center.add(forward.scale(.88)), end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, game.player);
            Vec3 sight = game.level.clip(ray).getLocation().subtract(position);
            yaw = (float) Math.toDegrees(Math.atan2(-sight.x, sight.z));
            pitch = (float) Math.toDegrees(Math.atan2(-sight.y, sight.horizontalDistance()));
        }
        eye.setPos(position.x, position.y - eye.getEyeHeight(), position.z);
        eye.setYRot(yaw);
        eye.setYHeadRot(yaw);
        eye.setXRot(pitch);
        eye.setOldPosAndRot();
    }

    private boolean clear(Vec3 center, Vec3 offset) {
        for (int step = 1; step <= 16; step++) {
            Vec3 sample = center.add(offset.scale(step / 16.0));
            if (!lamp.getBlockPos().equals(net.minecraft.core.BlockPos.containing(sample))
                && !game.level.noCollision(AABB.ofSize(sample, .14, .14, .14))) {
                return false;
            }
        }
        return true;
    }
}
