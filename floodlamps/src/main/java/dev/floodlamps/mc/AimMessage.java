package dev.floodlamps.mc;

import dev.floodlamps.Aim;
import dev.floodlamps.Stencil;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
//? if >=1.21 {
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

/** One request on leaving Aim Mode. A successful interaction grants one edit on that exact lamp instance. */
public record AimMessage(BlockPos pos, Aim aim)
    //? if >=1.21
    implements CustomPacketPayload
{
    /** Server thread only. Neither player nor chunk should be retained by an abandoned preview. */
    private record Edit(WeakReference<LampEntity> lamp, Aim before, long expires) {
    }

    private static final Map<ServerPlayer, Edit> EDITS = new WeakHashMap<>();
    public static final String CHANNEL = "aim_v2";
    public static final int TIMEOUT = 20 * 180;

    //? if >=1.21 {
    public static final Type<AimMessage> TYPE = new Type<>(FloodLampBlock.id(AimMessage.CHANNEL));
    public static final StreamCodec<FriendlyByteBuf, AimMessage> CODEC =
        StreamCodec.ofMember(AimMessage::write, AimMessage::read);

    @Override
    public Type<AimMessage> type() {
        return TYPE;
    }
    //?}

    public static AimMessage read(FriendlyByteBuf buffer) {
        return new AimMessage(buffer.readBlockPos(),
            new Aim(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), Stencil.named(buffer.readUtf(16))));
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeFloat(aim.pan());
        buffer.writeFloat(aim.tilt());
        buffer.writeFloat(aim.width());
        buffer.writeUtf(aim.stencil().id(), 16);
    }

    static void begin(ServerPlayer player, LampEntity lamp) {
        EDITS.put(player, new Edit(new WeakReference<>(lamp), lamp.aim(), player.level().getGameTime() + TIMEOUT));
    }

    public boolean apply(ServerPlayer player) {
        var world = player.level();
        Edit edit = EDITS.remove(player);
        LampEntity lamp = edit == null ? null : edit.lamp().get();
        if (lamp == null || lamp.isRemoved() || lamp.getLevel() != world || !lamp.getBlockPos().equals(pos)
            || !player.isAlive() || player.isSpectator() || !player.mayBuild() || !player.getMainHandItem().isEmpty()
            || world.getGameTime() > edit.expires() || !aim.valid(lamp.vertical()) || !edit.before().equals(lamp.aim())
            || !withinReach(player, pos) || !world.hasChunkAt(pos) || world.getBlockEntity(pos) != lamp
            || !world.mayInteract(player, pos)) {
            return false;
        }
        LampControls.aim(lamp, aim);
        return true;
    }

    public static boolean withinReach(Player player, BlockPos pos) {
        //? if >=1.21.11 {
        /*return player.isWithinBlockInteractionRange(pos, 0);
        *///?} else if >=1.21 {
        return player.canInteractWithBlock(pos, 0);
        //?} else
        /*return player.getEyePosition().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 36;*/
    }
}
