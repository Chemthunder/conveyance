package xyz.chemthunder.conveyance.core.networking.clientbound;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import xyz.chemthunder.conveyance.core.Conveyance;

import java.util.List;

/**
 * @author Chemthunder
 */
public record SyncLevelHandlerPayload(List<BlockPos> points) implements CustomPacketPayload {
    public static final Type<SyncLevelHandlerPayload> TYPE = new Type<>(Conveyance.id("sync_level_handler"));

    public static final StreamCodec<ByteBuf, SyncLevelHandlerPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodec(BlockPos.CODEC.listOf()), SyncLevelHandlerPayload::points,
            SyncLevelHandlerPayload::new
    );

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static class Receiver implements ClientPlayNetworking.PlayPayloadHandler<SyncLevelHandlerPayload> {
        public void receive(SyncLevelHandlerPayload payload, ClientPlayNetworking.Context context) {

        }
    }
}
