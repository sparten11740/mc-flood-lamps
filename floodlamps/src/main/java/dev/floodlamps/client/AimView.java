package dev.floodlamps.client;

import dev.floodlamps.Aim;
import dev.floodlamps.mc.LampEntity;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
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
        // A fixed lens view stays aligned even when crossing a wall edge or turning through vertical.
        Vec3 position = Vec3.atCenterOf(lamp.getBlockPos()).add(forward.scale(.4));
        eye.setPos(position.x, position.y - eye.getEyeHeight(), position.z);
        eye.setYRot(yaw);
        eye.setYHeadRot(yaw);
        eye.setXRot(pitch);
        eye.setOldPosAndRot();
    }
}
